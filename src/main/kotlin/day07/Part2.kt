package me.stepbystep.day07

import me.stepbystep.utils.fileLines
import kotlin.math.abs
import kotlin.math.roundToInt

fun main() {
    val x = solve(coordinateIndex = 0)
    val y = solve(coordinateIndex = 1)

    println("$x,$y")
}

private fun solve(coordinateIndex: Int): Int {
    val lines = fileLines(day = 7)
    val equations = mutableListOf<DoubleArray>()

    val rules = lines.map { line ->
        val (letter, value) = line.split(" is ")
        when {
            value.startsWith("at") -> {
                val coords = value
                    .removePrefix("at ")
                    .split(',')
                    .map { it.toInt() }

                PositionRule.Exactly(
                    baseLetter = letter,
                    position = coords[coordinateIndex],
                )
            }

            value.startsWith("between") -> {
                val (a, b) = value
                    .removePrefix("between ")
                    .split(" and ")

                PositionRule.Between(
                    baseLetter = letter,
                    a = a,
                    b = b,
                )
            }

            else -> {
                val (offset, otherLetter) = value.split(" from ")
                val offsets = offset
                    .split(',')
                    .map { it.toInt() }

                PositionRule.Offset(
                    baseLetter = letter,
                    a = otherLetter,
                    diff = offsets[coordinateIndex],
                )
            }
        }
    }

    val letters = collectDependentLetters(rules)
        .sorted()
        .withIndex()
        .associate { it.value to it.index }

    rules.forEach { rule ->
        val letter = rule.baseLetter
        val letterIndex = letters[letter] ?: return@forEach

        when (rule) {
            is PositionRule.Exactly -> {
                equations += DoubleArray(letters.size + 1) { index ->
                    when (index) {
                        letterIndex -> 1.0
                        letters.size -> rule.position.toDouble()
                        else -> 0.0
                    }
                }
            }

            is PositionRule.Between -> {
                val aIndex = letters[rule.a] ?: return@forEach
                val bIndex = letters[rule.b] ?: return@forEach

                equations += DoubleArray(letters.size + 1) { index ->
                    when (index) {
                        letterIndex -> 1.0
                        aIndex -> -0.5
                        bIndex -> -0.5
                        else -> 0.0
                    }
                }
            }

            is PositionRule.Offset -> {
                val otherLetterIndex = letters[rule.a] ?: return@forEach

                equations += DoubleArray(letters.size + 1) { index ->
                    when (index) {
                        letterIndex -> 1.0
                        otherLetterIndex -> -1.0
                        letters.size -> rule.diff.toDouble()
                        else -> 0.0
                    }
                }
            }
        }
    }

    val n = letters.size
    var row = 0
    val colToRow = mutableMapOf<Int, Int>()

    for (col in 0 until n) {
        if (row >= equations.size) break

        var maxRow = row
        for (k in row + 1 until equations.size) {
            if (abs(equations[k][col]) > abs(equations[maxRow][col])) {
                maxRow = k
            }
        }

        if (abs(equations[maxRow][col]) < 1e-9) continue

        val temp = equations[row]
        equations[row] = equations[maxRow]
        equations[maxRow] = temp

        val pivot = equations[row][col]
        for (j in col..n) {
            equations[row][j] /= pivot
        }

        for ((k, element) in equations.withIndex()) {
            if (k != row) {
                val factor = element[col]
                if (abs(factor) > 1e-9) {
                    for (j in col..n) {
                        element[j] -= factor * equations[row][j]
                    }
                }
            }
        }

        colToRow[col] = row
        row++
    }

    val targetIndex = letters.getValue("X")
    val targetRow = colToRow.getValue(targetIndex)
    return equations[targetRow][n].roundToInt()
}

private fun collectDependentLetters(rules: List<PositionRule>): Set<String> {
    val result = hashSetOf<String>()

    collectDependentLettersImpl(result, rules, "X")

    return result
}

private fun collectDependentLettersImpl(
    letters: MutableSet<String>,
    rules: List<PositionRule>,
    letter: String,
) {
    if (!letters.add(letter)) return

    for (rule in rules) {
        val ruleLetters = buildSet {
            add(rule.baseLetter)

            when (rule) {
                is PositionRule.Between -> {
                    add(rule.a)
                    add(rule.b)
                }

                is PositionRule.Exactly -> {
                    // nothing
                }

                is PositionRule.Offset -> {
                    add(rule.a)
                }
            }
        }

        if (letter in ruleLetters) {
            for (otherLetter in ruleLetters) {
                collectDependentLettersImpl(letters, rules, otherLetter)
            }
        }
    }
}

private sealed class PositionRule {

    abstract val baseLetter: String

    data class Exactly(
        override val baseLetter: String,
        val position: Int,
    ) : PositionRule()

    data class Between(
        override val baseLetter: String,
        val a: String,
        val b: String,
    ) : PositionRule()

    data class Offset(
        override val baseLetter: String,
        val a: String,
        val diff: Int,
    ) : PositionRule()
}
