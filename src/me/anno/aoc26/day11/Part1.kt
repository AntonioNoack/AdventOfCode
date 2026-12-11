package me.anno.aoc26.day11

import me.anno.utils.Utils.readLines

fun main() {
    val instructions = readLines(26, 11, "data.txt")
        .map { line -> parseInstruction(line) }
    var acc = 2026L
    for (instr in instructions) {
        acc = instr.applyTo(acc)
    }
    println(acc)
}

fun parseInstruction(line: String): Instruction {
    val prefix2 = "acc = "
    val prefix1 = "acc = acc + "
    val end1 = " if acc "
    val end = line.indexOf(end1)
    val conditionExtra: Long
    var conditionType = ConditionType.NONE
    val endI = if (end >= 0) {
        conditionType = when (line[end + end1.length]) {
            '<' -> ConditionType.LESS_THAN
            '>' -> ConditionType.GREATER_THAN
            else -> error("Unknown condition type $line")
        }
        check(line[end + end1.length + 1] == ' ')
        conditionExtra = line.substring(end + end1.length + 2).toLong()
        end
    } else {
        conditionExtra = 0L
        line.length
    }

    val value: Long
    val type = when {
        line.startsWith(prefix1) -> {
            value = line.substring(prefix1.length, endI).toLong()
            InstructionType.ADD
        }
        line.startsWith(prefix2) -> {
            value = line.substring(prefix2.length, endI - " - acc".length).toLong()
            InstructionType.REV_SUB
        }
        else -> error("Invalid instruction: $line")
    }

    return Instruction(type, value, conditionType, conditionExtra)
}

enum class InstructionType {
    ADD,
    REV_SUB
}

enum class ConditionType {
    NONE,
    LESS_THAN,
    GREATER_THAN,
}

class Instruction(
    val type: InstructionType, val immediate: Long,
    val condition: ConditionType, val conditionImmediate: Long
) {

    fun applyTo(value: Long): Long {
        if (!isValid(value)) return value
        return when (type) {
            InstructionType.ADD -> value + immediate
            InstructionType.REV_SUB -> immediate - value
        }
    }

    fun isValid(value: Long): Boolean = when (condition) {
        ConditionType.NONE -> true
        ConditionType.LESS_THAN -> value < conditionImmediate
        ConditionType.GREATER_THAN -> value > conditionImmediate
    }

    fun applyRev(y: Long): Long {
        return when (type) {
            InstructionType.ADD -> y - immediate
            InstructionType.REV_SUB -> immediate - y
        }
    }
}
