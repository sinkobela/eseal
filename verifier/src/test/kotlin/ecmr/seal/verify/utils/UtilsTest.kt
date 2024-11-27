/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecmr.seal.verify.utils

import kotlin.test.Test
import kotlin.test.assertContentEquals

class UtilsTest {
    @Test
    fun `test classpath resource loading`() {
        val resource = Utils.loadFile("classpath:///utils/test_file.txt")
        assertContentEquals("Hello Wörld!\n".encodeToByteArray(), resource)
    }
}
