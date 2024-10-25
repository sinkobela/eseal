/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.dss

import ecrm.seal.verify.VerifierConfig
import ecrm.seal.verify.utils.Utils
import eu.europa.esig.dss.model.x509.CertificateToken
import eu.europa.esig.dss.service.http.commons.CommonsDataLoader
import eu.europa.esig.dss.service.http.commons.FileCacheDataLoader
import eu.europa.esig.dss.spi.DSSUtils
import eu.europa.esig.dss.spi.client.http.DSSCacheFileLoader
import eu.europa.esig.dss.spi.client.http.IgnoreDataLoader
import eu.europa.esig.dss.spi.tsl.TrustedListsCertificateSource
import eu.europa.esig.dss.spi.x509.CommonTrustedCertificateSource
import eu.europa.esig.dss.spi.x509.ListCertificateSource
import eu.europa.esig.dss.tsl.cache.CacheCleaner
import eu.europa.esig.dss.tsl.function.OfficialJournalSchemeInformationURI
import eu.europa.esig.dss.tsl.job.TLValidationJob
import eu.europa.esig.dss.tsl.source.LOTLSource
import eu.europa.esig.dss.tsl.sync.ExpirationAndSignatureCheckStrategy
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.annotation.PostConstruct
import jakarta.inject.Inject
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Lazy
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.io.File
import java.nio.file.Files


private val log = KotlinLogging.logger { }

@Service
@Lazy
@ConditionalOnProperty(prefix = "ecmr.seal.verify", name = ["trust-source"], havingValue = "TSL")
internal class TslTrustSourceService : TrustSourceService {

    @Inject
    internal lateinit var config: VerifierConfig

    internal val tslSignerCerts: List<CertificateToken> by lazy { loadTslSigners() }
    internal val cacheDirectory: File by lazy { loadCacheDir() }

    internal val tslJob: TLValidationJob by lazy { loadTslJob() }

    private val trustedCertSource = TrustedListsCertificateSource()

    override fun getTrustSources(): ListCertificateSource {
        return ListCertificateSource(trustedCertSource)
    }

    @PostConstruct
    internal fun initTsl() {
        log.info { "Initializing TSL." }
        tslJob.offlineRefresh()
        if (tslJob.summary.numberOfProcessedTLs == 0) {
            log.info { "No cache available, starting initial TSL retrieval." }
            tslJob.onlineRefresh()
        }

        if (tslJob.summary.numberOfProcessedTLs <= 1) {
            log.error { "No TSLs loaded, init failed." }
            throw RuntimeException("No TSLs loaded, init failed.")
        }
    }

    internal fun loadTslJob(): TLValidationJob {
        val job = TLValidationJob()
        job.setTrustedListCertificateSource(trustedCertSource)
        job.setOfflineDataLoader(offlineLoader())
        job.setOnlineDataLoader(onlineLoader())
        job.setListOfTrustedListSources(getLotlSource())
        job.setSynchronizationStrategy(ExpirationAndSignatureCheckStrategy())
        job.setCacheCleaner(CacheCleaner().apply {
            setCleanMemory(true)
            setCleanFileSystem(true)
            setDSSFileLoader(offlineLoader())
        })
        // TODO: use an Executor managed by spring
        //job.setExecutorService()

        return job
    }

    @Scheduled(fixedRateString = "\${ecmr.seal.verify.tsl.update-interval}")
    fun updateTsl() {
        log.info { "Starting TSL update." }
    }


    fun offlineLoader(): DSSCacheFileLoader {
        val offlineFileLoader = FileCacheDataLoader()
        offlineFileLoader.setCacheExpirationTime(-1) // negative value means cache never expires
        offlineFileLoader.dataLoader = IgnoreDataLoader() // do not download from Internet
        offlineFileLoader.setFileCacheDirectory(cacheDirectory)
        return offlineFileLoader
    }

    fun onlineLoader(): DSSCacheFileLoader {
        val onlineFileLoader = FileCacheDataLoader()
        onlineFileLoader.setCacheExpirationTime(0)
        onlineFileLoader.dataLoader = CommonsDataLoader().apply {
            // TODO: configure proxy if needed
        }
        onlineFileLoader.setFileCacheDirectory(cacheDirectory)
        return onlineFileLoader
    }


    private fun getLotlSource(): LOTLSource {
        val signerCertSource = CommonTrustedCertificateSource()
        tslSignerCerts.forEach { signerCertSource.addCertificate(it) }

        //configure LOTL
        val lotlSource = LOTLSource()
        lotlSource.setUrl(config.tsl.lotlUrl)
        lotlSource.certificateSource = signerCertSource
        config.tsl.journalEntryUrl?.let {
            lotlSource.signingCertificatesAnnouncementPredicate = OfficialJournalSchemeInformationURI(it)
        }
        lotlSource.isPivotSupport = true

        return lotlSource
    }

    private fun loadTslSigners(): List<CertificateToken> {
        return config.tsl.lotlSignerUrl.map {
            val certData = Utils.loadFile(it)
            DSSUtils.loadCertificate(certData)
        }
    }


    private fun loadCacheDir(): File {
        return config.tsl.cachePath?.let {
            val f = File(it)
            if (!f.exists()) {
                f.mkdirs()
            }
            f
        } ?: Files.createTempDirectory("dss-tsl-cache").toFile()
    }

}
