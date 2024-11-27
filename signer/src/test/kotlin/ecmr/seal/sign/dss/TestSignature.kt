/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.sign.dss

import com.fasterxml.jackson.module.kotlin.jsonMapper
import com.fasterxml.jackson.module.kotlin.readValue
import eu.europa.esig.dss.enumerations.DigestAlgorithm
import jakarta.inject.Inject
import org.jose4j.jwa.AlgorithmConstraints
import org.jose4j.jws.AlgorithmIdentifiers
import org.jose4j.jws.JsonWebSignature
import org.springframework.boot.test.context.SpringBootTest
import java.security.PublicKey
import java.util.HexFormat
import kotlin.collections.get
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue


@SpringBootTest(properties = [
    "ecmr.seal.sign.keystore-type=PKCS12",
    "ecmr.seal.sign.keystore-path=src/test/resources/test_ks.p12",
    "ecmr.seal.sign.keystore-password=123456",
    "ecmr.seal.sign.key-alias=test_p256",
    "ecmr.seal.sign.key-password=12345",
])
class PKCS12P256: TestSignature() {
    @Test
    fun testSign() = testSignBase()
}

@SpringBootTest(properties = [
    "ecmr.seal.sign.keystore-type=PKCS12",
    "ecmr.seal.sign.keystore-path=src/test/resources/test_ks.p12",
    "ecmr.seal.sign.keystore-password=123456",
    "ecmr.seal.sign.key-alias=test_p384",
    "ecmr.seal.sign.key-password=12345",
])
class PKCS12P384: TestSignature() {
    @Test
    fun testSign() = testSignBase()
}

@SpringBootTest(properties = [
    "ecmr.seal.sign.keystore-type=PKCS12",
    "ecmr.seal.sign.keystore-path=src/test/resources/test_ks.p12",
    "ecmr.seal.sign.keystore-password=123456",
    "ecmr.seal.sign.key-alias=test_p521",
    "ecmr.seal.sign.key-password=12345",
])
class PKCS12P521: TestSignature() {
    @Test
    fun testSign() = testSignBase()
}

@SpringBootTest(properties = [
    "ecmr.seal.sign.keystore-type=PKCS12",
    "ecmr.seal.sign.keystore-path=src/test/resources/test_ks.p12",
    "ecmr.seal.sign.keystore-password=123456",
    "ecmr.seal.sign.key-alias=test_ed25519",
    "ecmr.seal.sign.key-password=12345",
])
class PKCS12Ed25519: TestSignature() {
    @Test
    fun testSign() = testSignBase()
}

@SpringBootTest(properties = [
    "ecmr.seal.sign.keystore-type=PKCS12",
    "ecmr.seal.sign.keystore-path=src/test/resources/test_ks.p12",
    "ecmr.seal.sign.keystore-password=123456",
    "ecmr.seal.sign.key-alias=test_ed448",
    "ecmr.seal.sign.key-password=12345",
])
class PKCS12Ed448: TestSignature() {
    @Test
    fun testSign() = testSignBase()
}

@SpringBootTest(properties = [
    "ecmr.seal.sign.keystore-type=PKCS12",
    "ecmr.seal.sign.keystore-path=src/test/resources/test_ks.p12",
    "ecmr.seal.sign.keystore-password=123456",
    "ecmr.seal.sign.key-alias=test_rsa",
    "ecmr.seal.sign.key-password=123456",
])
class PKCS12RSA: TestSignature() {
    @Test
    fun testSign() = testSignBase()
}

@SpringBootTest(properties = [
    "ecmr.seal.sign.keystore-type=PKCS12",
    "ecmr.seal.sign.keystore-path=src/test/resources/test_ks.p12",
    "ecmr.seal.sign.keystore-password=123456",
    "ecmr.seal.sign.key-alias=test_rsapss",
])
class PKCS12RSAPSSNoEntryPass: TestSignature() {
    @Test
    fun testSign() = testSignBase()
}

@SpringBootTest(properties = [
    "ecmr.seal.sign.keystore-type=JKS",
    "ecmr.seal.sign.keystore-path=src/test/resources/test_ks.jks",
    "ecmr.seal.sign.key-alias=test_p256",
    "ecmr.seal.sign.key-password=12345",
])
class JKSP256: TestSignature() {
    @Test
    fun testSign() = testSignBase()
}


open class TestSignature {
    @Inject
    lateinit var signer: SignerService
    @Inject
    lateinit var tokenService: SignTokenService


    fun testSignBase() {
        val claims = mapOf(
            "claim1" to "value1",
            "claim2" to "value2",
        )
        val jwtPreceding = signer.sign(claims, null)
        val newClaims = claims + mapOf("claim3" to "value3")
        val jwtChild = signer.sign(newClaims, jwtPreceding)

        val key = tokenService.getSigningKey().certificate.publicKey
        val validatedClaimsPreceding = validateJws(jwtPreceding, key)
        val validatedClaimsChild = validateJws(jwtChild, key)

        // validate digest
        val claimedDigest = (validatedClaimsChild["preceding_eseal"] as Map<*, *>)["digest"] as String
        val calcDigest = DigestAlgorithm.SHA256.messageDigest.digest(jwtPreceding.toByteArray()).let {
            HexFormat.of().formatHex(it)
        }
        assertEquals(claimedDigest, calcDigest)
    }

    private fun validateJws(jwsStr: String, signingKey: PublicKey): Map<String, Any> {
        val jws = JsonWebSignature().apply {
            setAlgorithmConstraints(
                AlgorithmConstraints(
                    AlgorithmConstraints.ConstraintType.PERMIT,
                    AlgorithmIdentifiers.ECDSA_USING_P256_CURVE_AND_SHA256,
                    AlgorithmIdentifiers.ECDSA_USING_P384_CURVE_AND_SHA384,
                    AlgorithmIdentifiers.ECDSA_USING_P521_CURVE_AND_SHA512,
                    AlgorithmIdentifiers.EDDSA,
                    AlgorithmIdentifiers.RSA_USING_SHA256,
                    AlgorithmIdentifiers.RSA_USING_SHA384,
                    AlgorithmIdentifiers.RSA_USING_SHA512,
                    AlgorithmIdentifiers.RSA_PSS_USING_SHA256,
                    AlgorithmIdentifiers.RSA_PSS_USING_SHA384,
                    AlgorithmIdentifiers.RSA_PSS_USING_SHA512
                )
            )
            compactSerialization = jwsStr
            key = signingKey
        }
        assertTrue(jws.verifySignature(), "Seal verification failed")
        return jsonMapper {  }.readValue(jws.payload)
    }
}
