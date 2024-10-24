/*
 * Copyright Open Logistics Foundation
 *
 * Licensed under the Open Logistics Foundation License 1.3.
 * For details on the licensing terms, see the LICENSE file.
 * SPDX-License-Identifier: OLFL-1.3
 */

package ecrm.seal.verify.dss

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest
class TslTrustSourceServiceTest {

    @Autowired
    internal lateinit var tslService: TslTrustSourceService

    @Test
    fun `test load TSL signer certs`() {
        val certs = tslService.tslSignerCerts
        assertEquals(8, certs.size)
    }
}
