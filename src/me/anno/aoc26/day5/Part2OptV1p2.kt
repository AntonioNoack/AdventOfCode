package me.anno.aoc26.day5

import me.anno.utils.Utils.readLines
import java.util.*

fun main() {
    // sum all numbers creatable from the input with at most four digits
    val command = readLines(26, 5, "data.txt").first()
    val buttons = parseButtons(command)

    println("Command: $command")
    println("Action on 123: ${buttons.map { it.press(123) }}")

    val uniqueNumbers = BitSet(10_000)
    val queue = IntArray(10_000)

    fun sumPossibleFourDigitValues(buttons: List<Button>): Int {
        queue[0] = 0
        var queueSize = 1

        while (queueSize > 0) {
            val value = queue[--queueSize]
            for (i in buttons.indices) {
                val b = buttons[i]
                val value1 = b.press(value)
                if (value1 < 10_000 && !uniqueNumbers[value1]) {
                    uniqueNumbers.set(value1)
                    queue[queueSize++] = (value1)
                }
            }
        }
        var sum = 0
        var i = 0
        while (true) {
            i = uniqueNumbers.nextSetBit(i + 1)
            if (i < 0) return sum
            sum += i
        }
    }

    repeat(10) { // warm-up
        sumPossibleFourDigitValues(buttons)
        uniqueNumbers.clear()
    }
    val t0 = System.nanoTime()
    val samples = 100000
    repeat(samples) {
        sumPossibleFourDigitValues(buttons)
        uniqueNumbers.clear()
    }
    val t1 = System.nanoTime()
    println("${(t1 - t0) / (1e6f * samples)} ms") // ByteArray: 0.90ms
    println(sumPossibleFourDigitValues(buttons))

    // -> our current bottleneck is the buttons itself,
    //  probably the string-based operations
}
