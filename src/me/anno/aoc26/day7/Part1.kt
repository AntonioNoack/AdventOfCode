package me.anno.aoc26.day7

import me.anno.aoc26.day6.add
import me.anno.utils.Utils.readLines
import me.anno.utils.Vector2i

fun main() {
    val lines = readLines(26, 7, "data.txt")
        .parseInstructions()
    val query = Query()
    query.init(lines, extra = false)
    println(query.findPosition("SHOVEL"))
}

class Query {

    val knownPositions = HashMap<String, Vector2i>()
    val byName = HashMap<String, ArrayList<Instruction>>()

    fun eval(name: String): Vector2i {
        val equations = byName[name] ?: error("Missing equations for $name")
        // check(equations.size == 1) { "Multiple equations for $name: $equations" }
        return equations.firstNotNullOf { e ->
            try {
                when (e) {
                    is Absolute -> error("Unexpected")
                    is Delta -> {
                        val base = findPosition(e.base)
                        base.add(e.x, e.y)
                    }
                    is Between -> {
                        val a = findPosition(e.a)
                        val b = findPosition(e.b)
                        Vector2i((a.x + b.x).shr(1), (a.y + b.y).shr(1))
                    }
                    is Extrude -> {
                        val a = findPosition(e.a)
                        val b = findPosition(e.b)
                        Vector2i(2 * a.x - b.x, 2 * a.y - b.y)
                    }
                }
            } catch (e: Exception) {
                println(e.message)
                null
            }
        }
    }

    val checking = HashSet<String>()
    fun findPosition(name: String): Vector2i {
        return knownPositions.getOrPut(name) {
            if (name in checking) error("Recursive search for $name")
            checking.add(name)
            try {
                eval(name)
            } finally {
                checking.remove(name)
            }
        }
    }

    fun init(lines: List<Instruction>, extra: Boolean) {
        for (line in lines) {
            if (line is Absolute) {
                knownPositions[line.name] = Vector2i(line.x, line.y)
            } else {
                byName.getOrPut(line.name) { ArrayList() }.add(line)
            }
            if (extra) {
                if (line is Between) {
                    // are these correct??
                    byName.getOrPut(line.a) { ArrayList() }.add(Extrude(line.a, line.name, line.b))
                    byName.getOrPut(line.b) { ArrayList() }.add(Extrude(line.b, line.name, line.a))
                }
                if (line is Delta) {
                    // are these correct??
                    byName.getOrPut(line.base) { ArrayList() }
                        .add(Delta(line.base, -line.x, -line.y, line.name))
                }
            }
        }
    }
}

fun List<String>.parseInstructions(): List<Instruction> {
    return map { parseInstruction(it) }
}

sealed class Instruction(val name: String)
class Absolute(name: String, val x: Int, val y: Int) : Instruction(name)
class Delta(name: String, val x: Int, val y: Int, val base: String) : Instruction(name) {
    override fun toString(): String {
        return "$name = $base + $x,$y"
    }
}

class Between(name: String, val a: String, val b: String) : Instruction(name) {
    override fun toString(): String {
        return "$name = ($a + $b) / 2"
    }
}

class Extrude(name: String, val a: String, val b: String) : Instruction(name) {
    override fun toString(): String {
        return "$name = 2*$a - $b"
    }
}

fun parseInstruction(line: String): Instruction {
    val parts = line.split(' ', ',')
    check(parts[1] == "is")
    return when (parts[2]) {
        "at" -> Absolute(name(parts[0]), parts[3].toInt(), parts[4].toInt())
        "between" -> Between(name(parts[0]), name(parts[3]), name(parts[5]))
        else -> Delta(name(parts[0]), parts[2].toInt(), parts[3].toInt(), name(parts[5]))
    }
}

fun name(str: String): String {
    check(str.all { it in 'A'..'Z' })
    return str
}
