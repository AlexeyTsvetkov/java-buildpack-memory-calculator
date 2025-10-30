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

package org.cloudfoundry.javabuildpack.memorycalculator.memory

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SizeTest {

    @Test
    fun `formats bytes`() {
        assertEquals("0", Size(1023).toString())
    }

    @Test
    fun `formats kibi`() {
        assertEquals("1K", Size(KIBI + 1023).toString())
    }

    @Test
    fun `formats mibi`() {
        assertEquals("1M", Size(MIBI + 1023).toString())
    }

    @Test
    fun `formats gibi`() {
        assertEquals("1G", Size(GIBI + 1023).toString())
    }

    @Test
    fun `formats tibi`() {
        assertEquals("1T", Size(TIBI + 1023).toString())
    }

    @Test
    fun `formats larger than tibi`() {
        assertEquals("1024T", Size((TIBI * 1024) + 1023).toString())
    }

    @Test
    fun `parses bytes`() {
        assertEquals(Size(1), Size.parse("1"))
        assertEquals(Size(1), Size.parse("1b"))
    }

    @Test
    fun `parses units`() {
        assertEquals(Size(KIBI), Size.parse("1k"))
        assertEquals(Size(KIBI), Size.parse("1K"))
        assertEquals(Size(MIBI), Size.parse("1m"))
        assertEquals(Size(MIBI), Size.parse("1M"))
        assertEquals(Size(GIBI), Size.parse("1g"))
        assertEquals(Size(GIBI), Size.parse("1G"))
        assertEquals(Size(TIBI), Size.parse("1t"))
        assertEquals(Size(TIBI), Size.parse("1T"))
    }

    @Test
    fun `parses zero`() {
        assertEquals(Size(0), Size.parse("0"))
    }

    @Test
    fun `trims whitespace`() {
        assertEquals(Size(1), Size.parse("\t\r\n 1"))
        assertEquals(Size(1), Size.parse("1 \t\r\n"))
    }

    @Test
    fun `rejects invalid values`() {
        assertFailsWith<IllegalArgumentException> { Size.parse("") }
        assertFailsWith<IllegalArgumentException> { Size.parse("-1") }
        assertFailsWith<IllegalArgumentException> { Size.parse("1A") }
        assertFailsWith<IllegalArgumentException> { Size.parse("0x1") }
        assertFailsWith<IllegalArgumentException> { Size.parse("1.0") }
        assertFailsWith<IllegalArgumentException> { Size.parse("1 0") }
    }
}

