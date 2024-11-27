/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.verify.dss

import eu.europa.esig.dss.service.SecureRandomNonceSource
import eu.europa.esig.dss.service.crl.OnlineCRLSource
import eu.europa.esig.dss.service.ocsp.OnlineOCSPSource
import eu.europa.esig.dss.spi.validation.CertificateVerifier
import eu.europa.esig.dss.spi.validation.CommonCertificateVerifier
import eu.europa.esig.dss.spi.validation.RevocationDataVerifier
import eu.europa.esig.dss.spi.validation.TimestampTokenVerifier
import eu.europa.esig.dss.spi.x509.aia.DefaultAIASource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service


@Service
class CertificateVerifierService {

    @Autowired
    internal lateinit var trustSourceService: TrustSourceService

    fun getCertificateVerifier(): CertificateVerifier {
        val cv: CertificateVerifier = CommonCertificateVerifier()

        // TODO: add caching by implementing RepositoryAIASource and RepositoryRevocationSource
        cv.aiaSource = DefaultAIASource()
        cv.crlSource = OnlineCRLSource()
        cv.ocspSource = OnlineOCSPSource().apply {
            setNonceSource(SecureRandomNonceSource())
        }

        // Add trust anchors (trusted list, keystore,...) to a list of trusted certificate sources
        cv.trustedCertSources = trustSourceService.getTrustSources()

        // Additionally add missing certificates to a list of adjunct certificate sources (not trusted certificates)
        //cv.addAdjunctCertSources(adjunctCertSource)

        // enable revocation and timestamp validation
        cv.revocationDataVerifier = RevocationDataVerifier.createDefaultRevocationDataVerifier()
        cv.timestampTokenVerifier = TimestampTokenVerifier.createDefaultTimestampTokenVerifier()

        return cv
    }
}
