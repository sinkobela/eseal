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
import java.time.Instant
import java.util.*

@RestController
@RequestMapping("/seal/verify")
class VerifyEndpoint {

    @Inject
    internal lateinit var config: VerifierConfig

    @Inject
    lateinit var verifierService: VerifierService

    @PostMapping
    fun verifyJades(@RequestBody req: VerifyRequest): VerifyResponse {
        val filename = req.filename ?: "${UUID.randomUUID()}.jws"
        val reports = verifierService.verifyJades(
            req.jadesData,
            filename,
            req.validationTime ?: Instant.now()
        )

        // calculate result
        val overallResult = reports.etsiValidationReportJaxb.signatureValidationReport.asSequence()
            .map { VerifyResult.fromMainIndication(it.signatureValidationStatus.mainIndication) }
            .let { VerifyResult.calculateOverallResult(it) }

        return VerifyResponse(
            overallResult,
            simpleReport = config.simpleReport.ifTrue { reports.xmlSimpleReport },
            detailedReport = config.detailedReport.ifTrue { reports.xmlDetailedReport },
            etsiReport = config.etsiReport.ifTrue { reports.xmlValidationReport },
            diagnosticData = config.diagnosticData.ifTrue { reports.xmlDiagnosticData },
        )
    }
}

private fun <T> Boolean.ifTrue(block: () -> T): T? = if (this) block() else null
