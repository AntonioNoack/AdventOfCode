package me.anno.aoc26.day3

import me.anno.utils.Utils.readLines
import java.util.*

fun main() {
    val field = readLines(26, 3, "data.txt")
        .mapNotNull { rowToTrees(it) }
    var count = 0
    for (y0 in 0 until field.lastIndex) {
        for (y1 in y0 + 1 until field.size) {
            var x0 = -1
            while (true) {
                x0 = field[y0].nextSetBit(x0 + 1)
                if (x0 < 0) break

                val x1 = x0 + y1 - y0 // must be a square
                if (!field[y1][x0]) continue
                if (!field[y0][x1]) continue
                if (!field[y1][x1]) continue

                println("found field $x0-$x1,$y0-$y1")
                count++
            }
        }
    }
    println(count)
}

fun rowToTrees(line: String): BitSet? {
    if (line.isBlank()) return null
    val result = BitSet(line.length)
    for (i in line.indices) {
        result.set(i, line[i] == '#')
    }
    return result
}