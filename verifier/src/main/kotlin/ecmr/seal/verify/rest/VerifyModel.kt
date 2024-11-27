/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.verify.rest

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonValue
import eu.europa.esig.dss.enumerations.Indication
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant

data class VerifyRequest(
    /**
     * The eSeal and predecessors if they exist.
     * The predecessors must be in the ordered from latest to oldest.
     */
    @Schema(description = "The eSeal and predecessors if they exist. The predecessors must be in the ordered from latest to oldest.")
    @JsonProperty("eSeals")
    val seals: List<ESeal>,
    /**
     * The time to use for validation.
     * If not present, the current time will be used.
     */
    @Schema(description = "The time to use for validation. If not present, the current time will be used.")
    val validationTime: Instant? = null,

    /**
     * Overwrite default setting for report include (Simple Report).
     */
    @Schema(description = "Overwrite default setting for report include (Simple Report).")
    val includeSimpleReport: Boolean? = null,
    /**
     * Overwrite default setting for report include (Detailed Report).
     */
    @Schema(description = "Overwrite default setting for report include (Detailed Report).")
    val includeDetailedReport: Boolean? = null,
    /**
     * Overwrite default setting for report include (ETSI Report).
     */
    @Schema(description = "Overwrite default setting for report include (ETSI Report).")
    val includeEtsiReport: Boolean? = null,
    /**
     * Overwrite default setting for report include (Diagnostic Data).
     */
    @Schema(description = "Overwrite default setting for report include (Diagnostic Data).")
    val includeDiagnosticData: Boolean?  = null,
)

data class ESeal(
    /**
     * eSeal data in the form of a JAdES JWT.
     */
    @Schema(description = "eSeal data in the form of a JAdES JWT.")
    val jadesJwt: String,
    /**
     * The filename to use in the report.
     * If not present, a random UUID will be used.
     */
    @Schema(description = "The filename used in the report. If not present, a random UUID will be used.")
    val filename: String? = null,
)


data class VerifyResponse(
    @Schema(description = "The combined result of all eSeal verifications.")
    val result: SealVerifyResult,
    @Schema(description = "The individual verification reports for each eSeal in the same order as in the request.")
    val reports: List<VerificationReport>
)

data class VerificationReport(
    @Schema(description = "The result of the signature verification.")
    val signatureResult: SignatureVerifyResult,
    @Schema(description = "The result of the seal reference verification.")
    val referenceResult: LinkStatus,
    @Schema(description = "The signature verification report in simple format (XML).")
    val simpleReport: String? = null,
    @Schema(description = "The signature verification report in detailed format (XML).")
    val detailedReport: String? = null,
    @Schema(description = "The signature verification report in ETSI standard format (XML).")
    val etsiReport: String? = null,
    @Schema(description = "The signature verification diagnostic data (XML).")
    val diagnosticData: String? = null,
)

enum class SignatureVerifyResult(@JsonValue val typeName: String) {
    @Schema(description = "The signature is valid.")
    VALID("Valid"),
    @Schema(description = "The signature could not be verified completely. This is usually caused by missing data such as revocation, intermediate certificates and so on.")
    INDETERMINATE("Indeterminate"),
    @Schema(description = "The signature is invalid.")
    FAILED("Failed"),
    ;
}

enum class LinkStatus(@JsonValue val typeName: String) {
    @Schema(description = "The reference to the preceding seal is valid.")
    VALID_REFERENCE("ValidReference"),
    @Schema(description = "The seal is the root, so there is no reference to a preceding seal.")
    VALID_NO_REFERENCE("ValidNoReference"),
    @Schema(description = "The reference to the preceding seal is invalid.")
    INVALID_REFERENCE("InvalidReference"),
    @Schema(description = "The digest algorithm used for the reference is not acceptable.")
    UNACCEPTABLE_ALGORITHM("UnacceptableAlgorithm"),
    @Schema(description = "The data referenced by the seal is missing.")
    MISSING_REFERENCED_DATA("MissingReferencedData"),
    @Schema(description = "The reference to the provided preceding seal is missing in the seal.")
    MISSING_REFERENCE("MissingReference"),
    ;
}

enum class SealVerifyResult(@JsonValue val typeName: String) {
    @Schema(description = "The seal is valid.")
    VALID("Valid"),
    @Schema(description = "The seal could not be verified completely. This is usually caused by missing data such as referenced seal, revocation, intermediate certificates and so on.")
    INDETERMINATE("Indeterminate"),
    @Schema(description = "The seal is invalid. This especially includes invalid hashes or signatures.")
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
