package me.anno.aoc26.day9

import me.anno.utils.Utils.readLines
import java.io.File

fun main() {
    val field = readLines(26, 9, "data.txt")
    val deduced = deduceTraces(field)
    println(fieldToStrS(deduced))

    val solved = solveRemainingTracesV3(deduced)
    println(fieldToStrS(solved))

    println(calculateCost(solved))
}

fun solveRemainingTracesV3(field: List<String>): List<String> {

    // I don't want to solve it myself anymore, let's just let glpsol handle it...
    //  each . is an unknown,
    //  specifically four unknowns: does it connect left, top, right, bottom?
    //  and exactly two are true,
    // we need to encode that there is exactly one path...

    val sx = field[0].length

    val variables = StringBuilder()
    val equations = StringBuilder()
    val display = StringBuilder()

    // todo W of the very first cell is special, has two values
    var firstCell = -1
    first@ for (y in field.indices) {
        val line = field[y]
        for (x in line.indices) {
            if (line[x] == '#') continue
            if (line[x] !in "#.") {
                firstCell = x + sx * y
                break@first
            }
        }
    }
    check(firstCell >= 0)

    fun connect(i: Int, j: Int, predicateLetterI: Char) {
        if (i > j) return // quick exit
        // todo encode that IFF there is a connection (predicateLetterI),
        //  that Wi-Wj == 1 or -1
    }

    for (y in field.indices) {
        val line = field[y]
        for (x in line.indices) {
            if (line[x] == '#') continue

            val i = x + sx * y
            if (line[x] == '.') {
                variables.append("var L").append(i).append(", binary;\n")
                variables.append("var R").append(i).append(", binary;\n")
                variables.append("var T").append(i).append(", binary;\n")
                variables.append("var B").append(i).append(", binary;\n")
                variables.append("var W").append(i).append(", integer;\n")

                display.append('L').append(i).append(',')
                display.append('R').append(i).append(',')
                display.append('T').append(i).append(',')
                display.append('B').append(i).append(',')

                equations.append("s.t. Solved").append(i).append(": ")
                    .append('L').append(i).append(" + ")
                    .append('R').append(i).append(" + ")
                    .append('T').append(i).append(" + ")
                    .append('B').append(i).append(" = 2;\n")

                // all constraints: l,r,t,b
                fun declareDependency(dx: Int, dy: Int, self: Char, other: Char) {
                    equations.append("s.t. Dep").append(self).append(i).append(": ")
                        .append(self).append(i).append(" = ")
                    val j = x + dx + sx * (y + dy)
                    when (isConnecting(getSymbolS(field, x + dx, y + dy), leftPattern)) {
                        null -> {
                            connect(i, j, self)
                            equations.append(other).append(j).append(";\n")
                        }
                        true -> {
                            connect(i, j, ' ')
                            equations.append("1;\n")
                        }
                        false -> equations.append("0;\n")
                    }
                }

                declareDependency(1, 0, 'R', 'L')
                declareDependency(-1, 0, 'L', 'R')
                declareDependency(0, 1, 'B', 'T')
                declareDependency(0, -1, 'T', 'B')
            } else if (line[x] != '#') {
                if (i == firstCell) {
                    // todo encode
                    //  that neighbor#1 = 1,
                    //  that neighbor#2 = sx*sy - numBlockages - 1
                } else {
                    variables.append("var W").append(i).append(", integer;\n")
                    // todo encode that Wi-Wj == 1 or -1
                    //   for all sides that are connected
                }
            }
        }
    }

    variables.append(equations)

    display.setLength(display.length - 1)
    variables.append(
        "solve;\n" +
                "display $display;\n" +
                "end;"
    )

    val file = File("./data/aoc26/day9/model.mod")
    file.writeText(variables.toString())

    val process = ProcessBuilder("glpsol", "-m", file.absolutePath)
        .start()

    val solution = HashMap<String, Int>()
    val reader = process.inputStream.bufferedReader()
    while (true) {
        val line = reader.readLine() ?: break
        if (!line.startsWith("Generating ")) println(line)
        val pattern = ".val = "
        val k = line.indexOf(pattern)
        if (k >= 0) {
            val index = line.substring(0, k)
            solution[index] = line.substring(k + pattern.length).toInt()
        }
    }

    TODO("")
}
