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

package org.cloudfoundry.javabuildpack.memorycalculator.calculator

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.cloudfoundry.javabuildpack.memorycalculator.flags.HeadRoom
import org.cloudfoundry.javabuildpack.memorycalculator.flags.JVMOptions
import org.cloudfoundry.javabuildpack.memorycalculator.flags.LoadedClassCount
import org.cloudfoundry.javabuildpack.memorycalculator.flags.ThreadCount
import org.cloudfoundry.javabuildpack.memorycalculator.flags.TotalMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.DefaultMaxDirectMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.DefaultReservedCodeCache
import org.cloudfoundry.javabuildpack.memorycalculator.memory.DefaultStack
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxDirectMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxHeap
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxMetaspace
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MIBI
import org.cloudfoundry.javabuildpack.memorycalculator.memory.ReservedCodeCache
import org.cloudfoundry.javabuildpack.memorycalculator.memory.Size
import org.cloudfoundry.javabuildpack.memorycalculator.memory.Stack

class CalculatorTest {

    private lateinit var headRoom: HeadRoom
    private lateinit var jvmOptions: JVMOptions
    private lateinit var loadedClassCount: LoadedClassCount
    private lateinit var threadCount: ThreadCount
    private lateinit var totalMemory: TotalMemory
    private lateinit var calculator: Calculator

    @BeforeTest
    fun setUp() {
        headRoom = HeadRoom(0)
        jvmOptions = JVMOptions()
        loadedClassCount = LoadedClassCount(1_000)
        threadCount = ThreadCount(10)
        totalMemory = TotalMemory(500 * MIBI)
        calculator = Calculator(headRoom, jvmOptions, loadedClassCount, threadCount, totalMemory)
    }

    @Test
    fun `uses default and calculated values`() {
        val options = calculator.calculate()

        assertEquals(
            listOf(
                DefaultMaxDirectMemory,
                MaxMetaspace(Size(19_800_000)),
                DefaultReservedCodeCache,
                DefaultStack,
                MaxHeap(Size(231_858_240))
            ),
            options
        )
    }

    @Test
    fun `uses configured direct memory`() {
        jvmOptions.maxDirectMemory = MaxDirectMemory(Size(MIBI))

        val options = calculator.calculate()

        assertEquals(
            listOf(
                MaxMetaspace(Size(19_800_000)),
                DefaultReservedCodeCache,
                DefaultStack,
                MaxHeap(Size(241_295_424))
            ),
            options
        )
    }

    @Test
    fun `uses configured metaspace`() {
        jvmOptions.maxMetaspace = MaxMetaspace(Size(MIBI))

        val options = calculator.calculate()

        assertEquals(
            listOf(
                DefaultMaxDirectMemory,
                DefaultReservedCodeCache,
                DefaultStack,
                MaxHeap(Size(250_609_664))
            ),
            options
        )
    }

    @Test
    fun `uses configured reserved code cache`() {
        jvmOptions.reservedCodeCache = ReservedCodeCache(Size(MIBI))

        val options = calculator.calculate()

        assertEquals(
            listOf(
                DefaultMaxDirectMemory,
                MaxMetaspace(Size(19_800_000)),
                DefaultStack,
                MaxHeap(Size(482_467_904))
            ),
            options
        )
    }

    @Test
    fun `uses configured stack`() {
        jvmOptions.stack = Stack(Size(MIBI))

        val options = calculator.calculate()

        assertEquals(
            listOf(
                DefaultMaxDirectMemory,
                MaxMetaspace(Size(19_800_000)),
                DefaultReservedCodeCache,
                MaxHeap(Size(231_858_240))
            ),
            options
        )
    }

    @Test
    fun `uses configured heap`() {
        jvmOptions.maxHeap = MaxHeap(Size(MIBI))

        val options = calculator.calculate()

        assertEquals(
            listOf(
                DefaultMaxDirectMemory,
                MaxMetaspace(Size(19_800_000)),
                DefaultReservedCodeCache,
                DefaultStack
            ),
            options
        )
    }

    @Test
    fun `fails when overhead is too large`() {
        jvmOptions.maxMetaspace = MaxMetaspace(Size(500 * MIBI))

        assertFailsWith<IllegalStateException> {
            calculator.calculate()
        }
    }

    @Test
    fun `fails when configured heap is too large`() {
        jvmOptions.maxHeap = MaxHeap(Size(500 * MIBI))

        assertFailsWith<IllegalStateException> {
            calculator.calculate()
        }
    }
}

