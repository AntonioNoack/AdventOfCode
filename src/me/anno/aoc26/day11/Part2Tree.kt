package me.anno.aoc26.day11

import me.anno.utils.Utils.readLines
import kotlin.math.max
import kotlin.math.min

open class Node(val min: Long, val max: Long)

class Branch(
    val left: Node, val right: Node,
    val addendLeft: Long, val reverseLeft: Boolean,
    clampMin: Long, clampMax: Long
) : Node(
    max(min(left.min + addendLeft, right.min), clampMin),
    min(max((if (reverseLeft) -left.min else left.max) + addendLeft, right.max), clampMax)
)

fun main() {

    val instructions = readLines(26, 11, "data.txt")
        .map { line -> parseInstruction(line) }

    // todo this needs a tree to reduce the burden,
    //  and then overlap needs to be removed :( (I don't want to merge trees),
    //  and we need to add filter-criteria

}

