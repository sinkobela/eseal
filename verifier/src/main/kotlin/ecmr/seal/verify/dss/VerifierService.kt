/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.verify.dss

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import ecmr.seal.verify.VerifierConfig
import ecmr.seal.verify.rest.*
import eu.europa.esig.dss.enumerations.DigestAlgorithm
import eu.europa.esig.dss.enumerations.MimeType
import eu.europa.esig.dss.jades.JWSCompactSerializationParser
import eu.europa.esig.dss.model.InMemoryDocument
import eu.europa.esig.dss.policy.DateUtils
import eu.europa.esig.dss.policy.ValidationPolicy
import eu.europa.esig.dss.validation.SignedDocumentValidator
import eu.europa.esig.dss.validation.reports.Reports
import jakarta.inject.Inject
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.*

@Service
class VerifierService {

    @Inject
    internal lateinit var cvService: CertificateVerifierService
    @Inject
    internal lateinit var policyService: ValidationPolicyService
    @Inject
    internal lateinit var config: VerifierConfig

    fun verify(req: VerifyRequest):  VerifyResponse {
        // calculate following seals from root to child
        val allReports = req.seals.reversed().fold(null as ESeal? to emptyList<VerificationReport>()) { (precedingSeal, reports), nextSeal ->
            val nextReport = verifySeal(req, nextSeal, precedingSeal, req.validationTime)
            nextSeal to reports + nextReport
        }.second.reversed()

        // calculate easily digestible result
        val overallResult = allReports.calculateOverallResult()

        return VerifyResponse(
            overallResult,
            reports = allReports
        )
    }

    private fun verifySeal(req: VerifyRequest, current: ESeal, preceding: ESeal?, validationTime: Instant?): VerificationReport {
        val valTime = validationTime ?: Instant.now()
        val filename = current.filename ?: "${UUID.randomUUID()}.jws"
        val reports = verifyJades(
            current.jadesJwt,
            filename,
            valTime
        ).getOrElse { return VerificationReport(SignatureVerifyResult.FAILED, LinkStatus.INVALID_REFERENCE) }

        // check seal reference
        val referenceResult =  checkSealReference(current.jadesJwt, preceding?.jadesJwt, valTime)
            .getOrElse { LinkStatus.INVALID_REFERENCE }

        // calculate result
        val overallResult = reports.overallResult()

        return VerificationReport(
            overallResult,
            referenceResult = referenceResult,
            simpleReport = config.simpleReport.ifTrue(req.includeSimpleReport) { reports.xmlSimpleReport },
            detailedReport = config.detailedReport.ifTrue(req.includeDetailedReport) { reports.xmlDetailedReport },
            etsiReport = config.etsiReport.ifTrue(req.includeEtsiReport) { reports.xmlValidationReport },
            diagnosticData = config.diagnosticData.ifTrue(req.includeDiagnosticData) { reports.xmlDiagnosticData },
        )
    }

    fun verifyJades(jadesData: String, filename: String, validationTime: Instant): Result<Reports> = runCatching {
        // load the document
        val document = InMemoryDocument(jadesData.byteInputStream(), filename, MimeType.fromMimeTypeString("application/jose"))

        // We create an instance of DocumentValidator
        // It will automatically select the supported validator from the classpath
        val documentValidator = SignedDocumentValidator.fromDocument(document)
        // TODO: restrict to jades types, so that we don't validate other types of documents

        documentValidator.setEnableEtsiValidationReport(true)
        documentValidator.setIncludeSemantics(true)
        documentValidator.setValidationTime(Date.from(validationTime))

        // set certificate verifier
        documentValidator.setCertificateVerifier(cvService.getCertificateVerifier())

        // load policy
        val policy = policyService.getValidationPolicy()

        // execute the validation
        val reports = documentValidator.validateDocument(policy)
        reports
    }

    fun checkSealReference(current: String, preceding: String?, validationTime: Instant): Result<LinkStatus> = runCatching {
        val currentJws = JWSCompactSerializationParser(InMemoryDocument(current.byteInputStream())).parse()
        val currentClaims = currentJws.unverifiedPayload.toJsonObject()

        when (val currentRef = getReferenceDigest(currentClaims).getOrThrow()) {
            null -> {
                if (preceding == null) {
                    LinkStatus.VALID_NO_REFERENCE
                } else {
                    LinkStatus.MISSING_REFERENCE
                }
            }
            else -> {
                if (preceding == null) {
                    LinkStatus.MISSING_REFERENCED_DATA
                } else {
                    val policy = policyService.getValidationPolicy()
                    if (isHashAlgoAcceptable(currentRef.first, policy, validationTime)) {
                        val tokenHash = hashToken(preceding, currentRef.first)
                        if (tokenHash.trim().lowercase() == currentRef.second.trim().lowercase()) {
                            LinkStatus.VALID_REFERENCE
                        } else {
                            LinkStatus.INVALID_REFERENCE
                        }
                    } else {
                        LinkStatus.UNACCEPTABLE_ALGORITHM
                    }
                }
            }
        }

    }

    private fun String.toJsonObject(): Map<String, Any> {
        return jacksonObjectMapper().readValue(this)
    }

    private fun getReferenceDigest(currentClaims: Map<String, Any>): Result<Pair<DigestAlgorithm, String>?> = runCatching {
        (currentClaims["preceding_eseal"] as Map<*, *>?)?.let { reference ->
            val alg = reference["alg"] as String
            val digest = reference["digest"] as String
            DigestAlgorithm.forJAdES(alg) to digest
        }
    }

    private fun hashToken(tokenStr: String, alg: DigestAlgorithm): String {
        val digest = alg.messageDigest.digest(tokenStr.trim().toByteArray())
        return HexFormat.of().formatHex(digest)
    }

    private fun isHashAlgoAcceptable(usedAlg: DigestAlgorithm, policy: ValidationPolicy, validationTime: Instant): Boolean {
        val usedAlgName = usedAlg.getName()
        val isAcceptable = policy.cryptographic.acceptableDigestAlgo.algos.any { it.value == usedAlgName }
        val dateFormat = policy.cryptographic.algoExpirationDate.format
        val isExpired = policy.cryptographic.algoExpirationDate.algos.filter { it.value == usedAlgName }
            .any { validationTime.isAfter(DateUtils.parseDate(dateFormat, it.date).toInstant()) }
        return isAcceptable && !isExpired
    }

}


fun Reports.overallResult(): SignatureVerifyResult {
    return this.etsiValidationReportJaxb.signatureValidationReport.asSequence()
        .map { it.signatureValidationStatus.mainIndication.fromMainIndication() }
        .calculateOverallResult()
}


/**
 * Execute block if the boolean is true, otherwise return null.
 * The boolean can be overridden by the provided override parameter.
 */
private fun <T> Boolean.ifTrue(override: Boolean? = null, block: () -> T): T? {
    val decisionVar = override ?: this
    return if (decisionVar) {
        block()
    } else {
        null
    }
}
