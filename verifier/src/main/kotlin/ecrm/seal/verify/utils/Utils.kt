/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.utils

import java.io.File
import java.net.URI

const val CLASSPATH_PREFIX = "classpath://"

object Utils {
    fun loadFile(url: String): ByteArray {
        return if (url.startsWith(CLASSPATH_PREFIX)) {
            val cpPath = url.removePrefix(CLASSPATH_PREFIX)
            Utils::class.java.getResourceAsStream(cpPath).use { inputStream ->
                inputStream?.readAllBytes()
                    ?: throw IllegalArgumentException("Classpath resource not found: $cpPath")
            }
        } else if (isFilePath(url)) {
            File(url).toURI().toURL().openStream().readAllBytes()
        } else {
            URI.create(url).toURL().openStream().readAllBytes()
        }
    }

    private fun isFilePath(url: String): Boolean {
        return File(url).exists()
    }
}
