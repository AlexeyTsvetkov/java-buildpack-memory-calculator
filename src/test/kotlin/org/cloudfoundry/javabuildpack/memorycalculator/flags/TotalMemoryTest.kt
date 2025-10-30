/*
 * Copyright 2015-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.cloudfoundry.javabuildpack.memorycalculator.flags

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.cloudfoundry.javabuildpack.memorycalculator.memory.Size

class TotalMemoryTest {

    @Test
    fun `is invalid when negative`() {
        assertNotNull(TotalMemory(-1).validate())
    }

    @Test
    fun `is invalid when zero`() {
        assertNotNull(TotalMemory(0).validate())
    }

    @Test
    fun `is invalid when less than one kibibyte`() {
        assertNotNull(TotalMemory(1023).validate())
    }

    @Test
    fun `is valid when at least one kibibyte`() {
        assertNull(TotalMemory(1024).validate())
    }

    @Test
    fun `parses value`() {
        val total = TotalMemory()
        total.set("1K")
        assertEquals(Size(1024), total.requireSize())
    }
}

