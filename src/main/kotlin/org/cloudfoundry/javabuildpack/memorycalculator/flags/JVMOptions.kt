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

import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxDirectMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxHeap
import org.cloudfoundry.javabuildpack.memorycalculator.memory.MaxMetaspace
import org.cloudfoundry.javabuildpack.memorycalculator.memory.ReservedCodeCache
import org.cloudfoundry.javabuildpack.memorycalculator.memory.Stack
import org.cloudfoundry.javabuildpack.memorycalculator.memory.isMaxDirectMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.isMaxHeap
import org.cloudfoundry.javabuildpack.memorycalculator.memory.isMaxMetaspace
import org.cloudfoundry.javabuildpack.memorycalculator.memory.isReservedCodeCache
import org.cloudfoundry.javabuildpack.memorycalculator.memory.isStack
import org.cloudfoundry.javabuildpack.memorycalculator.memory.parseMaxDirectMemory
import org.cloudfoundry.javabuildpack.memorycalculator.memory.parseMaxHeap
import org.cloudfoundry.javabuildpack.memorycalculator.memory.parseMaxMetaspace
import org.cloudfoundry.javabuildpack.memorycalculator.memory.parseReservedCodeCache
import org.cloudfoundry.javabuildpack.memorycalculator.memory.parseStack

const val FLAG_JVM_OPTIONS: String = "jvm-options"

class JVMOptions : Validatable {
    var maxDirectMemory: MaxDirectMemory? = null
    var maxHeap: MaxHeap? = null
    var maxMetaspace: MaxMetaspace? = null
    var reservedCodeCache: ReservedCodeCache? = null
    var stack: Stack? = null

    fun set(raw: String) {
        if (raw.isBlank()) {
            return
        }

        raw.split(" ").forEach { candidate ->
            val token = candidate.trim()
            if (token.isEmpty()) {
                return@forEach
            }

            when {
                isMaxDirectMemory(token) -> maxDirectMemory = parseMaxDirectMemory(token)
                isMaxHeap(token) -> maxHeap = parseMaxHeap(token)
                isMaxMetaspace(token) -> maxMetaspace = parseMaxMetaspace(token)
                isReservedCodeCache(token) -> reservedCodeCache = parseReservedCodeCache(token)
                isStack(token) -> stack = parseStack(token)
            }
        }
    }

    override fun hashCode(): Int = listOf(maxDirectMemory, maxHeap, maxMetaspace, reservedCodeCache, stack).hashCode()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is JVMOptions) return false

        return maxDirectMemory == other.maxDirectMemory &&
            maxHeap == other.maxHeap &&
            maxMetaspace == other.maxMetaspace &&
            reservedCodeCache == other.reservedCodeCache &&
            stack == other.stack
    }

    override fun toString(): String = listOfNotNull(
        maxDirectMemory,
        maxHeap,
        maxMetaspace,
        reservedCodeCache,
        stack
    ).joinToString(" ")

    override fun validate(): String? = null
}

fun defaultJvmOptions(): JVMOptions = JVMOptions()

