package me.anno.aoc26.day9

import me.anno.utils.Utils.readLines

// find regions of connected dots,
//  and ignore anything else,
//  then try to solve that single region

// todo we have 2*n connectors to each color,
//  2=trivial, not all connection-pair-lists are valid, only a few (still a lot) are,
//  and we need to find a route in that, that connects them all...

// todo trace which colors are connected to each other...
//  then try to find a solution on that high-level-graph,
//  while filling in the low-level graph, if there are multiple solutions...

fun main() {
    val field = readLines(26, 9, "data.txt")
    val deduced = deduceTraces(field)
    println(fieldToStrS(deduced))

    val ids = findRegionsOfConnectedDots(deduced)
    val solved = solveRemainingTracesV2(deduced, ids)
    println(fieldToStrS(solved))

    println(calculateCost(solved))
}

fun solveRemainingTracesV2(field: List<String>, ids: IntArray): List<String> {
    val field = field.map { it.toCharArray() }
    val sx = field[0].size
    // find start
    for (y in field.indices) {
        val line = field[y]
        for (x in line.indices) {
            val c = line[x]
            if (c in leftPattern && line[x + 1] == '.') { // rhs
                check(ids[(x + 1) + y * sx] > 0)
                check(solveRemainingTracesV2(field, x, y, dx0 = 1, dy0 = 0, ids)) {
                    "No solution was found :/"
                }
            }
            if (c in rightPattern && line[x - 1] == '.') { // lhs
                check(ids[(x - 1) + y * sx] > 0)
                check(solveRemainingTracesV2(field, x, y, dx0 = -1, dy0 = 0, ids)) {
                    "No solution was found :/"
                }
            }
            if (c in topPattern && field[y + 1][x] == '.') { // bottom
                check(ids[x + (y + 1) * sx] > 0)
                check(solveRemainingTracesV2(field, x, y, dx0 = 0, dy0 = 1, ids)) {
                    "No solution was found :/"
                }
            }
            if (c in bottomPattern && field[y - 1][x] == '.') { // top
                check(ids[x + (y - 1) * sx] > 0)
                check(solveRemainingTracesV2(field, x, y, dx0 = 0, dy0 = -1, ids)) {
                    "No solution was found :/"
                }
            }
        }
    }

    // validate it is correct
    validateField(field)

    // validate it is complete
    check(field.sumOf { it.count { c -> c == '.' } } == 0)

    // solution: 8719555812
    // todo we must ensure there is only a single loop :/
    //  our current solution is incorrect because of that...

    return field.map { String(it) }
}

fun findRegionsOfConnectedDots(field: List<String>): IntArray {
    val sx = field[0].length
    val sy = field.size
    val colors = IntArray(sx * sy)

    // starting from X, discover all nearby cells

    var color = 1
    var sum = 0

    fun markCells(x: Int, y: Int) {
        if (field[y][x] != '.') return

        val cellId = x + y * sx
        if (colors[cellId] == color) return
        check(colors[cellId] == 0)
        colors[cellId] = color
        sum++

        if (x + 1 < sx) markCells(x + 1, y)
        if (x > 0) markCells(x - 1, y)
        if (y + 1 < sy) markCells(x, y + 1)
        if (y > 0) markCells(x, y - 1)
    }

    for (y in field.indices) {
        val line = field[y]
        for (x in line.indices) {
            if (line[x] == '.' && colors[x + y * sx] == 0) {
                markCells(x, y)
                color++
                sum = 0
            }
        }
    }
    return colors
}


fun solveRemainingTracesV2(
    field: List<CharArray>,
    x0: Int, y0: Int, dx0: Int, dy0: Int, // dx/dy = which direction we took last
    ids: IntArray
): Boolean {

    val x = x0 + dx0
    val y = y0 + dy0

    val sx = field[0].size
    val color = ids[x + sx * y]
    check(color != 0)
    check(field[y][x] == '.')

    return solveRemainingTracesV2(field, x, y, depth = 0)

}

fun solveRemainingTracesV2(
    field: List<CharArray>,
    x: Int, y: Int, depth: Int,
): Boolean {

    // within the connected region, we must find a viable solution,
    //  all cells with ID must be solved!

    // prefer solving a cell with little options?

    if (field[y][x] != '.') return true // already solved

    val isLeftConnecting = isConnecting(getSymbolC(field, x - 1, y), leftPattern)
    val isRightConnecting = isConnecting(getSymbolC(field, x + 1, y), rightPattern)
    val isTopConnecting = isConnecting(getSymbolC(field, x, y - 1), topPattern)
    val isBottomConnecting = isConnecting(getSymbolC(field, x, y + 1), bottomPattern)
    val options = getSolutionOptions(isLeftConnecting, isRightConnecting, isTopConnecting, isBottomConnecting)
    if (options.isEmpty()) return false

    val depth1 = depth + 1
    for (i in options.indices) {
        field[y][x] = options[i]
        // check all sides
        var isValid = true
        if (isLeftConnecting == null) isValid = solveRemainingTracesV2(field, x - 1, y, depth1)
        if (isValid && isRightConnecting == null) isValid = solveRemainingTracesV2(field, x + 1, y, depth1)
        if (isValid && isTopConnecting == null) isValid = solveRemainingTracesV2(field, x, y - 1, depth1)
        if (isValid && isBottomConnecting == null) isValid = solveRemainingTracesV2(field, x, y + 1, depth1)
        if (isValid) return true
    }

    // reset state
    field[y][x] = '.'
    return false
}
