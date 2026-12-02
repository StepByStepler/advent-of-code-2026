package me.stepbystep.day01

import me.stepbystep.utils.fileLines

fun main() {
    fileLines(day = 1, part = 1)
        .map { it.toInt() }
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }
        .take(3)
        .map { it.first }
        .fold(1) { acc, value -> acc * value }
        .let { println(it) }
}
