package me.anno.aoc26.day11

import me.anno.utils.Utils.readLines
import kotlin.math.max

class LongArrayList {
    var values = LongArray(1024)
    var size = 0

    fun add(value: Long) {
        if (size >= values.size) {
            values = values.copyOf(size * 2)
        }
        values[size++] = value
    }

    fun removeIf(predicate: (Long) -> Boolean) {
        var wi = 0
        for (ri in 0 until size) {
            val value = values[ri]
            if (!predicate(value)) {
                values[wi++] = value
            }
        }
        size = wi
    }

    inline fun forEach(call: (Long) -> Unit) {
        for (i in 0 until size) {
            call(values[i])
        }
    }

    fun clear() {
        size = 0
    }

    fun merge(other: LongArrayList) {

        val newSize = size + other.size
        if (newSize > values.size) {
            values = values.copyOf(max(newSize, values.size * 2))
        }

        ensureSorted()
        other.ensureSorted()

        var i = size - 1
        var j = other.size - 1
        var k = newSize - 1

        var last = Long.MAX_VALUE
        var hasLast = false

        while (i >= 0 || j >= 0) {
            val value = when {
                i < 0 -> other.values[j--]
                j < 0 -> values[i--]
                values[i] > other.values[j] -> values[i--]
                else -> other.values[j--]
            }

            if (!hasLast || value != last) {
                values[k--] = value
                last = value
                hasLast = true
            }
        }

        // The merge was performed backwards.
        val newSize1 = newSize - (k + 1)
        val offset = k + 1
        if (offset > 0) {
            values.copyInto(
                destination = values,
                destinationOffset = 0,
                startIndex = offset,
                endIndex = offset + newSize1
            )
        }

        size = newSize1
    }

    fun ensureSorted() {
        if (size > 1 && this[1] < this[0]) reverse()
        for (i in 1 until size) {
            check(this[i - 1] < this[i])
        }
    }

    fun reverse() {
        var j = size - 1
        val v = values
        for (i in 0 until size.shr(1)) {
            val tmp = v[i]
            v[i] = v[j]
            v[j] = tmp
            j--
        }
    }

    operator fun get(i: Int): Long = values[i]
}

fun main() {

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

        curr.forEach { y ->
            var x = y
            for (j in linearChain.indices) {
                x = linearChain[j].applyRev(x)
            }
            tmp.add(instr.applyRev(x))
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

