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
            testData.expected, VerifyResult.calculateOverallResult(
                testData.data
            )
        )
    }
}

data class ResultTestData(
    val expected: VerifyResult,
    val data: Sequence<VerifyResult>,
)

private class ResultArgProvider : ArgumentsProvider {
    override fun provideArguments(context: ExtensionContext?): Stream<out Arguments> {
        return Stream.of(
            Arguments.of(
                ResultTestData(
                    VerifyResult.VALID,
                    sequenceOf(VerifyResult.VALID)
                )
            ),
            Arguments.of(
                ResultTestData(
                    VerifyResult.INDETERMINATE,
                    sequenceOf(VerifyResult.INDETERMINATE)
                )
            ),
            Arguments.of(
                ResultTestData(
                    VerifyResult.FAILED,
                    sequenceOf(VerifyResult.FAILED)
                )
            ),
            Arguments.of(
                ResultTestData(
                    VerifyResult.FAILED,
                    sequenceOf(VerifyResult.INDETERMINATE, VerifyResult.FAILED)
                )
            ),
            Arguments.of(
                ResultTestData(
                    VerifyResult.INDETERMINATE,
                    sequenceOf(VerifyResult.VALID, VerifyResult.INDETERMINATE)
                )
            ),
            Arguments.of(
                ResultTestData(
                    VerifyResult.FAILED,
                    sequenceOf(VerifyResult.VALID, VerifyResult.INDETERMINATE, VerifyResult.FAILED)
                )
            ),
            Arguments.of(
                ResultTestData(
                    VerifyResult.FAILED,
                    sequenceOf(VerifyResult.INDETERMINATE, VerifyResult.FAILED, VerifyResult.VALID)
                )
            ),
        )
    }

}
