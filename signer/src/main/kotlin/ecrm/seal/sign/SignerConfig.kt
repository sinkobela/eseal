/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.sign

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties("ecmr.seal.sign")
class SignerConfig {

    lateinit var referenceDigestAlgorithm: String
    lateinit var signatureDigestAlgorithm: String
    var signatureEncryptionAlgorithm: String? = null

    lateinit var keystoreType: KeystoreType
    lateinit var keystorePath: String
    var keystorePassword: String? = null
    lateinit var keyAlias: String
    var keyPassword: String? = null

    // PKCS11 specific
    var keySlotId: Int = 0
    var keySlotListIndex: Int = -1
    var extraPkcs11Config: String? = null
}

enum class KeystoreType {
    PKCS11,
    PKCS12,
    JKS
}
