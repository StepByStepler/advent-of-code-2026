package me.stepbystep.day08

import me.stepbystep.utils.fileLines
import kotlin.math.ceil
import kotlin.math.sqrt

fun main() {
    val lines = fileLines(day = 8)
    val seed = lines[0].substringAfterLast(' ')
    val start = lines[1].substringAfterLast(' ').toInt() - 1 + 100000000000000L
    val size = lines[2].substringAfterLast(' ').toInt()
    val requiredSize = start + size + 1
    // seed + (1 + 2 + 3 + 4 + ... + n) = seed + (n + 1) * n / 2 = n^2 / 2 + n / 2 + seed >= requiredSize
    // n^2 + n + 2 * (seed - requiredSize) >= 0
    val n1 = (-1 + sqrt(1 + 8.0 * (requiredSize - seed.length))) / 2
    val n2 = (-1 - sqrt(1 + 8.0 * (requiredSize - seed.length))) / 2
    val iterations = ceil(maxOf(n1, n2)).toLong()

    val password = (0..<size).map { passChar ->
        var inStringChar = start + passChar
        for (iter in iterations downTo 0) {
            val prevIter = iter - 1
            val previousLength = seed.length + (prevIter + 1) * prevIter / 2
            if (inStringChar >= previousLength) {
                // на этой итерации мы уже добавили к строке x = (inStringChar - previousLength)
                // и значит, добавим на интересующую позицию символ под индексом:
                val alreadyAdded = inStringChar - previousLength
                inStringChar = (iter - 1) + (iter - 1 - alreadyAdded)
            }
        }

        seed[inStringChar.toInt()]
    }.joinToString(separator = "")

    println(password)
}
