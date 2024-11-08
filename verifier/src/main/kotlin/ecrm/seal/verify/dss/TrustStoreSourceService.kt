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
import eu.europa.esig.dss.spi.x509.CommonTrustedCertificateSource
import eu.europa.esig.dss.spi.x509.KeyStoreCertificateSource
import eu.europa.esig.dss.spi.x509.ListCertificateSource
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.annotation.PostConstruct
import jakarta.inject.Inject
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Service

private val log = KotlinLogging.logger {  }

@Service
@Lazy
@ConditionalOnProperty(prefix = "ecmr.seal.verify", name = ["trust-source"], havingValue = "TrustStore")
class TrustStoreSourceService : TrustSourceService {

    @Inject
    internal lateinit var config: VerifierConfig

    private val storeData: ByteArray by lazy {
        val ksUrl = config.truststore?.url
            ?: throw IllegalArgumentException("Truststore URL is not defined")
        Utils.loadFile(ksUrl)
    }
    private val tsConf by lazy {
        config.truststore
            ?: throw IllegalArgumentException("Truststore configuration is not defined")
    }

    @PostConstruct
    internal fun init() {
        // checking that everything loads
        loadKeystore()
    }

    override fun getTrustSources(): ListCertificateSource {
        // Create an instance of a trusted certificate source
        val trustedCertSource = CommonTrustedCertificateSource()
        trustedCertSource.importAsTrusted(loadKeystore())
        return ListCertificateSource(trustedCertSource)
    }


    internal fun loadKeystore(): KeyStoreCertificateSource {
        val source = KeyStoreCertificateSource(storeData.inputStream(), tsConf.type, tsConf.password?.toCharArray())
        return source
    }
}
