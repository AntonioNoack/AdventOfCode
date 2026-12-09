package me.anno.aoc26.day8

import me.anno.utils.Utils.readLines

fun main() {
    val (seed, start0, length0) = readLines(26, 8, "sample2.txt")
        .map { it.substring(it.indexOf(": ") + 2) }
    val start = start0.toInt()
    val length = length0.toInt()
    val total = start + length - 1
    val password = StringBuilder(total)
    password.append(seed)
    var n = 1
    loop@while (true) {
        for (i in 0 until n) {
            if (password.length < total) password.append(password[n * 2 - 2 - i])
            else break@loop
        }
        println(password)
        n++
    }
    println(password.substring(start - 1, start - 1 + length))
}