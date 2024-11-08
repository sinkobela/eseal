/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.rest

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonValue
import eu.europa.esig.dss.enumerations.Indication
import java.time.Instant

data class VerifyRequest(
    /**
     * The eSeal and predecessors if they exist.
     * The predecessors must be in the ordered from latest to oldest.
     */
    @JsonProperty("eSeals")
    val seals: List<ESeal>,
    /**
     * The time to use for validation.
     * If not present, the current time will be used.
     */
    val validationTime: Instant? = null,

    /**
     * Overwrite default setting for report include (Simple Report).
     */
    val includeSimpleReport: Boolean? = null,
    /**
     * Overwrite default setting for report include (Detailed Report).
     */
    val includeDetailedReport: Boolean? = null,
    /**
     * Overwrite default setting for report include (ETSI Report).
     */
    val includeEtsiReport: Boolean? = null,
    /**
     * Overwrite default setting for report include (Diagnostic Data).
     */
    val includeDiagnosticData: Boolean?  = null,
)

data class ESeal(
    /**
     * eSeal data in the form of a JAdES JWT.
     */
    val jadesJwt: String,
    /**
     * The filename to use in the report.
     * If not present, a random UUID will be used.
     */
    val filename: String? = null,
)


data class VerifyResponse(
    val result: SealVerifyResult,
    val reports: List<VerificationReport>
)

data class VerificationReport(
    val signatureResult: SignatureVerifyResult,
    val referenceResult: LinkStatus,
    val simpleReport: String? = null,
    val detailedReport: String? = null,
    val etsiReport: String? = null,
    val diagnosticData: String? = null,
)

enum class SignatureVerifyResult(@JsonValue val typeName: String) {
    VALID("Valid"),
    INDETERMINATE("Indeterminate"),
    FAILED("Failed"),
    ;
}

enum class LinkStatus(@JsonValue val typeName: String) {
    VALID_REFERENCE("ValidReference"),
    VALID_NO_REFERENCE("ValidNoReference"),
    INVALID_REFERENCE("InvalidReference"),
    UNACCEPTABLE_ALGORITHM("UnacceptableAlgorithm"),
    MISSING_REFERENCED_DATA("MissingReferencedData"),
    MISSING_REFERENCE("MissingReference"),
    ;
}

enum class SealVerifyResult(@JsonValue val typeName: String) {
    VALID("Valid"),
    INDETERMINATE("Indeterminate"),
    INVALID("Invalid"),
    ;
}


fun Indication.fromMainIndication() = when (this) {
    Indication.TOTAL_PASSED -> SignatureVerifyResult.VALID
    Indication.INDETERMINATE -> SignatureVerifyResult.INDETERMINATE
    Indication.TOTAL_FAILED -> SignatureVerifyResult.FAILED
    Indication.NO_SIGNATURE_FOUND -> SignatureVerifyResult.FAILED
    else -> throw RuntimeException("Unexpected main indication: $this")
}

fun Sequence<SignatureVerifyResult>.calculateOverallResult(): SignatureVerifyResult {
    return this.reduceOrNull { acc, next ->
        combineResultSignature(acc, next)
    } ?: SignatureVerifyResult.FAILED
}

private fun combineResultSignature(r1: SignatureVerifyResult, r2: SignatureVerifyResult): SignatureVerifyResult {
    return if (r1 > r2) r1 else r2
}

fun List<VerificationReport>.calculateOverallResult(): SealVerifyResult {
    // start with last entry where we expect no reference
    val rootResult = this.last().toSealResult()
    // run for all others
    return this.dropLast(1).fold(rootResult) { acc, next ->
        val curResult = next.toSealResult()
        combineResultSeal(acc, curResult)
    }
}

private fun combineResultSeal(r1: SealVerifyResult, r2: SealVerifyResult): SealVerifyResult {
    return if (r1 > r2) r1 else r2
}

private fun SignatureVerifyResult.toSealResult(): SealVerifyResult {
    return when (this) {
        SignatureVerifyResult.VALID -> SealVerifyResult.VALID
        SignatureVerifyResult.INDETERMINATE -> SealVerifyResult.INDETERMINATE
        SignatureVerifyResult.FAILED -> SealVerifyResult.INVALID
    }
}

private fun LinkStatus.toSealResult(): SealVerifyResult {
    return when (this) {
        LinkStatus.VALID_REFERENCE -> SealVerifyResult.VALID
        LinkStatus.VALID_NO_REFERENCE -> SealVerifyResult.VALID
        LinkStatus.INVALID_REFERENCE -> SealVerifyResult.INVALID
        LinkStatus.UNACCEPTABLE_ALGORITHM -> SealVerifyResult.INVALID
        LinkStatus.MISSING_REFERENCED_DATA -> SealVerifyResult.INVALID
        LinkStatus.MISSING_REFERENCE -> SealVerifyResult.INVALID
    }
}

private fun VerificationReport.toSealResult(): SealVerifyResult {
    val signResult = this.signatureResult.toSealResult()
    val linkResult = this.referenceResult.toSealResult()
    return combineResultSeal(signResult, linkResult)
}
