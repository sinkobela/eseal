/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.sign.rest

import ecrm.seal.sign.SignerConfig
import ecrm.seal.sign.dss.SignerService
import jakarta.inject.Inject
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/seal/verify")
class SignEndpoint {

    @Inject
    internal lateinit var config: SignerConfig

    @Inject
    lateinit var signer: SignerService

    @PostMapping
    fun signJades(@RequestBody req: SignRequest): SignResponse {
        val jadesData = signer.sign(req.claims, req.precedingJadesData)
        return SignResponse(jadesData)
    }
}
