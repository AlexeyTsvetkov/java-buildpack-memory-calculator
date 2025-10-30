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

const val DEFAULT_HEAD_ROOM: Int = 0
const val FLAG_HEAD_ROOM: String = "head-room"

data class HeadRoom(var value: Int = DEFAULT_HEAD_ROOM) : Validatable {

    fun set(raw: String) {
        val parsed = raw.toIntOrNull() ?: throw IllegalArgumentException("invalid integer: $raw")
        value = parsed
    }

    override fun validate(): String? {
        return when {
            value < 0 || value > 100 -> "--$FLAG_HEAD_ROOM must be a valid percentage: $value"
            else -> null
        }
    }

    override fun toString(): String = value.toString()
}

