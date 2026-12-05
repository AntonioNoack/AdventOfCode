package me.anno.aoc26.day4

import me.anno.utils.Utils.readLines

fun main() {
    // find the shortest length of instructions,
    // which fulfills the request
    val codes = readLines(26, 4, "data.txt")
        .sumOf { minBarcodeLength(it) }
    println(codes)
}

fun minBarcodeLength(code: String): Int {
    for (i in 1 until code.length) {
        if (findBarcodeWithLength(code, i) != null) return i
    }
    return code.length
}

fun findBarcodeWithLength(code: String, len: Int): CharArray? {
    val solution = CharArray(len) { '?' }
    for (i in code.indices) {
        val ci = code[i]
        if (ci == '?') continue
        val x = i % len
        val si = solution[x]
        if (si == ci) continue
        if (si == '?') {
            solution[x] = ci
        } else return null
    }
    return solution
}