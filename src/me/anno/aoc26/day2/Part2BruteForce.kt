package me.anno.aoc26.day2

import me.anno.aoc26.day2.Permutations.generatePermutations
import me.anno.utils.Utils.readLines
import kotlin.math.max

fun main() {

    val sequence = readLines(26, 2, "data.txt").first()

    // the order only depends on the unique chars
    val unique = sequence.toCharArray()
        .distinct()

    var max = 0
    val t0 = System.nanoTime()
    generatePermutations(unique) { order ->
        val path1 = sequence.toCharArray()
            .sortedByDescending { order.indexOf(it) }
            .toCharArray()

        max = max(max, seqLen(path1))
    }
    val t1 = System.nanoTime()
    println("Took ${(t1 - t0) / 1e6f} ms")
    println(max)

}