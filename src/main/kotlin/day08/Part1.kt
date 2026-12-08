package me.stepbystep.day08

import me.stepbystep.utils.fileLines

fun main() {
    val lines = fileLines(day = 8)
    val seed = lines[0].substringAfterLast(' ')
    val start = lines[1].substringAfterLast(' ').toInt() - 1
    val size = lines[2].substringAfterLast(' ').toInt()
    val requiredSize = start + size + 1

    val result = seed.toMutableList()
    var step = 0
    while (result.size < requiredSize) {
        result += result.subList(step, step + step + 1).asReversed()
        step++
    }

    println(result.subList(start, start + size).joinToString(separator = ""))
}
