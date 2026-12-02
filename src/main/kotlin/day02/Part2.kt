package me.stepbystep.day02

import me.stepbystep.utils.fileText

fun main() {
    val indices = listOf('r', 'o', 'y', 'g', 'b', 'v')
        .withIndex()
        .associate { it.value to it.index }

    fileText(day = 2)
        .map { indices.getValue(it) }
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedByDescending { if (it.first == 0) indices.size else it.first }
        .fold(0 to 0) { (currentIndex, sum), (targetIndex, count) ->
            val rawDiff = targetIndex - currentIndex
            val diff = if (rawDiff <= 0) {
                rawDiff + indices.size
            } else {
                rawDiff
            }
            val insideGroupSum = (count - 1) * indices.size

            targetIndex to (sum + diff + insideGroupSum)
        }
        .let { println(it) }
}
