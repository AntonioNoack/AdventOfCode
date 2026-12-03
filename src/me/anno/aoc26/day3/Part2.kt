package me.anno.aoc26.day3

import me.anno.utils.Utils.readLines
import me.anno.utils.Vector2i

fun main() {

    // grid for fast O(1) lookup
    val field = readLines(26, 3, "data.txt")
        .mapNotNull { rowToTrees(it) }

    // list for fast O(n²) iteration
    val trees = ArrayList<Vector2i>()
    for (y in field.indices) {
        var x = -1
        while (true) {
            x = field[y].nextSetBit(x + 1)
            if (x < 0) break

            trees.add(Vector2i(x, y))
        }
    }

    fun hasTree(x: Int, y: Int): Boolean {
        return x >= 0 && y in field.indices && field[y][x]
    }

    var count = 0
    for (i in trees.indices) {
        val (x0, y0) = trees[i]
        check(hasTree(x0, y0))
        for (j in i + 1 until trees.size) {

            val (x1, y1) = trees[j]
            check(hasTree(x1, y1))
            if (x1 < x0 || y1 < y0) continue // invalid squares
            if (x1 == x0) continue // allowing both 90° variants would duplicate squares

            // check if it is a square
            val dx = x1 - x0
            val dy = y1 - y0
            if (hasTree(x0 - dy, y0 + dx) &&
                hasTree(x1 - dy, y1 + dx)
            ) count++
        }
    }

    println(count)
}
