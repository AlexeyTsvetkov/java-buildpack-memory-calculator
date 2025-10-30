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

internal const val SIZE_PATTERN: String = "[\\d]+[bkmgtBKMGT]?"

const val KIBI: Long = 1024L
const val MIBI: Long = 1024L * KIBI
const val GIBI: Long = 1024L * MIBI
const val TIBI: Long = 1024L * GIBI

private val SIZE_REGEX = Regex("^([\\d]+)([bkmgtBKMGT]?)$")

@JvmInline
value class Size(val bytes: Long) : Comparable<Size> {

    init {
        require(bytes >= 0) { "memory size must not be negative: $bytes" }
    }

    override fun compareTo(other: Size): Int = bytes.compareTo(other.bytes)

    operator fun plus(other: Size): Size = Size(bytes + other.bytes)

    operator fun minus(other: Size): Size = Size(bytes - other.bytes)

    operator fun times(other: Long): Size = Size(bytes * other)

    fun multiply(other: Long): Size = this * other

    override fun toString(): String {
        val kibibytes = bytes / KIBI

        if (kibibytes == 0L) {
            return "0"
        }

        return when {
            kibibytes % GIBI == 0L -> "${kibibytes / GIBI}T"
            kibibytes % MIBI == 0L -> "${kibibytes / MIBI}G"
            kibibytes % KIBI == 0L -> "${kibibytes / KIBI}M"
            else -> "${kibibytes}K"
        }
    }

    companion object {

        val ZERO: Size = Size(0)

        fun parse(value: String): Size {
            val trimmed = value.trim()

            if (!SIZE_REGEX.matches(trimmed)) {
                throw IllegalArgumentException("memory size does not match pattern '${SIZE_REGEX.pattern}': $trimmed")
            }

            val match = SIZE_REGEX.find(trimmed) ?: throw IllegalStateException("unable to match size: $trimmed")
            val (quantityString, unit) = match.destructured

            val quantity = quantityString.toLongOrNull()
                ?: throw IllegalArgumentException("memory size is not an integer: $quantityString")

            val multiplier = when (unit.lowercase()) {
                "" -> 1L
                "b" -> 1L
                "k" -> KIBI
                "m" -> MIBI
                "g" -> GIBI
                "t" -> TIBI
                else -> throw IllegalArgumentException("memory size does not match pattern '${SIZE_REGEX.pattern}': $trimmed")
            }

            return Size(quantity * multiplier)
        }
    }
}

