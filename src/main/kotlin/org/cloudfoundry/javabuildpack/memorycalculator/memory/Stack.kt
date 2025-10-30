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

private val STACK_REGEX = Regex("^-Xss($SIZE_PATTERN)$")

const val DEFAULT_STACK_BYTES: Long = MIBI

data class Stack(val size: Size) : JvmOption {
    override fun toString(): String = "-Xss${size}"
}

val DefaultStack: Stack = Stack(Size(DEFAULT_STACK_BYTES))

fun isStack(option: String): Boolean = STACK_REGEX.matches(option.trim())

fun parseStack(option: String): Stack {
    val trimmed = option.trim()
    if (!STACK_REGEX.matches(trimmed)) {
        throw IllegalArgumentException("stack size does not match pattern '${STACK_REGEX.pattern}': $trimmed")
    }

    val match = STACK_REGEX.find(trimmed) ?: throw IllegalStateException("unable to parse stack size: $trimmed")
    val size = Size.parse(match.groupValues[1])
    return Stack(size)
}

