fun main() = Day02.main()

object Day02 {
    fun main() {
        val testInput = readInput("Day02_test").first()
        val input = readInput("Day02").first()

        part1("obbvb").also { println("Part 1, test input: $it"); check(it == 16) }
        part1(input).also { println("Part 1, real input: $it"); /* check(it == 2) */ }

        part2("rybryb").also { println("Part 2, test input: $it"); check(it == 32) }
        part2(input).also { println("Part 2, real input: $it"); /* check(it == 2) */ }
    }

    private val P = listOf('r', 'o', 'y', 'g', 'b', 'v')
    private val idx = P.withIndex().associate { it.value to it.index }

    private fun part1(instructions: String): Int {
        var distance = 0
        var position = 0
        for (i in instructions) {
            val step = getStep(P[position], i)
            // println("distance: $distance; position: ${P[position]}, ins: $i step: $step")
            distance += step
            position = (position + step) % P.size
        }
        return distance
    }

    private fun getStep(pos: Char, inst: Char): Int {
        val i1 = idx[pos]!!
        val i2 = checkNotNull(idx[inst]) { "inst: $inst" }
        return if (i1 > i2) {
            (6 - i1) + i2
        } else if (i1 < i2) {
            i2 - i1
        } else {
            6
        }
    }

    private fun part2(instructions: String): Int {
        return part1(rearrange(instructions))
    }

    private fun rearrange(instructions: String): String {
        val res = mutableListOf<Char>()
        var now = instructions.toList()
        var w = 'r'
        while (now.isNotEmpty()) {
            val maxPos = getMaxPos(now, w)
            w = now[maxPos]
            res += w
            now = now.take(maxPos) + now.subList(maxPos + 1, now.size)
        }

        return res.joinToString("")
    }

    private fun getMaxPos(list: List<Char>, w: Char) : Int {
        return list.mapIndexed { index, ch -> index to getStep(w, ch) }.maxBy { it.second }.first
    }
}
