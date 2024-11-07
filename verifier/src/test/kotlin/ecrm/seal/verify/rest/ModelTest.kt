/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.rest

import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.ArgumentsProvider
import org.junit.jupiter.params.provider.ArgumentsSource
import java.util.stream.Stream
import kotlin.test.assertEquals

class ModelTest {


    @ParameterizedTest
    @ArgumentsSource(ResultArgProvider::class)
    fun `test result combination`(testData: ResultTestData) {
        assertEquals(
            testData.expected, SignatureVerifyResult.calculateOverallResult(
                testData.data
            )
        )
    }
}

data class ResultTestData(
    val expected: SignatureVerifyResult,
    val data: Sequence<SignatureVerifyResult>,
)

private class ResultArgProvider : ArgumentsProvider {
    override fun provideArguments(context: ExtensionContext?): Stream<out Arguments> {
        return Stream.of(
            Arguments.of(
                ResultTestData(
                    SignatureVerifyResult.VALID,
                    sequenceOf(SignatureVerifyResult.VALID)
                )
            ),
            Arguments.of(
                ResultTestData(
                    SignatureVerifyResult.INDETERMINATE,
                    sequenceOf(SignatureVerifyResult.INDETERMINATE)
                )
            ),
            Arguments.of(
                ResultTestData(
                    SignatureVerifyResult.FAILED,
                    sequenceOf(SignatureVerifyResult.FAILED)
                )
            ),
            Arguments.of(
                ResultTestData(
                    SignatureVerifyResult.FAILED,
                    sequenceOf(SignatureVerifyResult.INDETERMINATE, SignatureVerifyResult.FAILED)
                )
            ),
            Arguments.of(
                ResultTestData(
                    SignatureVerifyResult.INDETERMINATE,
                    sequenceOf(SignatureVerifyResult.VALID, SignatureVerifyResult.INDETERMINATE)
                )
            ),
            Arguments.of(
                ResultTestData(
                    SignatureVerifyResult.FAILED,
                    sequenceOf(SignatureVerifyResult.VALID, SignatureVerifyResult.INDETERMINATE, SignatureVerifyResult.FAILED)
                )
            ),
            Arguments.of(
                ResultTestData(
                    SignatureVerifyResult.FAILED,
                    sequenceOf(SignatureVerifyResult.INDETERMINATE, SignatureVerifyResult.FAILED, SignatureVerifyResult.VALID)
                )
            ),
        )
    }

}
