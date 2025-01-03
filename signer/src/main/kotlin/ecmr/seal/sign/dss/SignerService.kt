/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.sign.dss

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.kotlinModule
import ecmr.seal.sign.SignerConfig
import eu.europa.esig.dss.enumerations.*
import eu.europa.esig.dss.jades.JAdESSignatureParameters
import eu.europa.esig.dss.jades.signature.JAdESService
import eu.europa.esig.dss.model.InMemoryDocument
import eu.europa.esig.dss.token.DSSPrivateKeyEntry
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.annotation.PostConstruct
import jakarta.inject.Inject
import org.springframework.stereotype.Service
import java.security.AlgorithmParameters
import java.security.interfaces.ECPublicKey
import java.security.interfaces.EdECPublicKey
import java.security.spec.ECGenParameterSpec
import java.util.HexFormat

private val log = KotlinLogging.logger {  }

@Service
class SignerService {

    @Inject
    internal lateinit var config: SignerConfig

    @Inject
    internal lateinit var certVerifierService: SignerCertificateVerifierService
    @Inject
    internal lateinit var tokenService: SignTokenService

    internal lateinit var refDigestAlg: DigestAlgorithm
    internal lateinit var digestAlg: DigestAlgorithm
    internal var encAlg: EncryptionAlgorithm? = null

    @PostConstruct
    internal fun init() {
        refDigestAlg = DigestAlgorithm.forJavaName(config.referenceDigestAlgorithm)
        digestAlg = DigestAlgorithm.forJavaName(config.signatureDigestAlgorithm)
        encAlg = config.signatureEncryptionAlgorithm?.let { EncryptionAlgorithm.forName(it) }
    }

    fun sign(claims: Map<String, Any>, precedingJadesData: String?): String {
        val certVerifier = certVerifierService.getCertificateVerifier()
        val jadesService = JAdESService(certVerifier)

        val params = JAdESSignatureParameters()
        params.signatureLevel = SignatureLevel.JAdES_BASELINE_B
        params.jwsSerializationType = JWSSerializationType.COMPACT_SERIALIZATION
        params.signaturePackaging = SignaturePackaging.ENVELOPING
        params.signingCertificateDigestMethod = DigestAlgorithm.SHA256

        // load key and determine signature algorithm
        val signingToken = tokenService.token
        val signKey = tokenService.getSigningKey()
        val sigAlg = getSignatureAlgorithm(signKey)
        params.encryptionAlgorithm = sigAlg.encryptionAlgorithm
        params.digestAlgorithm = sigAlg.digestAlgorithm
        params.signingCertificate = signKey.certificate
        params.certificateChain = signKey.certificateChain.asList()

        // build tbs document
        val tbsDoc = buildTbsDocument(claims, precedingJadesData, refDigestAlg)
        val tbs = jadesService.getDataToSign(tbsDoc, params)

        // get signature from token
        val signature = signingToken.sign(tbs, sigAlg, signKey)

        val signedDoc = jadesService.signDocument(tbsDoc, params, signature)
        return signedDoc.openStream().readAllBytes().decodeToString()
    }

    private fun getSignatureAlgorithm(key: DSSPrivateKeyEntry): SignatureAlgorithm {
        // determine enc alg
        val keyEncAlg = key.encryptionAlgorithm
        val selectedEncAlg = encAlg?.let {
            if (keyEncAlg.isEquivalent(it)) {
                it
            } else {
                log.warn { "Key encryption algorithm $keyEncAlg is not compatible with configured algorithm $it" }
                keyEncAlg
            }
        } ?: keyEncAlg

        // determine hash algorithm
        val keySigAlg = when (val pk = key.certificate.publicKey) {
            is ECPublicKey -> sigAlgForKey(pk)
            is EdECPublicKey -> sigAlgForKey(pk)
            // use configured value
            else -> SignatureAlgorithm.getAlgorithm(selectedEncAlg, digestAlg)
        }

        return keySigAlg
    }

    private fun sigAlgForKey(key: EdECPublicKey): SignatureAlgorithm {
        return when (val curveName = key.params.name) {
            "Ed25519" -> SignatureAlgorithm.ED25519
            "Ed448" -> SignatureAlgorithm.ED448
            else -> throw IllegalArgumentException("Unsupported curve $curveName")
        }
    }

    private fun sigAlgForKey(key: ECPublicKey): SignatureAlgorithm {
        val params = AlgorithmParameters.getInstance("EC")
        params.init(key.params)
        return when (val curveName = params.getParameterSpec(ECGenParameterSpec::class.java).name) {
            "1.2.840.10045.3.1.7" -> SignatureAlgorithm.ECDSA_SHA256
            "1.3.132.0.34" -> SignatureAlgorithm.ECDSA_SHA384
            "1.3.132.0.35" -> SignatureAlgorithm.ECDSA_SHA512
            else -> throw IllegalArgumentException("Unsupported curve $curveName}")
        }
    }


    private fun buildTbsDocument(claims: Map<String, Any>, precedingJadesData: String?, digestAlg: DigestAlgorithm): InMemoryDocument {
        val tbsClaims = precedingJadesData?.trim()?.let {
            val digestValue = digestAlg.messageDigest.digest(it.toByteArray())
            val digestStr = HexFormat.of().formatHex(digestValue)
            claims + mapOf("preceding_eseal" to mapOf("alg" to digestAlg.jAdESId, "digest" to digestStr))
        } ?: claims

        val objectMapper = ObjectMapper().registerModule(kotlinModule())
        objectMapper.registerModule(JavaTimeModule())
        val claimsStr = objectMapper.writeValueAsString(tbsClaims)
        return InMemoryDocument(claimsStr.byteInputStream(), null, MimeTypeEnum.JSON)
    }
}
