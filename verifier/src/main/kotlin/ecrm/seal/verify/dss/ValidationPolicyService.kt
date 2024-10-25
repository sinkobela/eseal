/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.dss

import ecrm.seal.verify.VerifierConfig
import ecrm.seal.verify.utils.Utils
import eu.europa.esig.dss.policy.ValidationPolicy
import eu.europa.esig.dss.policy.ValidationPolicyFacade
import jakarta.annotation.PostConstruct
import jakarta.inject.Inject
import org.springframework.stereotype.Service

@Service
class ValidationPolicyService {
    @Inject
    internal lateinit var config: VerifierConfig

    internal val policyData: ByteArray by lazy {
        Utils.loadFile(config.policyUrl)
    }

    @PostConstruct
    internal fun init() {
        // make sure the policy loads
        getValidationPolicy()
    }

    fun getValidationPolicy(): ValidationPolicy? {
        return ValidationPolicyFacade.newFacade().getValidationPolicy(policyData.inputStream())
    }
}
