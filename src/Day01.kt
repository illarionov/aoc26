fun main() = Day01.main()

object Day01 {
    fun main() {
        val testInput = readInput("Day00_test")
        val input = readInput("Day00")

        part1(testInput).also { println("Part 1, test input: $it"); check(it == 186276) }
        part1(input).also { println("Part 1, real input: $it"); /*check(it == 193050)*/ }

        part2(testInput).also { println("Part 2, test input: $it"); check(it == 193050) }
        part2(input).also { println("Part 2, real input: $it"); /* check(it == 2) */ }
    }

    private fun part1(input: List<String>): Int {
        val input = input.map { it.toInt() }
        val freqs = input.distinct().map { i -> i to input.count { it == i } }.sortedByDescending { it.second }.take(3)
        println("freqs: $freqs")
        return freqs.map { it.first }.reduce { acc, i -> acc * i }
    }

    private fun part2(input: List<String>): Int {
        val input = input.map { it.toInt() }
        val freqs = input.distinct().map { i -> i to input.count { it == i } }.sortedBy { it.second }.take(3)
        println("freqs: $freqs")
        return freqs.map { it.first }.reduce { acc, i -> acc * i }
    }
}
