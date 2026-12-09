package me.anno.aoc26.day9

import me.anno.aoc23.day12.toInt
import me.anno.utils.Maths.hasFlag
import me.anno.utils.Utils.readLines
import me.anno.utils.Vector2i

// we must find one valid big course...
//  -> do it via recursive checking

// -> this works, but is too slow for the big field
// create a mask of what is pre-defined,
//  and cache all predefined sequences -> no improvement :/

val directions = listOf(
    Vector2i(-1, 0),
    Vector2i(+1, 0),
    Vector2i(0, -1),
    Vector2i(0, +1),
)

fun findDir(dx: Int, dy: Int): Int {
    return when {
        dx == -1 -> 0
        dx == 1 -> 1
        dy == -1 -> 2
        dy == 1 -> 3
        else -> error("Invalid direction")
    }
}

class PredefinedCache(val field: List<CharArray>) {

    val sx = field[0].size
    val sy = field.size

    val isPredefined = BooleanArray(sx * sy)
    val lookup = IntArray(sx * sy * 4)

    init {
        lookup.fill(-1)
        for (y in field.indices) {
            val line = field[y]
            for (x in line.indices) {
                isPredefined[x + y * sx] = line[x] != '.'
            }
        }
    }

    fun isPredefined(x: Int, y: Int): Boolean = isPredefined[x + sx * y]
    fun jumpTo(x: Int, y: Int, dir: Int): Int {

        val lookupIdx = (x + y * sx) * 4 + dir
        val value = lookup[lookupIdx]
        if (value != -1) return value

        // find next position, which is unsolved,
        //  then try all valid combinations,

        // walk along the route:
        //  we have the best chances for solving it,
        //  and we can easily check if we found a single cycle,
        //  because if not, there is '.' left

        var x = x
        var y = y
        var dx = directions[dir].x
        var dy = directions[dir].y

        fun goRight() {
            check(dx != -1)
            dx = 1; dy = 0
            x++
        }

        fun goLeft() {
            check(dx != 1)
            dx = -1; dy = 0
            x--
        }

        fun goUp() {
            check(dy != 1)
            dy = -1; dx = 0
            y--
        }

        fun goDown() {
            check(dy != -1)
            dy = 1; dx = 0
            y++
        }

        var len = 0
        while (true) {

            len++
            if (!isPredefined(x, y)) {
                val value = y.shl(16) + x.shl(2) + findDir(dx, dy)
                lookup[lookupIdx] = value
                if (false) println("Lookup[$x,$y,$dir] = $value, len: $len")
                return value
            }

            when (field[y][x]) {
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
                else -> error("Unknown block ${field[y][x]}")
            }
        }
    }
}

fun main() {
    val field = readLines(26, 9, "data.txt")
    val deduced = deduceTraces(field)
    println(fieldToStrS(deduced))

    val solved = solveRemainingTracesV2(deduced)
    println(fieldToStrS(solved))

    println(calculateCost(solved))
}

fun solveRemainingTracesV2(field: List<String>): List<String> {
    val field = field.map { it.toCharArray() }
    val predefinedCache = PredefinedCache(field)
    // find start
    for (y in field.indices) {
        val x = field[y].indexOf('F')
        if (x == -1) continue

        // pretend we went up -> next is right
        check(solveRemainingTracesV2(field, x, y, 0, -1, depth = 0, predefinedCache)) {
            "No solution was found :/"
        }
        return field.map { String(it) }
    }
    error("No F found, implement other side starts")
}

fun validateField(field: List<CharArray>) {
    for (y in field.indices) {
        val line = field[y]
        for (x in line.indices) {

            val isLeftConnecting = isConnecting(getSymbolC(field, x - 1, y), leftPattern)
            val isRightConnecting = isConnecting(getSymbolC(field, x + 1, y), rightPattern)
            val isTopConnecting = isConnecting(getSymbolC(field, x, y - 1), topPattern)
            val isBottomConnecting = isConnecting(getSymbolC(field, x, y + 1), bottomPattern)

            if (line[x] == '#') {
                check(isLeftConnecting != true)
                check(isRightConnecting != true)
                check(isTopConnecting != true)
                check(isBottomConnecting != true)
            } else {
                val options = getSolutionOptions(
                    isLeftConnecting, isRightConnecting,
                    isTopConnecting, isBottomConnecting
                )

                // that is sort of fine...
                /*check(options.isNotEmpty()) {
                    "Field is impossible at $x,$y${fieldToStrC(field)}"
                }*/
                check(line[x] in options || options.isEmpty() || line[x] == '.') {
                    "Field is incorrect at $x,$y, '${line[x]}' !in '$options'${fieldToStrC(field)}"
                }
            }
        }
    }
}

