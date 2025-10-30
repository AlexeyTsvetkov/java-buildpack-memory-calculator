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

private val MAX_HEAP_REGEX = Regex("^-Xmx($SIZE_PATTERN)$")

data class MaxHeap(val size: Size) : JvmOption {
    override fun toString(): String = "-Xmx${size}"
}

fun isMaxHeap(option: String): Boolean = MAX_HEAP_REGEX.matches(option.trim())

fun parseMaxHeap(option: String): MaxHeap {
    val trimmed = option.trim()
    if (!MAX_HEAP_REGEX.matches(trimmed)) {
        throw IllegalArgumentException("max heap does not match pattern '${MAX_HEAP_REGEX.pattern}': $trimmed")
    }

    val match = MAX_HEAP_REGEX.find(trimmed) ?: throw IllegalStateException("unable to parse max heap: $trimmed")
    val size = Size.parse(match.groupValues[1])
    return MaxHeap(size)
}

