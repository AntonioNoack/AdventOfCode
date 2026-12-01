package me.anno.aoc26.day1

import me.anno.utils.Utils.readLines

fun main() {
    val sequence = readLines(26, 1, "data.txt")
    val best3 = sequence.groupBy { it }
        .mapValues { it.value.size }
        .entries
        .sortedByDescending { it.value }
        .subList(0, 3)

    println(best3)
    val (a, b, c) = best3.map { it.key.toInt() }
    println("$a * $b * $c = ${a * b * c}")
}