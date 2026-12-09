package me.stepbystep.day09

import me.stepbystep.utils.fileLines

fun main() {
    val grid = fileLines(day = 9)
        .map { line ->
            line
                .toCharArray()
                .map { char -> AllPoints.first { it.char == char } }
                .toMutableList()
        }

    var hasChanged: Boolean
    do {
        hasChanged = false

        for (y in grid.indices) {
            for (x in grid[y].indices) {
                val current = grid[y][x]
                if (current != Unknown) continue

                val left = isConnectable(grid, x, y, -1, 0)
                val right = isConnectable(grid, x, y, 1, 0)
                val top = isConnectable(grid, x, y, 0, -1)
                val bottom = isConnectable(grid, x, y, 0, 1)

                val allSides = listOf(left, right, top, bottom)
                val connectedCount = allSides.count { it == true }

                val newConnector = when (connectedCount) {
                    2 -> {
                        chooseConnector(
                            toLeft = left == true,
                            toRight = right == true,
                            toTop = top == true,
                            toBottom = bottom == true,
                        )
                    }

                    0, 1 -> {
                        val unknownCount = allSides.count { it == null }
                        if (unknownCount != 2 - connectedCount) continue

                        chooseConnector(
                            toLeft = left ?: true,
                            toRight = right ?: true,
                            toTop = top ?: true,
                            toBottom = bottom ?: true,
                        )
                    }

                    else -> error("connectedCount cannot be more than 2")
                }

                grid[y][x] = newConnector
                hasChanged = true
            }
        }
    } while (hasChanged)

    println(grid.joinToString(separator = "\n") { row -> row.joinToString(separator = "") { it.char.toString() } })

    val sum = grid
        .withIndex()
        .sumOf { (y, row) ->
            row
                .withIndex()
                .sumOf { (x, point) ->
                    if (point !is Connector) return@sumOf 0

                    point.baseCost * (1 + y + x * 1000L)
                }
        }

    println(sum)
}

private fun chooseConnector(toLeft: Boolean, toRight: Boolean, toTop: Boolean, toBottom: Boolean): Connector {
    return when {
        toLeft && toRight -> Connector.Horizontal
        toLeft && toTop -> Connector.LeftTop
        toLeft && toBottom -> Connector.LeftBottom
        toRight && toTop -> Connector.RightTop
        toRight && toBottom -> Connector.RightBottom
        toTop && toBottom -> Connector.Vertical
        else -> error("Unreachable condition")
    }
}

private fun isConnectable(grid: List<List<Point>>, x: Int, y: Int, dx: Int, dy: Int): Boolean? {
    val cell = grid.getOrNull(y + dy)?.getOrNull(x + dx) ?: Obstruction
    val invCoords = (-dx) to (-dy)

    return when (cell) {
        Unknown -> null
        Obstruction -> false
        is Connector -> invCoords in cell.directions
    }
}

private sealed interface Point {
    val char: Char
}

private data object Obstruction : Point {
    override val char get() = '#'
}

private data object Unknown : Point {
    override val char get() = '.'
}

private enum class Connector(
    override val char: Char,
    val baseCost: Int,
    val directions: List<Pair<Int, Int>>,
) : Point {
    LeftTop(char = 'J', baseCost = 13, directions = listOf(-1 to 0, 0 to -1)),
    RightTop(char = 'L', baseCost = 11, directions = listOf(1 to 0, 0 to -1)),
    LeftBottom(char = '7', baseCost = 7, directions = listOf(-1 to 0, 0 to 1)),
    RightBottom(char = 'F', baseCost = 5, directions = listOf(1 to 0, 0 to 1)),
    Horizontal(char = '-', baseCost = 3, directions = listOf(1 to 0, -1 to 0)),
    Vertical(char = '|', baseCost = 2, directions = listOf(0 to -1, 0 to 1)),
}

private val AllPoints = buildList {
    add(Obstruction)
    add(Unknown)
    addAll(Connector.entries)
}
