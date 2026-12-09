package me.anno.aoc26.day9

import java.util.*

// I don't want to implement this...

fun deduceTraces2(field: List<String>): List<String> {
    val colors = findRegionsOfConnectedDots(field)
    val field = field.map { it.toCharArray() }

    val cache = PredefinedCache(field)

    val handledColors = BitSet()
    val sx = field[0].size
    for (y in field.indices) {
        val line = field[y]
        for (x in line.indices) {
            val color = colors[x + y * sx]
            if (!handledColors[color]) {
                handledColors[color] = true

                // todo check how many cases there are,
                //  reject any self-circles
                //  if only one possibility remains, it is solved

                // todo what is a self-circle?
                //  cache[x,y,dir] leads to the same color

                TODO()

            }
        }
    }

    return field.map { String(it) }
}
