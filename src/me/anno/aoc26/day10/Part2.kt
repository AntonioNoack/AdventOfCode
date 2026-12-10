package me.anno.aoc26.day10

import me.anno.utils.Utils.readLines
import me.anno.utils.Utils.split
import me.anno.utils.Vector2i
import java.util.*
import kotlin.math.abs


fun main() {
    val lines = readLines(26, 10, "data.txt")
    val fields = lines.split("")
    val parts = fields.map { field ->
        val separators = findSeparators(field)
        findShortestPathLengthInBroadcastMode(field, separators)
    }
    println("parts: $parts")
    val product = parts
        .map { it.toLong() }
        .reduce { a, b -> Math.multiplyExact(a, b) }
    println("product: $product")
}

val directions = listOf(
    Vector2i(-1, 0),
    Vector2i(+1, 0),
    Vector2i(0, -1),
    Vector2i(0, +1),
)

fun findShortestPathLengthInBroadcastMode(field: List<String>, xs: IntArray): Int {
    // find the shortest path, but in broadcast mode:
    //  our "points" are the coordinates of all bots combined,
    //  and we use A*,

    // validate inputs
    val sy = field.size
    val targetY = sy - 2
    val numRobots = xs.lastIndex
    for (i in 0 until numRobots) {
        check(field[1][xs[i] + 1] == '@')
        check(field[targetY][xs[i + 1] - 1] == 'S')
    }

    fun heuristic(point: IntArray): Int {
        var sum = 0
        for (i in point.indices) {
            val p = point[i]
            val px = p.shr(16)
            val py = p.and(0xffff)
            val targetX = xs[i + 1] - 1
            sum += abs(px - targetX) + abs(py - targetY)
        }
        return sum
    }

    val seen = HashSet<Point>()
    val queue = PriorityQueue<Point>(Comparator.comparing { it.numSteps * numRobots + it.heuristic })
    // add first point
    val p = IntArray(numRobots) { (xs[it] + 1).shl(16) or 1 }
    val start = Point(0, heuristic(p), p)
    queue.add(start)
    seen.add(start)

    while (queue.isNotEmpty()) {
        val (numSteps, _, point) = queue.poll()!!
        for (i in directions.indices) {
            val (dx, dy) = directions[i]
            val newPoint = IntArray(point.size)
            var anyPointMoved = false
            for (i in point.indices) {
                // try to move each point
                val p = point[i]
                val px = p.shr(16)
                val py = p.and(0xffff)
                var nx = px + dx
                var ny = py + dy
                if (field[ny][nx] == '#') {
                    nx = px
                    ny = py
                } else anyPointMoved = true
                newPoint[i] = nx.shl(16) + ny
            }
            if (!anyPointMoved) continue

            val h = heuristic(newPoint)
            if (h == 0) return numSteps + 1

            val np = Point(numSteps + 1, h, newPoint)
            if (seen.add(np)) {
                queue.add(np)
            }
        }
    }

    error("Target not found")
}

data class Point(val numSteps: Int, val heuristic: Int, val point: IntArray) {
    override fun equals(other: Any?): Boolean =
        other is Point && other.heuristic == heuristic &&
                this.point.contentEquals(other.point)

    private val hash = heuristic.hashCode() * 31 + point.contentHashCode()
    override fun hashCode(): Int = hash
}