fun isImpossible(field: List<CharArray>, x: Int, y: Int): Boolean {
    val isLeftConnecting = isConnecting(getSymbolC(field, x - 1, y), leftPattern)
    val isRightConnecting = isConnecting(getSymbolC(field, x + 1, y), rightPattern)
    val isTopConnecting = isConnecting(getSymbolC(field, x, y - 1), topPattern)
    val isBottomConnecting = isConnecting(getSymbolC(field, x, y + 1), bottomPattern)

    if (getSymbolC(field, x, y) == '#') {
        return isLeftConnecting == true ||
                isRightConnecting == true ||
                isTopConnecting == true ||
                isBottomConnecting == true
    } else {
        val options = getSolutionOptions(
            isLeftConnecting, isRightConnecting,
            isTopConnecting, isBottomConnecting
        )

        return options.isEmpty()
    }
}

class WrittenFieldList {
    var values = IntArray(1024)
    var size = 0

    fun add(x: Int, y: Int) {
        if (size >= values.size) {
            values = values.copyOf(values.size * 2)
        }
        values[size++] = x.shl(16) or y
    }

    fun getX(index: Int) = values[index].shr(16)
    fun getY(index: Int) = values[index].and(0xffff)
}

val writtenFields = WrittenFieldList()

var core = 0L
var iter = 0
var lastTime = System.nanoTime()

fun solveRemainingTracesV2(
    field: List<CharArray>,
    x0: Int, y0: Int, dx0: Int, dy0: Int, // dx/dy = which direction we took last
    depth: Int, predefinedCache: PredefinedCache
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

        if (++core >= 1000_000_000) {
            val t1 = System.nanoTime()
            println(
                "Core ${++iter}B, depth $depth, " +
                        "missing: ${field.sumOf { line -> line.count { c -> c == '.' } }}, " +
                        "dt: ${1e9f / (t1 - lastTime)} cells/ns"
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

        // cache was a nice idea, but it does not improve depth :/
        if (predefinedCache.isPredefined(x, y)) {
            val xzd = predefinedCache.jumpTo(x, y, findDir(dx, dy))
            val dir = directions[xzd.and(3)]
            dx = dir.x
            dy = dir.y
            x = xzd.shr(2).and(0x3fff)
            y = xzd.shr(16)
            continue
        }

        when (field[y][x]) {
            '.' -> {

                val isLeftConnecting = isConnecting(getSymbolC(field, x - 1, y), leftPattern)
                val isRightConnecting = isConnecting(getSymbolC(field, x + 1, y), rightPattern)
                val isTopConnecting = isConnecting(getSymbolC(field, x, y - 1), topPattern)
                val isBottomConnecting = isConnecting(getSymbolC(field, x, y + 1), bottomPattern)

                val options = getSolutionOptions(
                    isLeftConnecting, isRightConnecting,
                    isTopConnecting, isBottomConnecting
                )

                // println("[$depth] Options for $x,$y: '$options', $isLeftConnecting, $isRightConnecting, $isTopConnecting, $isBottomConnecting")
                if (options.isEmpty()) return rollback() // lost, impossible

                for (i in 0 until options.lastIndex) {
                    field[y][x] = options[i]
                    if (isImpossible(field, x, y)) error("Self must be possible")
                    if (isImpossible(field, x - 1, y)) continue
                    if (isImpossible(field, x + 1, y)) continue
                    if (isImpossible(field, x, y - 1)) continue
                    if (isImpossible(field, x, y + 1)) continue

                    if (false) println(
                        "[$depth] Trying ${options[i]} at $x,$y, '$options', " +
                                "$isLeftConnecting, $isRightConnecting, $isTopConnecting, $isBottomConnecting"
                    )
                    if (false) validateField(field)
                    if (solveRemainingTracesV2(
                            field, x, y, dx, dy,
                            depth = depth + 1, predefinedCache
                        )
                    ) {
                        // good, solved
                        return true
                    }
                }

                // directly solved -> good; avoiding recursion
                field[y][x] = options.last()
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

fun getSolutionOptions(
    isLeftConnecting: Boolean?, isRightConnecting: Boolean?,
    isTopConnecting: Boolean?, isBottomConnecting: Boolean?,
): String {

    // check for every position, whether we can solve it,
    //  after solving it, check for every neighbor whether we can solve it

    // a cell is solveable, if we have exactly
    //  two places where a cable must be

    // todo could be optimized lots, but is probably not worth it...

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

    val index = canBeL.toInt() + canBeF.toInt(2) +
            canBe7.toInt(4) + canBeJ.toInt(8) +
            canBePipe.toInt(16) + canBeDash.toInt(32)
    return solutions[index]
}

val solutions = Array(64) { mask ->
    val str = StringBuilder(mask.countOneBits())
    // prefer straight lines by handling them first
    if (mask.hasFlag(16)) str.append('|')
    if (mask.hasFlag(32)) str.append('-')
    if (mask.hasFlag(1)) str.append('L')
    if (mask.hasFlag(2)) str.append('F')
    if (mask.hasFlag(4)) str.append('7')
    if (mask.hasFlag(8)) str.append('J')
    str.toString()
}
