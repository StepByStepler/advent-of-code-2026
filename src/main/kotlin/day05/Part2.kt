@file:Suppress("PackageDirectoryMismatch")

package me.stepbystep.day05.part2

import me.stepbystep.utils.fileLines

fun main() {
    val instructions = fileLines(day = 5)
        .first()
        .split(' ')
        .map { Instruction.parse(it) }

    val allNumbers = hashSetOf<Int>()

    collectNumbers(allNumbers, instructions, 0, 0)

    println(allNumbers.sum())
}

private fun collectNumbers(
    numbers: MutableSet<Int>,
    instructions: List<Instruction>,
    depth: Int,
    currentNumber: Int,
) {
    for (instruction in instructions) {
        val newNumber = instruction.invoke(currentNumber)
        if (newNumber !in numbers && newNumber < 10000) {
            numbers += newNumber
            collectNumbers(numbers, instructions, depth + 1, newNumber)
        }
    }
}

private sealed class Instruction {
    abstract fun invoke(value: Int): Int

    data class Append(private val digit: Int) : Instruction() {
        override fun invoke(value: Int): Int {
            return value * 10 + digit
        }
    }

    data class Multiply(private val digit: Int) : Instruction() {
        override fun invoke(value: Int): Int {
            return value * digit
        }
    }

    data class Divide(private val digit: Int) : Instruction() {
        override fun invoke(value: Int): Int {
            return value / digit
        }
    }

    data class Replace(
        private val from: Char,
        private val to: Char,
    ) : Instruction() {
        override fun invoke(value: Int): Int {
            return value.toString().replace(from, to).toInt()
        }
    }

    data object Oct : Instruction() {
        override fun invoke(value: Int): Int {
            return value.toString(radix = 8).toInt()
        }
    }

    companion object {
        fun parse(code: String): Instruction {
            val content = code.drop(1).dropLast(1)

            return when {
                content == "oct" -> Oct
                content == "bksp" -> Divide(10)
                content[0] == '/' -> Divide(content[1].digitToInt())
                content[0] == '*' -> Multiply(content[1].digitToInt())
                content.length == 1 -> Append(content[0].digitToInt())
                else -> Replace(content.first(), content.last())
            }
        }
    }
}
