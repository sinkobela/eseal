package ecrm.seal.verify.dss

import ecrm.seal.verify.rest.SignatureVerifyResult
import jakarta.inject.Inject
import org.springframework.boot.test.context.SpringBootTest
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest(properties = [
    "ecmr.seal.verify.trust-source=TrustStore",
    "ecmr.seal.verify.truststore.url=src/test/resources/test_truststore.jks",
    "ecmr.seal.verify.truststore.type=JKS",
    "ecmr.seal.verify.truststore.password=123456",
])
class TestVerification {

    @Inject
    lateinit var verifier: VerifierService

    @Test
    fun `test root seal verification`() {
        val rootToken = "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNQ3N3RTZRUk1BOHhEVEFMQmdOVkJBTU1CSFJsYzNRQ0ZGRGtDQUZzejJjeDNuN3FjL21lQVpNQ1JKbkwiLCJ4NXQjUzI1NiI6IkNWRmdNbE9fNTR0YUs4bFdGVzlfeEJaWXZCQzd3Wjd0amJ0UVV2WDVfWXMiLCJ4NWMiOlsiTUlJQkhUQ0J4S0FEQWdFQ0FoUlE1QWdCYk05bk1kNSs2blA1bmdHVEFrU1p5ekFLQmdncWhrak9QUVFEQWpBUE1RMHdDd1lEVlFRRERBUjBaWE4wTUI0WERUSTBNVEV3TmpFMk1UYzFNRm9YRFRRME1URXdOakUyTVRjMU1Gb3dEekVOTUFzR0ExVUVBd3dFZEdWemREQlpNQk1HQnlxR1NNNDlBZ0VHQ0NxR1NNNDlBd0VIQTBJQUJHRTBKMFBUTXE4RmhSZ0p3bGZZVGd6MXk0QkxuWUdWQjhyZm40TkppVlE3bERpKzNERDB4RlRVQVUrVDdUUEN6SytTZytiQVlmUExhUWpuMU93Q1BEd3dDZ1lJS29aSXpqMEVBd0lEU0FBd1JRSWhBTzN5Ukc3MlRnWUdaMkg2UDB1VnVOQnFBOENEYVZJY3hreU5KTXRGWFZNR0FpQWdUbEo3Wjd4Uy8xcUl6enlrK1lzcXhia0MweFZ0QkF4OGIxWHN4ejc4L0E9PSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMwOTk4MjQ1fQ.eyJhZGRpdGlvbmFsUHJvcDEiOnt9LCJhZGRpdGlvbmFsUHJvcDIiOnt9LCJhZGRpdGlvbmFsUHJvcDMiOnt9fQ.I8kjJ2ZT8YEJFDAJ2RX-WpKIdR-IjYFe8Sm1FUz17-TsUeaVxF6DkDoXm_js_NGoKLk8K8u_-PolxMwW7cSZCQ"
        val filename = "test-seal.jwt"
        val report = verifier.verifyJades(rootToken, filename, Instant.now()).getOrThrow()
        assertEquals(SignatureVerifyResult.VALID, report.overallResult())
    }
}
