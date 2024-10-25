/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.sign.rest

data class SignRequest(
    val claims: Map<String, Any>,
    val precedingJadesData: String? = null,
)

data class SignResponse(
    val jadesData: String,
)
