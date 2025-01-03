/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.sign.dss

import eu.europa.esig.dss.service.SecureRandomNonceSource
import eu.europa.esig.dss.service.crl.OnlineCRLSource
import eu.europa.esig.dss.service.ocsp.OnlineOCSPSource
import eu.europa.esig.dss.spi.validation.CertificateVerifier
import eu.europa.esig.dss.spi.validation.CommonCertificateVerifier
import eu.europa.esig.dss.spi.x509.aia.DefaultAIASource
import org.springframework.stereotype.Service

@Service
class SignerCertificateVerifierService {

    fun getCertificateVerifier(): CertificateVerifier {
        val cv: CertificateVerifier = CommonCertificateVerifier()

        // TODO: add caching by implementing RepositoryAIASource and RepositoryRevocationSource
        cv.aiaSource = DefaultAIASource()
        cv.crlSource = OnlineCRLSource()
        cv.ocspSource = OnlineOCSPSource().apply {
            setNonceSource(SecureRandomNonceSource())
        }

        // Additionally add missing certificates to a list of adjunct certificate sources (not trusted certificates)
        //cv.addAdjunctCertSources(adjunctCertSource)

        return cv
    }
}
