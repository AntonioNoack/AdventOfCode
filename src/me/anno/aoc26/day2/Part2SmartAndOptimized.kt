package me.anno.aoc26.day2

import me.anno.utils.Utils.readLines
import kotlin.math.max

fun main() {
    val sequence = readLines(26, 2, "data.txt").first()
        .toCharArray()
    // this is by far the slowest part:
    val path2Rev = (path + path)
        .filter { it in sequence }
        .reversed()
        .toCharArray()
    val numVars = path2Rev.size.shr(1)
    val t0 = System.nanoTime() // only 26µs left :)
    var max = 0
    for (i in 0 until numVars) {
        max = max(max, seqLen(path2Rev, i, i + numVars))
    }
    max += path.length * (sequence.size - numVars)
    val t1 = System.nanoTime()
    println(max)
    println("Took ${(t1 - t0) / 1e6f} ms")
}
