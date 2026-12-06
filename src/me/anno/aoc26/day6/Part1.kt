package me.anno.aoc26.day6

import me.anno.utils.Utils.readLines
import me.anno.utils.Vector2i
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

// benchmarking would be boring, because it already is O(n)
fun main() {
    val connections = readLines(26, 6, "data.txt")
        .flatMap { line -> parseConnections(line) }
    val knownPositions = HashSet<Int>()
    connections.forEach { c ->
        knownPositions.add(c.a)
        knownPositions.add(c.b)
    }
    // our puzzle input is a perfect square...
    val numPos = knownPositions.size
    println("connections: ${connections.size}")
    println("positions: $numPos, sqrt: ${sqrt(numPos.toFloat())}")
    val sideLen = sqrt(numPos.toFloat()).toInt()
    check(sideLen * sideLen == numPos) { "Expected a square" }
    println("minId, maxId: ${connections.minOf { min(it.a, it.b) }}, ${connections.maxOf { max(it.a, it.b) }}")

    // we can use a validating approach,
    //  adding all possible neighbors,
    //  as long as we can... -> not necessary, because we have a dense grid :)

    // anything with three or four neighbors cannot be on the edge

    val nodes = HashMap<Int, Node>(numPos)
    connections.forEach { c ->
        val a = nodes.getOrPut(c.a) { Node(c.a) }
        val b = nodes.getOrPut(c.b) { Node(c.b) }
        if (a !in b.neighbors) b.neighbors.add(a)
        if (b !in a.neighbors) a.neighbors.add(b)
    }

    val byNeighborCount = nodes.values.groupBy { it.neighbors.size }
    println("nodes with 0: ${byNeighborCount[0]?.size}")
    println("nodes with 1: ${byNeighborCount[1]?.size}")
    println("nodes with 2: ${byNeighborCount[2]?.size}")
    println("nodes with 3: ${byNeighborCount[3]?.size}")
    println("nodes with 4: ${byNeighborCount[4]?.size}")

    // the graph is dense, so we can definitely do it easier :)

    val grid = arrayOfNulls<Node>(sideLen * sideLen)

    // first find a corner
    var start = nodes.values.first { it.neighbors.size == 2 }

    // for each inner layer,
    //  mark the outer ones as disabled,
    //  then continue inside, start is the common neighbor of rhs and bhs
    for (gen in 0 until sideLen.shr(1)) {
        start.set(gen, gen, grid, sideLen, gen)
        defineBorder(start, sideLen, grid, gen)

        // visualize grid
        // showGrid(grid, sideLen)
        validateGrid(grid, sideLen)

        // find next start
        val i0 = gen + gen * sideLen
        val rhs = grid[i0 + 1]!!
        val bhs = grid[i0 + sideLen]!!
        start = rhs.neighbors.first { it in bhs.neighbors && !it.isInGrid() }
    }

    println("Center: ${start.id}")

    // manually finding the correct answer:
    // The light with ID 1 goes at coordinates 47,30.
    // The light with ID 2 goes at coordinates 29,59.
    // The light with ID 3 goes at coordinates 56,35.
    for (i in 0 until 8) {
        println()
        val p1 = nodes[1]!!.pos(i)
        val dx = 47 - p1.x
        val dy = 30 - p1.y
        println("2: ${nodes[2]!!.pos(i).add(dx, dy)}")
        println("3: ${nodes[3]!!.pos(i).add(dx, dy)}")
        println("2026: ${nodes[2026]!!.pos(i).add(dx, dy)}")
    }
}

fun showGrid(grid: Array<Node?>, sideLen: Int) {
    println()
    for (y in 0 until sideLen) {
        for (x in 0 until sideLen) {
            print(" ${grid[x + y * sideLen]?.id ?: "?"}".padStart(5, ' '))
        }
        println()
    }
}

fun validateGrid(grid: Array<Node?>, sideLen: Int) {
    for (y in 0 until sideLen) {
        for (x in 0 until sideLen) {
            val node = grid[x + y * sideLen] ?: continue
            for (n in node.neighbors) {
                if (n.isInGrid()) {
                    val delta = abs(n.px - node.px) + abs(n.py - node.py)
                    assert(delta == 1)
                }
            }
        }
    }
}

fun defineBorder(
    start: Node, sideLen: Int,
    grid: Array<Node?>,
    gen: Int
) {

    val runLength = sideLen - gen * 2

    var curr = start
    for (x in 1 until runLength) {
        val next = getNextOnEdge(curr, gen)
        next.set(gen + x, gen, grid, sideLen, gen)
        curr = next
    }
    for (y in 1 until runLength) {
        val next = getNextOnEdge(curr, gen)
        next.set(sideLen - (1 + gen), gen + y, grid, sideLen, gen)
        curr = next
    }
    for (x in runLength - 2 downTo 0) {
        val next = getNextOnEdge(curr, gen)
        next.set(gen + x, sideLen - (1 + gen), grid, sideLen, gen)
        curr = next
    }
    for (y in runLength - 2 downTo 1) {
        val next = getNextOnEdge(curr, gen)
        next.set(gen, gen + y, grid, sideLen, gen)
        curr = next
    }
}

fun getNextOnEdge(curr: Node, generation: Int): Node {
    return curr.neighbors.first { candidate ->
        candidate.neighbors.count { n ->
            // only count neighbors, which are inside, or on the same ring as ours
            n.generation < 0 || n.generation == generation
        } in 2..3 && !candidate.isInGrid()
    }
}

class Node(val id: Int) {

    val neighbors = ArrayList<Node>()
    var px = -1
    var py = -1
    var generation = -1

    fun isInGrid(): Boolean = generation >= 0

    fun set(
        x: Int, y: Int, grid: Array<Node?>, sideLen: Int,
        generation: Int
    ) {
        check(generation >= 0)
        check(this.generation == -1)

        this.px = x
        this.py = y
        this.generation = generation

        val i = x + sideLen * y
        assert(grid[i] == null)
        grid[i] = this
    }

    fun pos(i: Int): Vector2i {
        // return the position when transformed by i
        var x = px
        val y = py
        if (i.and(4) == 4) x = -x
        return Vector2i(x, y).rotate(i)
    }
}

// rotate around zero
fun Vector2i.rotate(i: Int): Vector2i {
    return when (i.and(3)) {
        0 -> this
        1 -> Vector2i(-y, x)
        2 -> Vector2i(-x, -y)
        else -> Vector2i(y, -x)
    }
}

fun Vector2i.add(dx: Int, dy: Int): Vector2i {
    return Vector2i(x + dx, y + dy)
}

data class Connection(val a: Int, val b: Int)

fun parseConnections(line: String): List<Connection> {
    val i0 = line.indexOf('-')
    val a = line.substring(0, i0).toInt()
    val bs = line.substring(i0 + 1).split(',')
    return bs.map { Connection(a, it.toInt()) }
}