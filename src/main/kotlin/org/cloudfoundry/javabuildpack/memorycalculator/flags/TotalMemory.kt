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

import org.cloudfoundry.javabuildpack.memorycalculator.memory.Size

const val FLAG_TOTAL_MEMORY: String = "total-memory"

private val MIN_TOTAL_MEMORY = Size(1024)

class TotalMemory(private var bytes: Long? = null) : Validatable {

    fun set(raw: String) {
        val parsed = Size.parse(raw)
        bytes = parsed.bytes
    }

    fun requireSize(): Size = bytes?.let { Size(it) } ?: throw IllegalStateException("total memory must be specified")

    override fun validate(): String? {
        val current = bytes
        return when {
            current == null || current == 0L -> "--$FLAG_TOTAL_MEMORY must be specified"
            current < 0L -> "--$FLAG_TOTAL_MEMORY must be positive: $current"
            current < MIN_TOTAL_MEMORY.bytes -> "--$FLAG_TOTAL_MEMORY must be greater than ${MIN_TOTAL_MEMORY.bytes}: $current"
            else -> null
        }
    }

    override fun toString(): String {
        val current = bytes ?: return Size.ZERO.toString()
        return if (current >= 0) Size(current).toString() else current.toString()
    }

    fun rawBytes(): Long? = bytes
}

