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
import kotlin.test.assertNull
import org.cloudfoundry.javabuildpack.memorycalculator.memory.KIBI
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxDirectMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxHeap
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxMetaspace
import org.cloudfoundry.javabuildpack.memorycalculator.memory.ReservedCodeCache
import org.cloudfoundry.javabuildpack.memorycalculator.memory.Size
import org.cloudfoundry.javabuildpack.memorycalculator.memory.Stack

class JVMOptionsTest {

    @Test
    fun `is always valid`() {
        assertNull(JVMOptions().validate())
    }

    @Test
    fun `creates string`() {
        val options = JVMOptions().apply {
            maxDirectMemory = MaxDirectMemory(Size(KIBI))
            maxHeap = MaxHeap(Size(KIBI))
            maxMetaspace = MaxMetaspace(Size(KIBI))
            reservedCodeCache = ReservedCodeCache(Size(KIBI))
            stack = Stack(Size(KIBI))
        }

        assertEquals(
            "-XX:MaxDirectMemorySize=1K -Xmx1K -XX:MaxMetaspaceSize=1K -XX:ReservedCodeCacheSize=1K -Xss1K",
            options.toString()
        )
    }

    @Test
    fun `parses value`() {
        val expected = JVMOptions().apply {
            maxDirectMemory = MaxDirectMemory(Size(KIBI))
            maxHeap = MaxHeap(Size(KIBI))
            maxMetaspace = MaxMetaspace(Size(KIBI))
            reservedCodeCache = ReservedCodeCache(Size(KIBI))
            stack = Stack(Size(KIBI))
        }

        val parsed = JVMOptions()
        parsed.set("-XX:MaxDirectMemorySize=1K -Xmx1K -XX:MaxMetaspaceSize=1K -XX:ReservedCodeCacheSize=1K -Xss1K")

        assertEquals(expected, parsed)
    }
}

