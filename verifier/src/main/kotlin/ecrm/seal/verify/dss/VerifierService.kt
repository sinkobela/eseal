package ecrm.seal.verify.dss

import eu.europa.esig.dss.enumerations.MimeType
import eu.europa.esig.dss.jades.validation.JWSCompactDocumentValidator
import eu.europa.esig.dss.model.DSSDocument
import eu.europa.esig.dss.model.FileDocument
import eu.europa.esig.dss.model.InMemoryDocument
import eu.europa.esig.dss.service.crl.OnlineCRLSource
import eu.europa.esig.dss.service.ocsp.OnlineOCSPSource
import eu.europa.esig.dss.spi.validation.CertificateVerifier
import eu.europa.esig.dss.spi.validation.CommonCertificateVerifier
import eu.europa.esig.dss.spi.x509.CommonTrustedCertificateSource
import eu.europa.esig.dss.spi.x509.aia.DefaultAIASource
import eu.europa.esig.dss.validation.SignedDocumentValidator
import eu.europa.esig.dss.validation.reports.Reports
import jakarta.inject.Inject
import java.io.File
import org.springframework.stereotype.Service

@Service
class VerifierService {

    @Inject
    internal lateinit var cvService: CertificateVerifierService
    @Inject
    internal lateinit var policyService: ValidationPolicyService

    fun verifyJades(jadesData: String, filename: String): Reports {
        // load the document
        val document = InMemoryDocument(jadesData.byteInputStream(), filename, MimeType.fromMimeTypeString("application/jose"))

        // We create an instance of DocumentValidator
        // It will automatically select the supported validator from the classpath
        val documentValidator = SignedDocumentValidator.fromDocument(document)

        // set certificate verifier
        documentValidator.setCertificateVerifier(cvService.getCertificateVerifier())

        // load policy
        val policy = policyService.getValidationPolicy()

        // execute the validation
        val reports = documentValidator.validateDocument(policy)
        return reports
    }
}
