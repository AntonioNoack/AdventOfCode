package me.anno.aoc26.day7

import me.anno.utils.Utils.readLines

fun main() {
    // does not find a solution
    val lines = readLines(26, 7, "data.txt")
        .parseInstructions()
    val query = Query()
    query.init(lines, extra = true)
    println(query.findPosition("X"))
}