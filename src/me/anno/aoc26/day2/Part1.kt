package me.anno.aoc26.day2

import me.anno.utils.Utils.readLines

val path = "roygbv"

fun main() {
    val sequence = readLines(26, 2, "data.txt").first()
    println(seqLen(sequence.toCharArray()))
}

fun seqLen(sequence: CharArray): Int {
    return seqLen(sequence, 0, sequence.size)
}

fun seqLen(sequence: CharArray, s0: Int, s1: Int): Int {
    var pos = 0
    for (s in s0 until s1) {
        val i0 = pos % path.length
        var i1 = path.indexOf(sequence[s])
        check(i1 >= 0)
        while (i1 <= i0) i1 += path.length
        pos += (i1 - i0)
    }
    return pos
}
