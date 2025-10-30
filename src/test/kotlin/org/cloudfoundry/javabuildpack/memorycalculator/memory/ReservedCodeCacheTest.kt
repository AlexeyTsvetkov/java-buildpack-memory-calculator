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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReservedCodeCacheTest {

    @Test
    fun `formats`() {
        assertEquals("-XX:ReservedCodeCacheSize=1K", ReservedCodeCache(Size(KIBI)).toString())
    }

    @Test
    fun `matches`() {
        assertTrue(isReservedCodeCache("-XX:ReservedCodeCacheSize=1K"))
    }

    @Test
    fun `does not match other options`() {
        assertFalse(isReservedCodeCache("-Xmx1K"))
    }

    @Test
    fun `parses`() {
        assertEquals(ReservedCodeCache(Size(KIBI)), parseReservedCodeCache("-XX:ReservedCodeCacheSize=1K"))
    }
}

