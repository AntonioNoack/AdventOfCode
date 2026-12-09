package me.anno.aoc26.day9

import me.anno.aoc23.day12.toInt
import me.anno.utils.Utils.readLines

// slower :/

fun main() {
    val field = readLines(26, 9, "data.txt")
    val deduced = deduceTraces(field)
    println(fieldToStrS(deduced))

    val solved = solveRemainingTracesV2b(deduced)
    println(fieldToStrS(solved))

    println(calculateCost(solved))
}

fun solveRemainingTracesV2b(field: List<String>): List<String> {
    val field = field.map { it.toCharArray() }
    // find start
    for (y in field.indices) {
        val x = field[y].indexOf('F')
        if (x == -1) continue

        // pretend we went up -> next is right
        check(solveRemainingTracesV2b(field, x, y, 0, -1, depth = 0)) { "No solution was found :/" }
        return field.map { String(it) }
    }
    error("No F found, implement other side starts")
}

fun solveRemainingTracesV2b(
    field: List<CharArray>,
    x0: Int, y0: Int, dx0: Int, dy0: Int, // dx/dy = which direction we took last
    depth: Int,
): Boolean {

    // find next position, which is unsolved,
    //  then try all valid combinations,

    // walk along the route:
    //  we have the best chances for solving it,
    //  and we can easily check if we found a single cycle,
    //  because if not, there is '.' left

    var x = x0
    var y = y0
    var dx = dx0
    var dy = dy0

    val writtenFields0 = writtenFields.size

    fun goRight() {
        check(dx != -1)
        dx = 1; dy = 0
        x++
        // println("$x,$y by right")
    }

    fun goLeft() {
        check(dx != 1)
        dx = -1; dy = 0
        x--
        // println("$x,$y by left")
    }

    fun goUp() {
        check(dy != 1)
        dy = -1; dx = 0
        y--
        // println("$x,$y by up")
    }

    fun goDown() {
        check(dy != -1)
        dy = 1; dx = 0
        y++
        // println("$x,$y by down")
    }

    //val backup = field.map { String(it) }

    fun rollback(): Boolean {
        for (i in writtenFields.size - 1 downTo writtenFields0) {
            field[writtenFields.getY(i)][writtenFields.getX(i)] = '.'
        }
        writtenFields.size = writtenFields0
        // validateField(field)
        /* for (y in field.indices) {
             check(backup[y] == String(field[y])) {
                 "Rollback failed y=$y: '${backup[y]}' != ${String(field[y])}"
             }
         }*/
        return false
    }

    if (false) {
        println()
        println("[$depth] Checking $x,$y,$dx,$dy, ${field[y][x]}${fieldToStrC(field)}")
        println()
    }

    var ctr = 0
    while (true) {
        ctr++
        core++

        if (core >= 100_000_000) {
            val t1 = System.nanoTime()
            println(
                "Core ${(++iter) * 100}M, depth $depth, " +
                        "missing: ${field.sumOf { line -> line.count { c -> c == '.' } }}, " +
                        "dt: ${100e6f / (t1 - lastTime)} cells/ns"
            )
            lastTime = t1
            core = 0
        }

        // we would walk around in circles ->
        //  if x == x0 && y == y0 && not on first loop
        if (x == x0 && y == y0 && ctr > 3) {
            // check if we have found a valid solution
            val solved = field.all { line -> '.' !in line }
            if (!solved) rollback()
            return solved
        }

        when (field[y][x]) {
            '.' -> {

                val isLeftConnecting = isConnecting(getSymbolC(field, x - 1, y), leftPattern)
                val isRightConnecting = isConnecting(getSymbolC(field, x + 1, y), rightPattern)
                val isTopConnecting = isConnecting(getSymbolC(field, x, y - 1), topPattern)
                val isBottomConnecting = isConnecting(getSymbolC(field, x, y + 1), bottomPattern)

                var options = getSolutionOptions2(
                    isLeftConnecting, isRightConnecting,
                    isTopConnecting, isBottomConnecting
                )

                // println("[$depth] Options for $x,$y: '$options', $isLeftConnecting, $isRightConnecting, $isTopConnecting, $isBottomConnecting")
                if (options == 0) return rollback() // lost, impossible


                while (options != 0) {
                    val i = options.countTrailingZeroBits()
                    if (1 shl i == options) break
                    options = options and (1 shl i).inv()

                    field[y][x] = options1[i]
                    if (isImpossible(field, x, y)) error("Self must be possible")
                    if (isImpossible(field, x - 1, y)) continue
                    if (isImpossible(field, x + 1, y)) continue
                    if (isImpossible(field, x, y - 1)) continue
                    if (isImpossible(field, x, y + 1)) continue

                    if (false) println(
                        "[$depth] Trying ${options1[i]} at $x,$y, '$options', " +
                                "$isLeftConnecting, $isRightConnecting, $isTopConnecting, $isBottomConnecting"
                    )
                    if (false) validateField(field)
                    if (solveRemainingTracesV2b(field, x, y, dx, dy, depth = depth + 1)) {
                        // good, solved
                        return true
                    }
                }

                // directly solved -> good; avoiding recursion
                field[y][x] = options1[options.countTrailingZeroBits()]
                if (false) validateField(field)
                writtenFields.add(x, y)
                if (false) println("added ($x,$y,${field[y][x]})")
                // continue loop
            }
            'F' -> when {
                dy == -1 -> goRight()
                dx == -1 -> goDown()
                else -> error("Cannot enter F by $dx,$dy")
            }
            'L' -> when {
                dy == 1 -> goRight()
                dx == -1 -> goUp()
                else -> error("Cannot enter L by $dx,$dy")
            }
            '7' -> when {
                dy == -1 -> goLeft()
                dx == 1 -> goDown()
                else -> error("Cannot enter 7 by $dx,$dy")
            }
            'J' -> when {
                dy == 1 -> goLeft()
                dx == 1 -> goUp()
                else -> error("Cannot enter J by $dx,$dy")
            }
            '|' -> when (dy) {
                +1 -> goDown()
                -1 -> goUp()
                else -> error("Cannot enter | by $dx,$dy")
            }
            '-' -> when (dx) {
                +1 -> goRight()
                -1 -> goLeft()
                else -> error("Cannot enter - by $dx,$dy")
            }
            '#' -> error("Cannot walk into blockage")
            else -> error("Unknown block ${field[y][x]}")
        }
    }
}

