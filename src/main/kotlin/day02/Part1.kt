package me.stepbystep.day02

import me.stepbystep.utils.fileText

fun main() {
    val indices = listOf('r', 'o', 'y', 'g', 'b', 'v')
        .withIndex()
        .associate { it.value to it.index }

    fileText(day = 2)
        .fold(0 to 0) { (currentIndex, sum), targetPos ->
            val targetIndex = indices.getValue(targetPos)
            val rawDiff = targetIndex - currentIndex
            val diff = if (rawDiff <= 0) {
                rawDiff + indices.size
            } else {
                rawDiff
            }

            targetIndex to (sum + diff)
        }
        .second
        .let { println(it) }
}
