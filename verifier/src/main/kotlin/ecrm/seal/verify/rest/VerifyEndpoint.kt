/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.rest

import ecrm.seal.verify.VerifierConfig
import ecrm.seal.verify.dss.VerifierService
import ecrm.seal.verify.dss.overallResult
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.inject.Inject
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebInputException
import java.time.Instant
import java.util.*

@RestController
@RequestMapping("/seal/verify")
class VerifyEndpoint {

    @Inject
    internal lateinit var config: VerifierConfig

    @Inject
    lateinit var verifierService: VerifierService

    @Operation(
        summary = "Verifies an eSeal and it's predecessors.",
        description = "Verifies an eSeal and it's predecessors. " +
            "While each eSeal will be verified individually, the verification will indicate failures if not all preceding eSeals are provided. " +
            "The eSeals must be provided in the order from latest to oldest.",
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Verification result of the eSeals",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = VerifyResponse::class))],
            ),
            // TODO: add error responses
        ]
    )
    @PostMapping(
        consumes = ["application/json"],
        produces = ["application/json"],
    )
    fun verifyJades(@RequestBody req: VerifyRequest): VerifyResponse {
        // require at least one seal
        if (req.seals.isEmpty()) {
            throw ServerWebInputException("No eSeals provided")
        }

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
        val reports = verifierService.verifyJades(
            current.jadesJwt,
            filename,
            valTime
        ).getOrElse { return VerificationReport(SignatureVerifyResult.FAILED, LinkStatus.INVALID_REFERENCE) }

        // check seal reference
        val referenceResult =  verifierService.checkSealReference(current.jadesJwt, preceding?.jadesJwt, valTime)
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
