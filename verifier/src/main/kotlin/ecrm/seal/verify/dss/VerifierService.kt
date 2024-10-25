/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.dss

import eu.europa.esig.dss.enumerations.MimeType
import eu.europa.esig.dss.model.InMemoryDocument
import eu.europa.esig.dss.validation.SignedDocumentValidator
import eu.europa.esig.dss.validation.reports.Reports
import jakarta.inject.Inject
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.*

@Service
class VerifierService {

    @Inject
    internal lateinit var cvService: CertificateVerifierService
    @Inject
    internal lateinit var policyService: ValidationPolicyService

    fun verifyJades(jadesData: String, filename: String, validationTime: Instant): Reports {
        // load the document
        val document = InMemoryDocument(jadesData.byteInputStream(), filename, MimeType.fromMimeTypeString("application/jose"))

        // We create an instance of DocumentValidator
        // It will automatically select the supported validator from the classpath
        val documentValidator = SignedDocumentValidator.fromDocument(document)
        // TODO: restrict to jades types, so that we don't validate other types of documents

        documentValidator.setEnableEtsiValidationReport(true)
        documentValidator.setIncludeSemantics(true)
        documentValidator.setValidationTime(Date.from(validationTime))

        // set certificate verifier
        documentValidator.setCertificateVerifier(cvService.getCertificateVerifier())

        // load policy
        val policy = policyService.getValidationPolicy()

        // execute the validation
        val reports = documentValidator.validateDocument(policy)
        return reports
    }
}
