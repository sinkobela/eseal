/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.verify.rest

import ecmr.seal.verify.dss.VerifierService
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

@RestController
@RequestMapping("/seal/verify")
class VerifyEndpoint {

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

        return verifierService.verify(req)
    }
}
