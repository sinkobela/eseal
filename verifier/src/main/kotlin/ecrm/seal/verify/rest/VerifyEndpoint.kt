/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.rest

import ecrm.seal.verify.dss.VerifierService
import jakarta.inject.Inject
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.*

@RestController
@RequestMapping("/seal/verify")
class VerifyEndpoint {

    @Inject
    lateinit var verifierService: VerifierService

    @PostMapping
    fun verifyJades() {
        val reports = verifierService.verifyJades("jadesData", "${UUID.randomUUID().toString()}.jws")

        // We have 4 reports
        // The diagnostic data which contains all used and static data
        val diagnosticData = reports.diagnosticData
        // The detailed report which is the result of the process of the diagnostic data and the validation policy
        val detailedReport = reports.detailedReport
        // The simple report is a summary of the detailed report (more user-friendly)
        val simpleReport = reports.simpleReport
        // The JAXB representation of the ETSI Validation report (ETSI TS 119 102-2)
        val estiValidationReport = reports.etsiValidationReportJaxb
    }
}
