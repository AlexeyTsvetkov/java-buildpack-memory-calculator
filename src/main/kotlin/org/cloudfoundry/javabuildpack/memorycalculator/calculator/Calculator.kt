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

import org.cloudfoundry.javabuildpack.memorycalculator.flags.HeadRoom
import org.cloudfoundry.javabuildpack.memorycalculator.flags.JVMOptions
import org.cloudfoundry.javabuildpack.memorycalculator.flags.LoadedClassCount
import org.cloudfoundry.javabuildpack.memorycalculator.flags.ThreadCount
import org.cloudfoundry.javabuildpack.memorycalculator.flags.TotalMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.DefaultMaxDirectMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.DefaultReservedCodeCache
import org.cloudfoundry.javabuildpack.memorycalculator.memory.DefaultStack
import org.cloudfoundry.javabuildpack.memorycalculator.memory.JvmOption
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxDirectMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxHeap
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxMetaspace
import org.cloudfoundry.javabuildpack.memorycalculator.memory.ReservedCodeCache
import org.cloudfoundry.javabuildpack.memorycalculator.memory.Size
import org.cloudfoundry.javabuildpack.memorycalculator.memory.Stack

class Calculator(
    val headRoom: HeadRoom,
    val jvmOptions: JVMOptions,
    val loadedClassCount: LoadedClassCount,
    val threadCount: ThreadCount,
    val totalMemory: TotalMemory
) {

    fun calculate(): List<JvmOption> {
        val options = mutableListOf<JvmOption>()

        val directMemory = jvmOptions.maxDirectMemory ?: DefaultMaxDirectMemory.also { options += it }
        val metaspace = jvmOptions.maxMetaspace ?: computedMetaspace().also { options += it }
        val reservedCodeCache = jvmOptions.reservedCodeCache ?: DefaultReservedCodeCache.also { options += it }
        val stack = jvmOptions.stack ?: DefaultStack.also { options += it }

        val overhead = overhead(headRoom(), directMemory, metaspace, reservedCodeCache, stack)
        val available = totalMemory.requireSize()

        if (overhead > available) {
            errorOverheadExceedsAvailable(overhead, available, directMemory, metaspace, reservedCodeCache, stack)
        }

        val heap = jvmOptions.maxHeap ?: heap(overhead).also { options += it }

        if (overhead + heap.size > available) {
            errorHeapExceedsAvailable(overhead, heap, available, directMemory, metaspace, reservedCodeCache, stack)
        }

        return options
    }

    private fun headRoom(): Size {
        val total = totalMemory.requireSize().bytes.toDouble()
        val percentage = headRoom.value.toDouble() / 100.0
        return Size((total * percentage).toLong())
    }

    private fun heap(overhead: Size): MaxHeap {
        val remaining = totalMemory.requireSize() - overhead
        return MaxHeap(remaining)
    }

    private fun computedMetaspace(): MaxMetaspace {
        val bytes = (loadedClassCount.value.toLong() * 5800L) + 14_000_000L
        return MaxMetaspace(Size(bytes))
    }

    private fun overhead(
        headRoom: Size,
        directMemory: MaxDirectMemory,
        metaspace: MaxMetaspace,
        reservedCodeCache: ReservedCodeCache,
        stack: Stack
    ): Size {
        val stackTotal = stack.size * threadCount.value.toLong()
        return headRoom + directMemory.size + metaspace.size + reservedCodeCache.size + stackTotal
    }

    private fun errorOverheadExceedsAvailable(
        overhead: Size,
        available: Size,
        directMemory: MaxDirectMemory,
        metaspace: MaxMetaspace,
        reservedCodeCache: ReservedCodeCache,
        stack: Stack
    ): Nothing {
        val message = "required memory $overhead is greater than $available available for allocation: $directMemory, $metaspace, $reservedCodeCache, $stack x ${threadCount.value} threads"
        throw IllegalStateException(message)
    }

    private fun errorHeapExceedsAvailable(
        overhead: Size,
        heap: MaxHeap,
        available: Size,
        directMemory: MaxDirectMemory,
        metaspace: MaxMetaspace,
        reservedCodeCache: ReservedCodeCache,
        stack: Stack
    ): Nothing {
        val required = overhead + heap.size
        val message = "required memory $required is greater than $available available for allocation: $directMemory, $heap, $metaspace, $reservedCodeCache, $stack x ${threadCount.value} threads"
        throw IllegalStateException(message)
    }
}

