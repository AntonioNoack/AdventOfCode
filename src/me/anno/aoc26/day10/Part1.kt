package me.anno.aoc26.day10

import me.anno.utils.Utils.readLines
import me.anno.utils.Utils.split
import me.anno.utils.Vector2i

fun main() {
    val lines = readLines(26, 10, "data.txt")
    val fields = lines.split("")
    val parts = fields.map { field ->
        val separators = findSeparators(field)
        val lengths = List(separators.lastIndex) { i ->
            findShortestPathLength(field, separators[i])
        }
        println("lengths[${fields.indexOf(field)}]: $lengths")
        lengths.sum()
    }
    println("parts: $parts")
    val product = parts
        .map { it.toLong() }
        .reduce { a, b -> Math.multiplyExact(a, b) }
    println("product: $product")
}

fun findSeparators(field: List<String>): IntArray {
    var result = IntArray(16)
    var numResults = 0
    for (x in field[0].indices) {
        if (isFilled(field, x)) {
            result[numResults++] = x
            if (numResults == result.size) {
                result = result.copyOf(numResults * 2)
            }
        }
    }
    return result.copyOf(numResults)
}

fun isFilled(field: List<String>, x: Int): Boolean {
    for (i in field.indices) {
        if (field[i][x] != '#') return false
    }
    return true
}

fun findShortestPathLength(field: List<String>, x0: Int): Int {
    // find number of steps it takes the robot

    check(field[1][x0 + 1] == '@')

    val reached = HashSet<Vector2i>()
    val nextReachable = ArrayList<Vector2i>()

    fun addMaybe(pos: Vector2i): Boolean {
        when (field[pos.y][pos.x]) {
            '#', '@' -> return false
            '.' -> {
                if (reached.add(pos)) {
                    nextReachable.add(pos)
                }
                return false
            }
            'S' -> return true
            else -> error("Unexpected cell type")
        }
    }

    val start = Vector2i(x0 + 1, 1)
    reached.add(start)
    nextReachable.add(start)

    var distance = 1
    while (nextReachable.isNotEmpty()) {
        val s0 = nextReachable.size
        for (i in 0 until s0) {
            val cell = nextReachable[i]
            // check all directions
            if (addMaybe(Vector2i(cell.x + 1, cell.y))) return distance
            if (addMaybe(Vector2i(cell.x - 1, cell.y))) return distance
            if (addMaybe(Vector2i(cell.x, cell.y + 1))) return distance
            if (addMaybe(Vector2i(cell.x, cell.y - 1))) return distance
        }
        nextReachable.subList(0, s0).clear()
        distance++
    }
    error("Did not find target, checked ${reached.size} points")
}