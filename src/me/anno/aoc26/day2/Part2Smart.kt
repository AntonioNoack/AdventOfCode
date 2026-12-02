package me.anno.aoc26.day2

import me.anno.utils.Utils.readLines
import kotlin.math.max

fun main() {
    val sequence = readLines(26, 2, "data.txt").first()
    val t0 = System.nanoTime()
    var max = 0
    for (i in path.indices) {
        val order = (path + path).substring(i, i + path.length)
        val path1 = sequence.toCharArray()
            .sortedByDescending { order.indexOf(it) }
            .toCharArray()

        max = max(max, seqLen(path1))
    }
    println(max)
    val t1 = System.nanoTime()
    println("Took ${(t1 - t0) / 1e6f} ms")
}