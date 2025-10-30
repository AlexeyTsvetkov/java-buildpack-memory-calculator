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

private val RESERVED_CODE_CACHE_REGEX = Regex("^-XX:ReservedCodeCacheSize=($SIZE_PATTERN)$")

const val DEFAULT_RESERVED_CODE_CACHE_BYTES: Long = 240L * MIBI

data class ReservedCodeCache(val size: Size) : JvmOption {
    override fun toString(): String = "-XX:ReservedCodeCacheSize=${size}"
}

val DefaultReservedCodeCache: ReservedCodeCache = ReservedCodeCache(Size(DEFAULT_RESERVED_CODE_CACHE_BYTES))

fun isReservedCodeCache(option: String): Boolean = RESERVED_CODE_CACHE_REGEX.matches(option.trim())

fun parseReservedCodeCache(option: String): ReservedCodeCache {
    val trimmed = option.trim()
    if (!RESERVED_CODE_CACHE_REGEX.matches(trimmed)) {
        throw IllegalArgumentException("reserved code cache does not match pattern '${RESERVED_CODE_CACHE_REGEX.pattern}': $trimmed")
    }

    val match = RESERVED_CODE_CACHE_REGEX.find(trimmed) ?: throw IllegalStateException("unable to parse reserved code cache: $trimmed")
    val size = Size.parse(match.groupValues[1])
    return ReservedCodeCache(size)
}

