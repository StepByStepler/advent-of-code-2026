package me.stepbystep.day06

import me.stepbystep.utils.fileLines
import kotlin.math.roundToInt

data class GridPos(val u: Int, val v: Int)
data class RealPos(val x: Double, val y: Double)

fun main() {
    val neighbours = hashMapOf<Int, MutableSet<Int>>()

    fileLines(day = 6).forEach { line ->
        val (start, end) = line.split('-')
        val startPoint = start.toInt()
        val endPoints = end.split(',').map { it.toInt() }
        neighbours.computeIfAbsent(startPoint, ::HashSet) += endPoints
        endPoints.forEach { point ->
            neighbours.computeIfAbsent(point, ::HashSet) += startPoint
        }
    }

    val idToGrid = buildGridCoordinates(neighbours)

    val p1Grid = idToGrid.getValue(1)
    val p2Grid = idToGrid.getValue(2)
    val p3Grid = idToGrid.getValue(3)

    val p1Real = RealPos(47.0, 30.0)
    val p2Real = RealPos(29.0, 59.0)
    val p3Real = RealPos(56.0, 35.0)

    val du2 = (p2Grid.u - p1Grid.u).toDouble()
    val dv2 = (p2Grid.v - p1Grid.v).toDouble()
    val du3 = (p3Grid.u - p1Grid.u).toDouble()
    val dv3 = (p3Grid.v - p1Grid.v).toDouble()

    val dx2 = p2Real.x - p1Real.x
    val dy2 = p2Real.y - p1Real.y
    val dx3 = p3Real.x - p1Real.x
    val dy3 = p3Real.y - p1Real.y

    val det = du2 * dv3 - du3 * dv2
    require(det != 0.0) { "Точки 1, 2 и 3 лежат на одной прямой" }

    val ux = (dx2 * dv3 - dx3 * dv2) / det
    val vx = (du2 * dx3 - du3 * dx2) / det

    val uy = (dy2 * dv3 - dy3 * dv2) / det
    val vy = (du2 * dy3 - du3 * dy2) / det

    val targetGrid = idToGrid.getValue(2026)
    val duTarget = targetGrid.u - p1Grid.u
    val dvTarget = targetGrid.v - p1Grid.v

    val targetX = (p1Real.x + duTarget * ux + dvTarget * vx).roundToInt()
    val targetY = (p1Real.y + duTarget * uy + dvTarget * vy).roundToInt()

    println("$targetX,$targetY")
}

private fun buildGridCoordinates(neighbours: Map<Int, Set<Int>>): Map<Int, GridPos> {
    val gridToId = hashMapOf<GridPos, Int>()
    val idToGrid = hashMapOf<Int, GridPos>()

    fun assign(u: Int, v: Int, id: Int) {
        val pos = GridPos(u, v)
        gridToId[pos] = id
        idToGrid[id] = pos
    }

    val topLeft = neighbours.entries.first { it.value.size == 2 }.key
    assign(0, 0, topLeft)

    val cornerNeighbors = neighbours.getValue(topLeft).toList()
    assign(1, 0, cornerNeighbors[0])
    assign(0, 1, cornerNeighbors[1])

    var u = 1
    while (true) {
        val curr = gridToId.getValue(GridPos(u, 0))
        if (neighbours.getValue(curr).size == 2) break
        val next = neighbours.getValue(curr).single { it !in idToGrid && neighbours.getValue(it).size <= 3 }
        assign(u + 1, 0, next)
        u++
    }
    val width = u + 1

    var v = 1
    while (true) {
        val curr = gridToId.getValue(GridPos(0, v))
        if (neighbours.getValue(curr).size == 2) break
        val next = neighbours.getValue(curr).single { it !in idToGrid && neighbours.getValue(it).size <= 3 }
        assign(0, v + 1, next)
        v++
    }
    val height = v + 1

    for (row in 1 until height) {
        for (col in 1 until width) {
            val leftNeighbor = gridToId.getValue(GridPos(col - 1, row))
            val topNeighbor = gridToId.getValue(GridPos(col, row - 1))

            val commonUnvisited = neighbours.getValue(leftNeighbor)
                .intersect(neighbours.getValue(topNeighbor))
                .single { it !in idToGrid }

            assign(col, row, commonUnvisited)
        }
    }

    return idToGrid
}
