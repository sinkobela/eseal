package ecrm.seal.verify.utils

import kotlin.test.Test
import kotlin.test.assertContentEquals

class UtilsTest {
    @Test
    fun `test classpath resource loading`() {
        val resource = Utils.loadFile("classpath:///utils/test_file.txt")
        assertContentEquals("Hello Wörld!\n".encodeToByteArray(), resource)
    }
}
