package me.stepbystep.day07

import me.stepbystep.utils.fileLines

fun main() {
    val positions = fileLines(day = 7)
        .associate { line ->
            val (letter, value) = line.split(" is ")
            val posProvider = when {
                value.startsWith("at") -> {
                    val (x, y) = value
                        .removePrefix("at ")
                        .split(',')
                        .map { it.toInt() }

                    PositionProvider { x to y }
                }

                value.startsWith("between") -> {
                    val (a, b) = value
                        .removePrefix("between ")
                        .split(" and ")

                    PositionProvider { positions ->
                        val (x1, y1) = positions.getValue(a).provide(positions)
                        val (x2, y2) = positions.getValue(b).provide(positions)

                        (x1 + x2) / 2 to (y1 + y2) / 2
                    }
                }

                else -> {
                    val (offset, letter) = value.split(" from ")
                    val (dx, dy) = offset
                        .split(',')
                        .map { it.toInt() }

                    PositionProvider { positions ->
                        val (baseX, baseY) = positions.getValue(letter).provide(positions)
                        (baseX + dx) to (baseY + dy)
                    }
                }
            }

            letter to posProvider
        }

    val (x, y) = positions.getValue("SHOVEL").provide(positions)
    println("$x,$y")
}

private fun interface PositionProvider {

    fun provide(positions: Map<String, PositionProvider>): Pair<Int, Int>
}
