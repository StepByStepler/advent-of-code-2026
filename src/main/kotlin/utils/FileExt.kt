package me.stepbystep.utils

fun fileLines(day: Int): List<String> =
    OurClass::class.java.classLoader
        .getResourceAsStream("day${day.withLeadingZero()}.txt")!!
        .bufferedReader()
        .lineSequence()
        .toList()

fun fileText(day: Int): String =
    OurClass::class.java.classLoader
        .getResourceAsStream("day${day.withLeadingZero()}.txt")!!
        .bufferedReader()
        .readText()
        .trim()

private fun Int.withLeadingZero(): String =
    if (this < 10) "0$this" else this.toString()

private object OurClass
