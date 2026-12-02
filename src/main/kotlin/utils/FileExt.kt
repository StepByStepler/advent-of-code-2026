package me.stepbystep.utils

fun fileLines(day: Int, part: Int): List<String> =
    OurClass::class.java.classLoader
        .getResourceAsStream("day${day.withLeadingZero()}p$part.txt")!!
        .bufferedReader()
        .lineSequence()
        .toList()

private fun Int.withLeadingZero(): String =
    if (this < 10) "0$this" else this.toString()

private object OurClass