fun getSolutionOptions2(
    isLeftConnecting: Boolean?, isRightConnecting: Boolean?,
    isTopConnecting: Boolean?, isBottomConnecting: Boolean?,
): Int {

    // todo check for every position, whether we can solve it,
    //  after solving it, check for every neighbor whether we can solve it

    // todo a cell is solveable, if we have exactly
    //  two places where a cable must be

    var canBeL = true
    var canBeJ = true
    var canBe7 = true
    var canBeF = true
    var canBeDash = true
    var canBePipe = true

    if (isLeftConnecting == false) {
        canBeJ = false
        canBe7 = false
        canBeDash = false
    } else if (isLeftConnecting == true) {
        canBeF = false
        canBeL = false
        canBePipe = false
    }

    if (isRightConnecting == false) {
        canBeL = false
        canBeF = false
        canBeDash = false
    } else if (isRightConnecting == true) {
        canBeJ = false
        canBe7 = false
        canBePipe = false
    }

    if (isTopConnecting == false) {
        canBeJ = false
        canBeL = false
        canBePipe = false
    } else if (isTopConnecting == true) {
        canBeF = false
        canBe7 = false
        canBeDash = false
    }

    if (isBottomConnecting == false) {
        canBe7 = false
        canBeF = false
        canBePipe = false
    } else if (isBottomConnecting == true) {
        canBeJ = false
        canBeL = false
        canBeDash = false
    }

    return canBeL.toInt(L_MASK) + canBeF.toInt(F_MASK) +
            canBe7.toInt(S_MASK) + canBeJ.toInt(J_MASK) +
            canBePipe.toInt(PIPE_MASK) + canBeDash.toInt(DASH_MASK)
}

const val PIPE = 0
const val DASH = 1
const val L = 2
const val F = 3
const val S = 4
const val J = 5
const val PIPE_MASK = 1 shl PIPE
const val DASH_MASK = 1 shl DASH
const val L_MASK = 1 shl L
const val F_MASK = 1 shl F
const val S_MASK = 1 shl S
const val J_MASK = 1 shl J
val options1 = "|-LF7J"
