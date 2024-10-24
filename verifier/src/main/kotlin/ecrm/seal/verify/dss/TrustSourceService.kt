package ecrm.seal.verify.dss

import eu.europa.esig.dss.spi.x509.ListCertificateSource

interface TrustSourceService {
    fun getTrustSources(): ListCertificateSource
}
