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
import eu.europa.esig.dss.token.AbstractKeyStoreTokenConnection
import eu.europa.esig.dss.token.DSSPrivateKeyEntry
import eu.europa.esig.dss.token.JKSSignatureToken
import eu.europa.esig.dss.token.Pkcs11SignatureToken
import eu.europa.esig.dss.token.Pkcs12SignatureToken
import eu.europa.esig.dss.token.predicate.ValidAtTimeKeyEntryPredicate
import jakarta.annotation.PostConstruct
import jakarta.inject.Inject
import org.springframework.stereotype.Service
import java.security.KeyStore
import java.util.function.Predicate
import kotlin.io.path.Path
import kotlin.io.path.absolute
import kotlin.io.path.pathString

@Service
class SignTokenService {

    @Inject
    internal lateinit var config: SignerConfig

    private lateinit var _token: AbstractKeyStoreTokenConnection
    val token: AbstractKeyStoreTokenConnection
        get() = _token

    @PostConstruct
    internal fun init() {
        println(Path(".").absolute().pathString)
        _token = when (config.keystoreType) {
            KeystoreType.PKCS11 -> {
                Pkcs11SignatureToken(config.keystorePath!!)
                TODO()
            }
            KeystoreType.PKCS12 -> {
                Pkcs12SignatureToken(config.keystorePath!!, KeyStore.PasswordProtection(config.keystorePassword?.toCharArray()))
            }
            KeystoreType.JKS -> {
                JKSSignatureToken(config.keystorePath!!, KeyStore.PasswordProtection(config.keystorePassword?.toCharArray()))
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
