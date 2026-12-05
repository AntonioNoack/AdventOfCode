package me.anno.aoc26.day5

import me.anno.utils.Utils.readLines

fun main() {
    // sum all numbers creatable from the input with at most three button presses
    val command = readLines(26, 5, "data.txt").first()
    val buttons = parseButtons(command)

    println("Command: $command")
    println("Action on 123: ${buttons.map { it.press(123) }}")

    data class ButtonState(val value: Int, val depth: Int)

    val uniqueNumbers = HashSet<Int>()
    val queue = ArrayList<ButtonState>()
    queue.add(ButtonState(0, 0))

    val maxDepth = 3
    while (queue.isNotEmpty()) {
        val (value, depth) = queue.removeLast()
        val d1 = depth + 1
        for (i in buttons.indices) {
            val b = buttons[i]
            val value1 = b.press(value)
            uniqueNumbers+= value1
            if (d1 < maxDepth) {
                queue.add(ButtonState(value1, d1))
            }
        }
    }
    println(uniqueNumbers.sum())
}

fun interface Button {
    fun press(prev: Int): Int
}

fun parseButtons(str: String): List<Button> {
    // sample: [*9] [7] [0->2] [*6] [9] [oct] [bksp] [1->9] [/3]
    return str.substring(1, str.lastIndex).split("] [")
        .map { parseButton(it) }
}

fun parseButton(str: String): Button {
    return when {
        str.startsWith("*") -> {
            val factor = str.substring(1).toInt()
            Button { prev -> prev * factor }
        }
        str.startsWith("/") -> {
            val factor = str.substring(1).toInt()
            Button { prev -> prev / factor }
        }
        str.contains("->") && str.length == 4 -> { // 15-17%
            val prev = str[0]
            val next = str[3]
            Button { value ->
                value.toString()
                    .replace(prev, next).toInt()
            }
        }
        str == "bksp" -> {
            Button { prev -> prev / 10 }
        }
        str == "oct" -> { // 15-17%
            Button { prev -> prev.toString(8).toInt() }
        }
        else -> {
            // append
            val value = str.toInt()
            Button { prev -> prev * 10 + value }
        }
    }
}