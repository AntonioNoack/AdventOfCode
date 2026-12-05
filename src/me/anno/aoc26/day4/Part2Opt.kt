package me.anno.aoc26.day4

import me.anno.utils.Utils.readLines

fun main() {
    // slightly optimized, and measured for fun :)
    val codes = readLines(26, 4, "data.txt")
        .joinToString("")
    val t0 = System.nanoTime()
    val samples = 1000
    repeat(samples) {
        // ~1.1ms/run
        minBarcodeLengthV2(codes)
    }
    val t1 = System.nanoTime()
    println("Took ${(t1 - t0) / (1e6f * samples)} ms")
    println(minBarcodeLengthV2(codes))
}

fun minBarcodeLengthV2(code: String): Int {
    val solution = CharArray(code.length)
    for (i in 1 until code.length) {
        if (findBarcodeWithLengthV2(code, i, solution) != null) return i
    }
    return code.length
}

fun findBarcodeWithLengthV2(
    code: String, len: Int,
    solution: CharArray
): CharArray? {
    solution.fill('?', 0, len)
    var j = -1
    for (i in code.indices) {
        val ci = code[i]
        if (++j == len) j = 0
        if (ci == '?') continue
        val si = solution[j]
        if (si == ci) continue
        if (si == '?') {
            solution[j] = ci
        } else return null
    }
    return solution
}