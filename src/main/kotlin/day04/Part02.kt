package me.stepbystep.day04

import me.stepbystep.utils.fileLines
import kotlin.math.ceil

fun main() {
    fileLines(day = 4)
        .joinToString(separator = "")
        .let { barCode ->
            countInstructions(barCode)
        }
        .let { println(it) }
}

private fun countInstructions(barCode: String): Int {
    outer@ for (insnSize in 1..barCode.length) {
        val chunks = ceil(barCode.length.toDouble() / insnSize).toInt()
        val instruction = CharArray(insnSize) { '?' }

        for (chunk in 0..<chunks) {
            for (x in 0..<insnSize) {
                val index = chunk * insnSize + x
                if (index > barCode.lastIndex) break

                val char = barCode[index]
                if (char != '?' && instruction[x] == '?') {
                    instruction[x] = char
                }

                val matches = when {
                    char == '?' || char == instruction[x] -> true
                    else -> false
                }

                if (!matches) {
                    continue@outer
                }
            }
        }

        return insnSize
    }

    return barCode.length
}
