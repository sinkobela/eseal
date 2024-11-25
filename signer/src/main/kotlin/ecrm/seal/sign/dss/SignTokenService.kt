/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.sign.dss

import ecrm.seal.sign.KeystoreType
import ecrm.seal.sign.SignerConfig
import eu.europa.esig.dss.token.*
import eu.europa.esig.dss.token.predicate.ValidAtTimeKeyEntryPredicate
import jakarta.annotation.PostConstruct
import jakarta.inject.Inject
import org.springframework.stereotype.Service
import java.security.KeyStore
import java.util.function.Predicate

@Service
class SignTokenService {

    @Inject
    internal lateinit var config: SignerConfig

    private lateinit var _token: AbstractKeyStoreTokenConnection
    val token: AbstractKeyStoreTokenConnection
        get() = _token

    @PostConstruct
    internal fun init() {
        val pw = KeyStore.PasswordProtection(config.keystorePassword?.toCharArray())
        _token = when (config.keystoreType) {
            KeystoreType.PKCS11 -> {
                val pwc = PrefilledPasswordCallback(pw)
                Pkcs11SignatureToken(config.keystorePath, pwc, config.keySlotId, config.keySlotListIndex, config.extraPkcs11Config)
            }
            KeystoreType.PKCS12 -> {
                Pkcs12SignatureToken(config.keystorePath, pw)
            }
            KeystoreType.JKS -> {
                JKSSignatureToken(config.keystorePath, pw)
            }
        }
        _token.setKeyEntryPredicate(getKeyPredicate())

        // initial test to obtain the key
        getSigningKey()
    }

    fun getSigningKey(): DSSPrivateKeyEntry {
        val pw = config.keyPassword ?: config.keystorePassword
        return if (pw == null) {
            _token.getKey(config.keyAlias)
        } else {
            _token.getKey(config.keyAlias, KeyStore.PasswordProtection(pw.toCharArray()))
        }
    }


    private fun getKeyPredicate(): Predicate<DSSPrivateKeyEntry> {
        return ValidAtTimeKeyEntryPredicate()
    }
}
