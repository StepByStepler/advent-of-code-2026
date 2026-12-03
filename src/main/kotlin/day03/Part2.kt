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
        for (endY in startY..map.lastIndex) {
            if (map[endY][endX] != '#') continue

            val dx = endX - startX
            val dy = endY - startY

            val leftBottomX = startX - dy
            val leftBottomY = startY + dx
            val rightBottomX = leftBottomX + dx
            val rightBottomY = leftBottomY + dy

            if (leftBottomX < 0) break
            if (rightBottomY > map.lastIndex) break
            if (map[leftBottomY][leftBottomX] == '#' && map[rightBottomY][rightBottomX] == '#') {
                count++
            }
        }
    }

    return count
}
