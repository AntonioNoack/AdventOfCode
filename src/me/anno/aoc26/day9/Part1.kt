package me.anno.aoc26.day9

import me.anno.aoc23.day12.toInt
import me.anno.utils.Utils.readLines

fun main() {
    val field = readLines(26, 9, "data.txt")
    val deduced = deduceTraces(field)
    if (false) assert(
        readLines(26, 9, "solution2p1.txt").joinToString("\n") ==
                deduced.joinToString("\n")
    ) {
        println(deduced.joinToString("\n"))
        "Invalid solution"
    }
    println(calculateCost(deduced))
}

fun calculateCost(field: List<String>): Long {
    var sum = 0L
    for (y in field.indices) {
        val line = field[y]
        for (x in line.indices) {
            sum += getSymbolCost(line[x]) * getPositionalCost(x, y)
        }
    }
    return sum
}

fun getSymbolCost(symbol: Char): Int {
    return when (symbol) {
        '|' -> 2
        '-' -> 3
        'F' -> 5
        '7' -> 7
        'L' -> 11
        'J' -> 13
        '.', '#' -> 0
        else -> error("Unknown symbol")
    }
}

fun getPositionalCost(x: Int, y: Int): Int {
    return 1 + x * 1000 + y
}

fun getSymbolC(field: List<CharArray>, x: Int, y: Int): Char {
    val line = field.getOrNull(y) ?: return '#'
    return line.getOrElse(x) { '#' }
}

fun getSymbolS(field: List<String>, x: Int, y: Int): Char {
    val line = field.getOrNull(y) ?: return '#'
    return line.getOrElse(x) { '#' }
}

fun isConnecting(symbol: Char, pattern: String): Boolean? {
    return when (symbol) {
        '.' -> null
        in pattern -> true
        else -> false
    }
}

val leftPattern = "LF-"
val rightPattern = "7J-"
val topPattern = "F7|"
val bottomPattern = "LJ|"

fun getDeducedSymbol(
    field: List<CharArray>, x: Int, y: Int,
    isLeftConnecting: Boolean?, isRightConnecting: Boolean?,
    isTopConnecting: Boolean?, isBottomConnecting: Boolean?,
): Char {
    val base = field[y][x]
    if (base != '.') return base // already solved

    // todo check for every position, whether we can solve it,
    //  after solving it, check for every neighbor whether we can solve it

    // todo a cell is solveable, if we have exactly
    //  two places where a cable must be

    val numSidesConnecting = (isLeftConnecting == true).toInt() +
            (isRightConnecting == true).toInt() +
            (isTopConnecting == true).toInt() +
            (isBottomConnecting == true).toInt()

    val numSidesBlocking = (isLeftConnecting == false).toInt() +
            (isRightConnecting == false).toInt() +
            (isTopConnecting == false).toInt() +
            (isBottomConnecting == false).toInt()

    if (numSidesConnecting < 2 && numSidesBlocking < 2) return base // not solvable
    if (numSidesConnecting > 2) error("Too many connecting sides at $x,$y${fieldToStrC(field)}")
    if (numSidesBlocking > 2) error("Too many blocking sides at $x,$y${fieldToStrC(field)}")

    val newChar = if (numSidesConnecting == 2) {
        when {
            isLeftConnecting == true && isRightConnecting == true -> '-'
            isTopConnecting == true && isBottomConnecting == true -> '|'
            isLeftConnecting == true && isTopConnecting == true -> 'J'
            isRightConnecting == true && isTopConnecting == true -> 'L'
            isLeftConnecting == true && isBottomConnecting == true -> '7'
            isRightConnecting == true && isBottomConnecting == true -> 'F'
            else -> error("Invalid combination")
        }
    } else {
        check(numSidesBlocking == 2)
        when {
            isLeftConnecting == false && isRightConnecting == false -> '|'
            isTopConnecting == false && isBottomConnecting == false -> '-'
            isLeftConnecting == false && isTopConnecting == false -> 'F'
            isLeftConnecting == false && isBottomConnecting == false -> 'L'
            isRightConnecting == false && isTopConnecting == false -> '7'
            isRightConnecting == false && isBottomConnecting == false -> 'J'
            else -> error("Invalid combination")
        }
    }
    if (false) println("($x,$y) = $newChar, $numSidesConnecting/$numSidesBlocking, $isLeftConnecting, $isRightConnecting, $isTopConnecting, $isBottomConnecting")
    return newChar
}

fun checkSolvable(field: List<CharArray>, x: Int, y: Int) {
    if (field[y][x] != '.') return // already solved

    val isLeftConnecting = isConnecting(getSymbolC(field, x - 1, y), leftPattern)
    val isRightConnecting = isConnecting(getSymbolC(field, x + 1, y), rightPattern)
    val isTopConnecting = isConnecting(getSymbolC(field, x, y - 1), topPattern)
    val isBottomConnecting = isConnecting(getSymbolC(field, x, y + 1), bottomPattern)

    val newChar = getDeducedSymbol(
        field, x, y,
        isLeftConnecting, isRightConnecting,
        isTopConnecting, isBottomConnecting
    )

    if (newChar == '.') return // no progress
    field[y][x] = newChar

    // check neighbors, which were null
    if (isLeftConnecting == null) checkSolvable(field, x - 1, y)
    if (isRightConnecting == null) checkSolvable(field, x + 1, y)
    if (isTopConnecting == null) checkSolvable(field, x, y - 1)
    if (isBottomConnecting == null) checkSolvable(field, x, y + 1)
}

fun deduceTraces(field: List<String>): List<String> {
    val field = field.map { it.toCharArray() }

    for (y in field.indices) {
        val line = field[y]
        for (x in line.indices) {
            checkSolvable(field, x, y)
        }
    }

    return field.map { String(it) }
}

fun fieldToStrS(field: List<String>): String {
    return field.joinToString(separator = "\n", prefix = "\n")
}

fun fieldToStrC(field: List<CharArray>): String {
    return field.joinToString(separator = "\n", prefix = "\n") { String(it) }
}