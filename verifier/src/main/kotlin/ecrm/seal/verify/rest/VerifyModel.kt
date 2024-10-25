/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.rest

import com.fasterxml.jackson.annotation.JsonValue
import eu.europa.esig.dss.enumerations.Indication
import java.time.Instant

data class VerifyRequest(
    /**
     * The JADES data to verify.
     * This can be either in the form of a compact or JSON JWS.
     */
    val jadesData: String,
    /**
     * The filename to use in the report.
     * If not present, a random UUID will be used.
     */
    val filename: String? = null,
    /**
     * The time to use for validation.
     * If not present, the current time will be used.
     */
    val validationTime: Instant? = null,
)

data class VerifyResponse(
    val result: VerifyResult,
    val simpleReport: String? = null,
    val detailedReport: String? = null,
    val etsiReport: String? = null,
    val diagnosticData: String? = null,
)

enum class VerifyResult(@JsonValue val typeName: String) {
    VALID("Valid"),
    INDETERMINATE("Indeterminate"),
    FAILED("Failed"),
    ;

    companion object {
        fun fromMainIndication(indication: Indication) = when (indication) {
            Indication.TOTAL_PASSED -> VALID
            Indication.INDETERMINATE -> INDETERMINATE
            Indication.TOTAL_FAILED -> FAILED
            Indication.NO_SIGNATURE_FOUND -> FAILED
            else -> throw RuntimeException("Unexpected main indication: $indication")
        }

        fun calculateOverallResult(results: Sequence<VerifyResult>): VerifyResult {
            return results.reduceOrNull { acc, next ->
                VerifyResult.combineResult(acc, next)
            } ?: FAILED
        }

        fun combineResult(r1: VerifyResult, r2: VerifyResult): VerifyResult {
            return if (r1 > r2) r1 else r2
        }
    }
}
