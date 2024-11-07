package ecrm.seal.verify.dss

import ecrm.seal.verify.rest.*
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
    lateinit var verifier: VerifyEndpoint

    @Test
    fun `test root seal verification`() {
        // generated with dev profile
        val rootToken = "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNQ3N3RTZRUk1BOHhEVEFMQmdOVkJBTU1CSFJsYzNRQ0ZGRGtDQUZzejJjeDNuN3FjL21lQVpNQ1JKbkwiLCJ4NXQjUzI1NiI6IkNWRmdNbE9fNTR0YUs4bFdGVzlfeEJaWXZCQzd3Wjd0amJ0UVV2WDVfWXMiLCJ4NWMiOlsiTUlJQkhUQ0J4S0FEQWdFQ0FoUlE1QWdCYk05bk1kNSs2blA1bmdHVEFrU1p5ekFLQmdncWhrak9QUVFEQWpBUE1RMHdDd1lEVlFRRERBUjBaWE4wTUI0WERUSTBNVEV3TmpFMk1UYzFNRm9YRFRRME1URXdOakUyTVRjMU1Gb3dEekVOTUFzR0ExVUVBd3dFZEdWemREQlpNQk1HQnlxR1NNNDlBZ0VHQ0NxR1NNNDlBd0VIQTBJQUJHRTBKMFBUTXE4RmhSZ0p3bGZZVGd6MXk0QkxuWUdWQjhyZm40TkppVlE3bERpKzNERDB4RlRVQVUrVDdUUEN6SytTZytiQVlmUExhUWpuMU93Q1BEd3dDZ1lJS29aSXpqMEVBd0lEU0FBd1JRSWhBTzN5Ukc3MlRnWUdaMkg2UDB1VnVOQnFBOENEYVZJY3hreU5KTXRGWFZNR0FpQWdUbEo3Wjd4Uy8xcUl6enlrK1lzcXhia0MweFZ0QkF4OGIxWHN4ejc4L0E9PSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMwOTk4MjQ1fQ.eyJhZGRpdGlvbmFsUHJvcDEiOnt9LCJhZGRpdGlvbmFsUHJvcDIiOnt9LCJhZGRpdGlvbmFsUHJvcDMiOnt9fQ.I8kjJ2ZT8YEJFDAJ2RX-WpKIdR-IjYFe8Sm1FUz17-TsUeaVxF6DkDoXm_js_NGoKLk8K8u_-PolxMwW7cSZCQ"
        val filename = "test-seal-root.jwt"

        val verifResult = verifier.verifyJades(VerifyRequest(listOf(
            ESeal(rootToken, filename)
        ), validationTime = Instant.parse("2024-11-08T00:00:00Z")))

        assertEquals(1, verifResult.reports.size)
        assertEquals(SignatureVerifyResult.VALID, verifResult.reports[0].signatureResult)
        assertEquals(LinkStatus.VALID_NO_REFERENCE, verifResult.reports[0].referenceResult)
        assertEquals(SealVerifyResult.VALID, verifResult.result)
    }

    @Test
    fun `test child seal verification`() {
        // generated with dev profile
        val rootToken = "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNQ3N3RTZRUk1BOHhEVEFMQmdOVkJBTU1CSFJsYzNRQ0ZGRGtDQUZzejJjeDNuN3FjL21lQVpNQ1JKbkwiLCJ4NXQjUzI1NiI6IkNWRmdNbE9fNTR0YUs4bFdGVzlfeEJaWXZCQzd3Wjd0amJ0UVV2WDVfWXMiLCJ4NWMiOlsiTUlJQkhUQ0J4S0FEQWdFQ0FoUlE1QWdCYk05bk1kNSs2blA1bmdHVEFrU1p5ekFLQmdncWhrak9QUVFEQWpBUE1RMHdDd1lEVlFRRERBUjBaWE4wTUI0WERUSTBNVEV3TmpFMk1UYzFNRm9YRFRRME1URXdOakUyTVRjMU1Gb3dEekVOTUFzR0ExVUVBd3dFZEdWemREQlpNQk1HQnlxR1NNNDlBZ0VHQ0NxR1NNNDlBd0VIQTBJQUJHRTBKMFBUTXE4RmhSZ0p3bGZZVGd6MXk0QkxuWUdWQjhyZm40TkppVlE3bERpKzNERDB4RlRVQVUrVDdUUEN6SytTZytiQVlmUExhUWpuMU93Q1BEd3dDZ1lJS29aSXpqMEVBd0lEU0FBd1JRSWhBTzN5Ukc3MlRnWUdaMkg2UDB1VnVOQnFBOENEYVZJY3hreU5KTXRGWFZNR0FpQWdUbEo3Wjd4Uy8xcUl6enlrK1lzcXhia0MweFZ0QkF4OGIxWHN4ejc4L0E9PSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMwOTk4MjQ1fQ.eyJhZGRpdGlvbmFsUHJvcDEiOnt9LCJhZGRpdGlvbmFsUHJvcDIiOnt9LCJhZGRpdGlvbmFsUHJvcDMiOnt9fQ.I8kjJ2ZT8YEJFDAJ2RX-WpKIdR-IjYFe8Sm1FUz17-TsUeaVxF6DkDoXm_js_NGoKLk8K8u_-PolxMwW7cSZCQ"
        val rootFilename = "test-seal-root.jwt"
        val childToken = "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNQ3N3RTZRUk1BOHhEVEFMQmdOVkJBTU1CSFJsYzNRQ0ZGRGtDQUZzejJjeDNuN3FjL21lQVpNQ1JKbkwiLCJ4NXQjUzI1NiI6IkNWRmdNbE9fNTR0YUs4bFdGVzlfeEJaWXZCQzd3Wjd0amJ0UVV2WDVfWXMiLCJ4NWMiOlsiTUlJQkhUQ0J4S0FEQWdFQ0FoUlE1QWdCYk05bk1kNSs2blA1bmdHVEFrU1p5ekFLQmdncWhrak9QUVFEQWpBUE1RMHdDd1lEVlFRRERBUjBaWE4wTUI0WERUSTBNVEV3TmpFMk1UYzFNRm9YRFRRME1URXdOakUyTVRjMU1Gb3dEekVOTUFzR0ExVUVBd3dFZEdWemREQlpNQk1HQnlxR1NNNDlBZ0VHQ0NxR1NNNDlBd0VIQTBJQUJHRTBKMFBUTXE4RmhSZ0p3bGZZVGd6MXk0QkxuWUdWQjhyZm40TkppVlE3bERpKzNERDB4RlRVQVUrVDdUUEN6SytTZytiQVlmUExhUWpuMU93Q1BEd3dDZ1lJS29aSXpqMEVBd0lEU0FBd1JRSWhBTzN5Ukc3MlRnWUdaMkg2UDB1VnVOQnFBOENEYVZJY3hreU5KTXRGWFZNR0FpQWdUbEo3Wjd4Uy8xcUl6enlrK1lzcXhia0MweFZ0QkF4OGIxWHN4ejc4L0E9PSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMxMDA0MDg0fQ.eyJhZGRpdGlvbmFsUHJvcDEiOnt9LCJhZGRpdGlvbmFsUHJvcDIiOnt9LCJhZGRpdGlvbmFsUHJvcDMiOnt9LCJjaGlsZFByb3AiOiLCoUkgw6RtIG5ldyEiLCJwcmVjZWRpbmdfZXNlYWwiOnsiYWxnIjoiUzI1NiIsImRpZ2VzdCI6IjFlOTZmOTMwODNlZmVjMDdmNmMwOTdiNWQyOGJjYWY2ZDViMTBiOTRhMjJkNTNhYjRhZWFmYTNiMWE5YjcwNTQifX0.P8H4vLrzvlnsfuVWUOIHTIH2mVMoWJIv2N4qgFAKFAAltXG4H8f5mErvDNEiGoDBZ_LDnK4YBIZuEbj0PotF1A"
        val childFilename = "test-seal-child.jwt"

        val verifResult = verifier.verifyJades(VerifyRequest(listOf(
            ESeal(childToken, childFilename),
            ESeal(rootToken, rootFilename),
        ), validationTime = Instant.parse("2024-11-08T00:00:00Z")))

        assertEquals(2, verifResult.reports.size)
        assertEquals(SignatureVerifyResult.VALID, verifResult.reports[0].signatureResult)
        assertEquals(LinkStatus.VALID_REFERENCE, verifResult.reports[0].referenceResult)
        assertEquals(SignatureVerifyResult.VALID, verifResult.reports[1].signatureResult)
        assertEquals(LinkStatus.VALID_NO_REFERENCE, verifResult.reports[1].referenceResult)
        assertEquals(SealVerifyResult.VALID, verifResult.result)
    }
}
