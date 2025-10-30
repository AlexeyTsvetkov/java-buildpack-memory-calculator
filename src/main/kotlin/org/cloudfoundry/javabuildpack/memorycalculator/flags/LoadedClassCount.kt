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

const val DEFAULT_LOADED_CLASS_COUNT: Int = 0
const val FLAG_LOADED_CLASS_COUNT: String = "loaded-class-count"

data class LoadedClassCount(var value: Int = DEFAULT_LOADED_CLASS_COUNT) : Validatable {

    fun set(raw: String) {
        value = raw.toIntOrNull() ?: throw IllegalArgumentException("invalid integer: $raw")
    }

    override fun validate(): String? {
        return when {
            value == 0 -> "--$FLAG_LOADED_CLASS_COUNT must be specified"
            value < 0 -> "--$FLAG_LOADED_CLASS_COUNT must be positive: $value"
            else -> null
        }
    }

    override fun toString(): String = value.toString()
}

