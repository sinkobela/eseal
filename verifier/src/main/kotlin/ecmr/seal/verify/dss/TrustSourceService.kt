/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.verify.dss

import eu.europa.esig.dss.spi.x509.ListCertificateSource

interface TrustSourceService {
    fun getTrustSources(): ListCertificateSource
}
