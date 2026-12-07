package me.stepbystep.day06

import me.stepbystep.utils.fileLines
import kotlin.math.sqrt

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

    val cornerPoints = neighbours
        .filterValues { it.size == 2 }
        .keys
        // if we take 2 points, they might appear diagonally to each other -> wrong answer
        // 3 is always enough
        .take(3)

    val result = cornerPoints
        .map { findMiddlePoints(it, neighbours) }
        .reduce { acc, points -> acc.intersect(points) }
        .single()

    println(result)
}

private fun findMiddlePoints(startPoint: Int, neighbours: Map<Int, Set<Int>>): Set<Int> {
    val distances = hashMapOf<Int, Int>()
    val queue = ArrayDeque<Int>()
    val requiredDistance = sqrt(neighbours.size.toFloat()).toInt() - 1

    queue += startPoint
    distances[startPoint] = 0

    outer@ while (!queue.isEmpty()) {
        val point = queue.removeFirst()

        for (neighbour in neighbours.getValue(point)) {
            if (neighbour !in distances) {
                val newDistance = distances.getValue(point) + 1
                if (newDistance > requiredDistance) break@outer

                queue += neighbour
                distances[neighbour] = newDistance
            }
        }
    }

    return distances
        .filterValues { it == requiredDistance }
        .keys
}
