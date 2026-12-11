package me.anno.aoc26.day11

import me.anno.utils.Utils.readLines

fun main() {

    // fails at instruction 74/176 (reverse, so 128 passed) due to OOM, 537M values, using 21GB of memory
    val instructions = readLines(26, 11, "data.txt")
        .map { line -> parseInstruction(line) }

    val curr = LongArrayList()
        .apply { add(2026) }

    val tmp = LongArrayList()
    val linearChain = ArrayList<Instruction>()
    for (i in instructions.lastIndex downTo 0) {
        val instr = instructions[i]
        if (instr.condition == ConditionType.NONE) {
            linearChain.add(instr)
            continue
        }

        val currV = curr.values
        for (i in 0 until curr.size) {
            var x = currV[i]
            for (j in linearChain.indices) {
                x = linearChain[j].applyRev(x)
            }
            currV[i] = x
        }

        curr.forEach { y ->
            tmp.add(instr.applyRev(y))
        }
        check(tmp.size == curr.size)
        linearChain.clear()

        curr.removeIf { value -> instr.isValid(value) }
        tmp.removeIf { value -> !instr.isValid(value) }

        curr.merge(tmp)
        tmp.clear()

        println("[$i/${instructions.size}]: ${curr.size}, ${curr.size / 1e6f}M")
    }
    println(curr.size)
}

