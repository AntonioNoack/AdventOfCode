package me.anno.aoc26.day9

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