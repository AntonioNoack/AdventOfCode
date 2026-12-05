package me.anno.aoc26.day4

import me.anno.utils.Utils.readLines

fun main() {
    // part 2 was waaaayyy too easy :D
    val codes = readLines(26, 4, "data.txt")
        .joinToString("")
    println(minBarcodeLength(codes))
}
