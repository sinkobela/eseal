/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.sign.rest

import io.swagger.v3.oas.annotations.media.Schema

data class SignRequest(
    @Schema(description = "The claims (JSON Object) to sign.")
    val claims: Map<String, Any>,
    @Schema(description = "Preceding eSeal, which will be referenced in the new eSeal in the preceding_eseal claim.")
    val precedingJadesSeal: String? = null,
)

data class SignResponse(
    @Schema(description = "The signed eSeal")
    val jadesSeal: String,
)
