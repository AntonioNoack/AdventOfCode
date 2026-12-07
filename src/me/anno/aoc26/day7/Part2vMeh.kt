package me.anno.aoc26.day7

import me.anno.utils.Utils.readLines
import java.io.File

// "brute force"
fun main() {
    val lines = readLines(26, 7, "data.txt")
        .parseInstructions()

    val knownNames = HashSet<String>()
    for (line in lines) {
        knownNames.add(line.name)
        when (line) {
            is Delta -> knownNames.add(line.base)
            is Between -> {
                knownNames.add(line.a)
                knownNames.add(line.b)
            }
            else -> {}
        }
    }

    // what do we search? just a solution
    val file = File("./data/aoc26/day7/model.mod")

    val init = StringBuilder()
    init.append("# Init\n")
    for (name in knownNames) {
        init.append("var ").append(name).append("x;\n")
        init.append("var ").append(name).append("y;\n")
    }

    val body = StringBuilder()
    body.append("\n# Body\n")

    var k = 0
    fun begin() {
        body.append("s.t. Eq").append(k++).append(": ")
    }

    fun end() {
        body.append(";\n")
    }

    for (e in lines) {
        when (e) {
            is Absolute -> {
                begin(); body.append(e.name).append("x = ").append(e.x); end()
                begin(); body.append(e.name).append("y = ").append(e.y); end()
            }
            is Delta -> {
                begin(); body.append(e.name).append("x = ").append(e.x).append(" + ").append(e.base).append("x"); end()
                begin(); body.append(e.name).append("y = ").append(e.y).append(" + ").append(e.base).append("y"); end()
            }
            is Between -> {
                begin(); body.append(e.name).append("x*2 = ").append(e.a).append("x + ").append(e.b).append("x"); end()
                begin(); body.append(e.name).append("y*2 = ").append(e.a).append("y + ").append(e.b).append("y"); end()
            }
            else -> error("Skipped")
        }
    }

    init.append(body)
    init.append("\n# End\n")
    init.append(
        "" +
                "solve;\n" +
                "display Xx,Xy;\n" +
                "end;"
    )
    file.writeText(init.toString())

    // minimize obj: ${(0 until numButtons).joinToString(" + ") { "x$it" }};

    val process = ProcessBuilder("glpsol", "-m", file.absolutePath)
        .start()

    val reader = process.inputStream.bufferedReader()
    while (true) {
        val line = reader.readLine() ?: break
        if (line.startsWith("Generating ")) continue
        println(line)
    }
}