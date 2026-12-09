package me.anno.aoc26.day8

import me.anno.utils.Utils.readLines
import kotlin.math.sqrt

class PasswordHashV2(val seedLen: Long) {
    fun find(n: Long): Int {
        // pq-formel
        val p = 1.0
        val q = -2 * (n - seedLen)

        // we barely should have enough precision :D
        val k = -p * 0.5 + sqrt((p * p * 0.25) - q)
        return k.toInt()
    }

    fun getI1(index: Int) = index * 2 + 1
    fun getW0(index: Int) = seedLen + (index * (index + 1L)).shr(1)
}

fun main() {

    val (seed0, start0, length0) = readLines(26, 8, "data.txt")
        .map { it.substring(it.indexOf(": ") + 2) }

    val t0 = System.nanoTime()

    val start = start0.toLong() + 100_000_000_000_000
    val length = length0.toLong()
    val total = start + length - 1

    val password = PasswordHashV2(seed0.length.toLong())

    // we now have the string, and now we need to find out the Nth character
    val result = StringBuilder(length0.toInt())
    val t1 = System.nanoTime()
    for (i in start - 1 until total) {
        var n = i
        while (n >= seed0.length) {
            val pi = password.find(n)
            val jth = n - password.getW0(pi)
            val ni = password.getI1(pi) - 1 - jth
            n = ni
        }
        result.append(seed0[n.toInt()])
    }

    val t2 = System.nanoTime()
    println("${(t1 - t0) / 1e6f} ms base, ${(t2 - t1) / 1e6f} ms lookup")
    // was 115ms base + 225ms lookup,
    // has become ~0.21 ms base + ~0.029 ms lookup -> can't be optimized much further :3

    println(result)
    check(result.toString() == "qtktvdbqmkhtvdbq")
    // println(password.substring(start - 1, start - 1 + length))
}
