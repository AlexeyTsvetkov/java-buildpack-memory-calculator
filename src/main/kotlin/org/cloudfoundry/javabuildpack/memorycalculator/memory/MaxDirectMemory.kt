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

private val MAX_DIRECT_MEMORY_REGEX = Regex("^-XX:MaxDirectMemorySize=($SIZE_PATTERN)$")

const val DEFAULT_MAX_DIRECT_MEMORY_BYTES: Long = 10L * MIBI

data class MaxDirectMemory(val size: Size) : JvmOption {
    override fun toString(): String = "-XX:MaxDirectMemorySize=${size}"
}

val DefaultMaxDirectMemory: MaxDirectMemory = MaxDirectMemory(Size(DEFAULT_MAX_DIRECT_MEMORY_BYTES))

fun isMaxDirectMemory(option: String): Boolean = MAX_DIRECT_MEMORY_REGEX.matches(option.trim())

fun parseMaxDirectMemory(option: String): MaxDirectMemory {
    val trimmed = option.trim()
    if (!MAX_DIRECT_MEMORY_REGEX.matches(trimmed)) {
        throw IllegalArgumentException("max direct memory does not match pattern '${MAX_DIRECT_MEMORY_REGEX.pattern}': $trimmed")
    }

    val match = MAX_DIRECT_MEMORY_REGEX.find(trimmed) ?: throw IllegalStateException("unable to parse max direct memory: $trimmed")
    val size = Size.parse(match.groupValues[1])
    return MaxDirectMemory(size)
}

