package me.anno.aoc26.day8

import me.anno.utils.Utils.readLines
import kotlin.math.abs

class PasswordHash {

    var values = LongArray(64 * 1024)
    var size = 0

    fun add(wi0: Long) {
        if (size >= values.size) {
            values = values.copyOf(values.size * 2)
        }

        values[size++] = wi0
    }

    fun getI0(index: Int) = index
    fun getI1(index: Int) = index * 2 + 1
    fun getW0(index: Int) = values[index]
    fun getW1(index: Int) = getW0(index) + abs(getI1(index) - getI0(index))
}

fun main() {

    val (seed0, start0, length0) = readLines(26, 8, "data.txt")
        .map { it.substring(it.indexOf(": ") + 2) }

    val seed = seed0
    val start = start0.toLong() + 100_000_000_000_000
    val length = length0.toLong()
    val total = start + length - 1
    println("find ${start - 1} until $total")

    val baseline = StringBuilder()
    baseline.append(seed)

    val password = PasswordHash()
    var passwordLength = seed.length.toLong()

    val debug = false

    // build up the lookup
    var n = 1L
    loop@ while (passwordLength < total) {
        if (debug) for (i in 0 until n) {
            baseline.append(baseline[(n * 2 - 2 - i).toInt()])
        }

        password.add(passwordLength)
        passwordLength += n
        n++
    }

    println("len: ${password.size}, $passwordLength")
    if (debug) {
        for (i in 0 until password.size) {
            println(
                "pi=$i, w0-w1: ${password.getW0(i)}-${password.getW1(i)}, " +
                        "i0-i1: ${password.getI0(i)}-${password.getI1(i)}"
            )
        }
        println()
    }

    fun getNth(i: Long): Char {
        var n = i
        while (n >= seed.length) {
            // todo can use binary search
            val pi = (0 until password.size)
                .first { idx -> n in password.getW0(idx) until password.getW1(idx) }

            check(n in password.getW0(pi) until password.getW1(pi))
            // println("$n in ${password.getW0(pi)} .. ${password.getW1(pi)}")

            // is it flipped???
            //   we go backwards, so yes, it is always flipped...
            val jth = n - password.getW0(pi)
            val ni = password.getI1(pi) - 1 - jth
            // val ni = password.getI0(pi)-1 + jth
            // println("jth: $jth of ${password.getI0(pi)} .. ${password.getI1(pi)} -> $ni")

            if (debug) println(
                "n=$n in ${password.getW0(pi)} until ${password.getW1(pi)}, pi=$pi, " +
                        "i0=${password.getI0(pi)}, i1=${password.getI1(pi)}, " +
                        "jth=$jth"
            )

            check(ni < n)
            check(ni >= 0)
            n = ni
        }
        return seed[n.toInt()]
    }

    if (debug) for (i in 0 until total) {
        val expected = baseline[i.toInt()]
        val actual = getNth(i)
        println("Checking $i: $expected vs $actual")
        check(expected == actual)
    }

    // we now have the string, and now we need to find out the Nth character
    val result = StringBuilder(length0.toInt())
    for (i in start - 1 until total) {
        result.append(getNth(i))
    }
    println(result)
    // println(password.substring(start - 1, start - 1 + length))
}
