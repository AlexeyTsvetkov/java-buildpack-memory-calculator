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

private val MAX_METASPACE_REGEX = Regex("^-XX:MaxMetaspaceSize=($SIZE_PATTERN)$")

data class MaxMetaspace(val size: Size) : JvmOption {
    override fun toString(): String = "-XX:MaxMetaspaceSize=${size}"
}

fun isMaxMetaspace(option: String): Boolean = MAX_METASPACE_REGEX.matches(option.trim())

fun parseMaxMetaspace(option: String): MaxMetaspace {
    val trimmed = option.trim()
    if (!MAX_METASPACE_REGEX.matches(trimmed)) {
        throw IllegalArgumentException("max metaspace does not match pattern '${MAX_METASPACE_REGEX.pattern}': $trimmed")
    }

    val match = MAX_METASPACE_REGEX.find(trimmed) ?: throw IllegalStateException("unable to parse max metaspace: $trimmed")
    val size = Size.parse(match.groupValues[1])
    return MaxMetaspace(size)
}

