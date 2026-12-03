package me.stepbystep.day03

import me.stepbystep.utils.fileLines

fun main() {
    val map = fileLines(day = 3).map { it.toCharArray() }
    var count = 0

    for (y in map.indices) {
        val row = map[y]

        for (x in row.indices) {
            val cell = row[x]
            if (cell != '#') continue

            count += countSquares(map, x, y)
        }
    }

    println(count)
}

private fun countSquares(map: List<CharArray>, startX: Int, startY: Int): Int {
    val startRow = map[startY]
    var count = 0

    for (endX in (startX + 1)..startRow.lastIndex) {
        if (startRow[endX] != '#') continue

        val size = endX - startX
        val endY = startY + size
        if (endY > map.lastIndex) break

        if (map[endY][startX] == '#' && map[endY][endX] == '#') {
            count++
        }
    }

    return count
}
