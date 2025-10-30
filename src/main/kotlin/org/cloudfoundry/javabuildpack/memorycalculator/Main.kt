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

package org.cloudfoundry.javabuildpack.memorycalculator

import org.cloudfoundry.javabuildpack.memorycalculator.calculator.Calculator
import org.cloudfoundry.javabuildpack.memorycalculator.flags.FLAG_HEAD_ROOM
import org.cloudfoundry.javabuildpack.memorycalculator.flags.FLAG_JVM_OPTIONS
import org.cloudfoundry.javabuildpack.memorycalculator.flags.FLAG_LOADED_CLASS_COUNT
import org.cloudfoundry.javabuildpack.memorycalculator.flags.FLAG_THREAD_COUNT
import org.cloudfoundry.javabuildpack.memorycalculator.flags.FLAG_TOTAL_MEMORY
import org.cloudfoundry.javabuildpack.memorycalculator.flags.HeadRoom
import org.cloudfoundry.javabuildpack.memorycalculator.flags.JVMOptions
import org.cloudfoundry.javabuildpack.memorycalculator.flags.LoadedClassCount
import org.cloudfoundry.javabuildpack.memorycalculator.flags.ThreadCount
import org.cloudfoundry.javabuildpack.memorycalculator.flags.TotalMemory
import org.cloudfoundry.javabuildpack.memorycalculator.flags.Validatable
import org.cloudfoundry.javabuildpack.memorycalculator.flags.defaultJvmOptions
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val headRoom = HeadRoom()
    val jvmOptions: JVMOptions = defaultJvmOptions()
    val loadedClassCount = LoadedClassCount()
    val threadCount = ThreadCount()
    val totalMemory = TotalMemory()

    try {
        parseArguments(args.toList(), headRoom, jvmOptions, loadedClassCount, threadCount, totalMemory)
    } catch (ex: IllegalArgumentException) {
        System.err.println(ex.message)
        System.err.println()
        printUsage()
        exitProcess(1)
    }

    val errors = validate(headRoom, jvmOptions, loadedClassCount, threadCount, totalMemory)
    if (errors.isNotEmpty()) {
        errors.forEach { System.err.println(it) }
        System.err.println()
        printUsage()
        exitProcess(1)
    }

    val calculator = Calculator(headRoom, jvmOptions, loadedClassCount, threadCount, totalMemory)

    val options = try {
        calculator.calculate()
    } catch (ex: IllegalStateException) {
        System.err.println(ex.message)
        exitProcess(2)
    }

    println(options.joinToString(separator = " ") { it.toString() })
}

private fun parseArguments(
    args: List<String>,
    headRoom: HeadRoom,
    jvmOptions: JVMOptions,
    loadedClassCount: LoadedClassCount,
    threadCount: ThreadCount,
    totalMemory: TotalMemory
) {
    var index = 0

    while (index < args.size) {
        val raw = args[index]
        if (raw == "--help" || raw == "-h") {
            printUsage()
            exitProcess(0)
        }

        if (!raw.startsWith("--")) {
            throw IllegalArgumentException("unexpected argument: $raw")
        }

        val (flagName, value, consumed) = extractFlagValue(raw, args, index)
        index += consumed

        when (flagName) {
            FLAG_HEAD_ROOM -> headRoom.set(value)
            FLAG_JVM_OPTIONS -> jvmOptions.set(value)
            FLAG_LOADED_CLASS_COUNT -> loadedClassCount.set(value)
            FLAG_THREAD_COUNT -> threadCount.set(value)
            FLAG_TOTAL_MEMORY -> totalMemory.set(value)
            else -> throw IllegalArgumentException("unknown flag --$flagName")
        }
    }
}

private data class FlagValue(val name: String, val value: String, val consumed: Int)

private fun extractFlagValue(raw: String, args: List<String>, index: Int): FlagValue {
    val withoutPrefix = raw.removePrefix("--")
    val eqIndex = withoutPrefix.indexOf('=')

    return if (eqIndex >= 0) {
        val name = withoutPrefix.substring(0, eqIndex)
        val value = withoutPrefix.substring(eqIndex + 1)
        if (value.isEmpty()) {
            throw IllegalArgumentException("flag --$name requires a value")
        }
        FlagValue(name, value, 1)
    } else {
        val name = withoutPrefix
        val value = args.getOrNull(index + 1)
            ?: throw IllegalArgumentException("flag --$name requires a value")
        FlagValue(name, value, 2)
    }
}

private fun validate(vararg validatables: Validatable): List<String> = buildList {
    validatables.forEach { validatable ->
        validatable.validate()?.let { add(it) }
    }
}

private fun printUsage() {
    System.err.println(
        """Usage: java -jar java-buildpack-memory-calculator.jar [options]

Options:
  --$FLAG_HEAD_ROOM <int>           percentage of total memory available which will be left unallocated to cover JVM overhead
  --$FLAG_JVM_OPTIONS <string>      JVM options, typically JAVA_OPTS
  --$FLAG_LOADED_CLASS_COUNT <int>  the number of classes that will be loaded when the application is running
  --$FLAG_THREAD_COUNT <int>        the number of user threads
  --$FLAG_TOTAL_MEMORY <size>       total memory available to the application, typically expressed with size classification (B, K, M, G, T)
""".trimIndent()
    )
}

