package me.anno.aoc26.day5

import me.anno.utils.Utils.readLines

fun main() {
    // sum all numbers creatable from the input with at most four digits
    val command = readLines(26, 5, "data.txt").first()
    val buttons = parseButtons(command)

    println("Command: $command")
    println("Action on 123: ${buttons.map { it.press(123) }}")

    val uniqueNumbers = HashSet<Int>()
    val queue = ArrayList<Int>()
    queue.add(0)

    while (queue.isNotEmpty()) {
        val value = queue.removeLast()
        for (i in buttons.indices) {
            val b = buttons[i]
            val value1 = b.press(value)
            if (value1 < 10_000 && uniqueNumbers.add(value1)) {
                queue.add(value1)
            }
        }
    }
    println(uniqueNumbers.sum())
}
