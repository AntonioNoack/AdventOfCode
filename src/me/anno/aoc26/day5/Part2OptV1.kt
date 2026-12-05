package me.anno.aoc26.day5

import me.anno.utils.Utils.readLines

fun main() {
    // sum all numbers creatable from the input with at most four digits
    val command = readLines(26, 5, "data.txt").first()
    val buttons = parseButtons(command)

    println("Command: $command")
    println("Action on 123: ${buttons.map { it.press(123) }}")

    val uniqueNumbers = BooleanArray(10_000)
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
                    uniqueNumbers[value1] = true
                    queue[queueSize++] = (value1)
                }
            }
        }
        var sum = 0
        for (i in uniqueNumbers.indices) {
            if (uniqueNumbers[i]) sum += i
        }
        return sum
    }

    repeat(10) { // warm-up
        sumPossibleFourDigitValues(buttons)
        uniqueNumbers.fill(false)
    }
    val t0 = System.nanoTime()
    val samples = 1000
    repeat(samples) {
        sumPossibleFourDigitValues(buttons)
        uniqueNumbers.fill(false)
    }
    val t1 = System.nanoTime()
    println("${(t1 - t0) / (1e6f * samples)} ms") // ByteArray: 0.88ms
    println(sumPossibleFourDigitValues(buttons))
}
