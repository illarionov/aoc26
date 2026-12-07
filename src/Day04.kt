fun main() = Day04.main()

object Day04 {
    fun main() {
        val testInput = readInput("Day04_test")
        val input = readInput("Day04")

        //part1(testInput).also { println("Part 1, test input: $it"); check(it == 16) }
        part1(input).also { println("Part 1, real input: $it"); /* check(it == 2) */ }

        part2(testInput).also { println("Part 2, test input: $it"); check(it == 16) }
        part2(input).also { println("Part 2, real input: $it"); /* check(it == 2) */ }
    }

    private fun part1(input: List<String>): Int {
        return input.sumOf { minInstructions(it) }
    }

    private fun part2(input: List<String>): Int {
        val str = input.joinToString("")
        return minInstructions(str)
    }

    private fun minInstructions(input: String): Int {
        for (length in 1 until input.length) {
            val v = findTemplate(input, length)
            if (v != null) {
                return length
            }
        }
        return input.length
    }

    private fun findTemplate(
        input: String,
        length: Int,
    ): String? {
        val ss = input.windowed(length, length, partialWindows = true).toMutableList()
        ss[ss.lastIndex] = ss[ss.lastIndex].padEnd(length, '?')
        return ss.reduce { acc, string ->
            val res = mutableListOf<Char>()
            for (i in acc.indices) {
                val a = acc[i]
                val b = string[i]
                res += when  {
                    a == b -> a
                    a == '?' -> b
                    b == '?' -> a
                    else -> return null
                }
            }
            res.joinToString("")
        }
    }
}
