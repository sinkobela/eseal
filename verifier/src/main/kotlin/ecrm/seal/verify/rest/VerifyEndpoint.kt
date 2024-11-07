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
            val nextReport = verifySeal(nextSeal, precedingSeal, req.validationTime)
            nextSeal to reports + nextReport
        }.second.reversed()

        // calculate easily digestible result
        val overallResult = allReports.calculateOverallResult()

        return VerifyResponse(
            overallResult,
            reports = allReports
        )
    }

    private fun verifySeal(current: ESeal, preceding: ESeal?, validationTime: Instant?): VerificationReport {
        val filename = current.filename ?: "${UUID.randomUUID()}.jws"
        val reports = verifierService.verifyJades(
            current.jadesJwt,
            filename,
            validationTime ?: Instant.now()
        ).getOrElse { return VerificationReport(SignatureVerifyResult.FAILED, LinkStatus.INVALID_REFERENCE) }

        // check seal reference
        val referenceResult =  verifierService.checkSealReference(current.jadesJwt, preceding?.jadesJwt)
            .getOrElse { LinkStatus.INVALID_REFERENCE }

        // calculate result
        val overallResult = reports.etsiValidationReportJaxb.signatureValidationReport.asSequence()
            .map { it.signatureValidationStatus.mainIndication.fromMainIndication() }
            .calculateOverallResult()

        return VerificationReport(
            overallResult,
            referenceResult = referenceResult,
            simpleReport = config.simpleReport.ifTrue { reports.xmlSimpleReport },
            detailedReport = config.detailedReport.ifTrue { reports.xmlDetailedReport },
            etsiReport = config.etsiReport.ifTrue { reports.xmlValidationReport },
            diagnosticData = config.diagnosticData.ifTrue { reports.xmlDiagnosticData },
        )
    }
}

private fun <T> Boolean.ifTrue(block: () -> T): T? = if (this) block() else null
