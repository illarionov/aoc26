fun main() = Day10.main()

object Day10 {
    fun main() {
        val testInput = readInputLine("Day10_test")
        val input = readInputLine("Day10")

        part1(testInput).also { println("Part 1, test input: $it"); check(it == 48384L) }
        part1(input).also { println("Part 1, real input: $it"); check(it == 35693199360) }

        part2(testInput).also { println("Part 2, test input: $it"); /* check(it == 2) */ }
        part2(input).also { println("Part 2, real input: $it"); /* check(it == 2) */ }
    }

    private fun part1(input: String): Long {
        val regions = input.split("\n\n")
        return regions.mapIndexed { index, field ->
            calculateMinMoves(index, field.lines()).also {
                println("Sum for field $index: $it")
            }
        }.fold(1L) { acc, i -> acc * i }
    }

    private fun calculateMinMoves(no: Int, field: List<String>): Long {
        val robots = mutableSetOf<XY>()
        field.forEachIndexed { y, row ->
            row.forEachIndexed { x, ch ->
                if (ch == '@') robots += XY(x, y)
            }
        }
        return robots.sumOf { robot ->
            calculateMinMoves(field, robot).toLong().also {
                println("Found min instructions for field $no / $robot: $it")
            }
        }
    }

    private fun calculateMinMoves(field: List<String>, start: XY): Int {
        var min = Int.MAX_VALUE
        val dq = ArrayDeque<Pair<XY, Set<XY>>>()
        dq.addLast(start to emptySet())
        while (dq.isNotEmpty()) {
            val [pos, done] = dq.last()
            if (field[pos] == 'S') {
                min = minOf(min, done.size + 1)
                dq.removeLast()
                continue
            }
            if (done.size + 1 > min) {
                dq.removeLast()
                continue
            }

            dq.removeLast()
            val newTraversed = done + pos
            for (next in field.candidates(pos, done)) {
                dq.addLast(next to newTraversed)
            }
        }

        check(min != Int.MAX_VALUE) { "shelter not found" }

        return min - 1
    }

    private fun List<String>.candidates(pos: XY, done: Set<XY>): List<XY> {
        val h = this.size
        val w = this[0].length
        return listOf(
            XY(x = pos.x - 1, y = pos.y),
            XY(x = pos.x, y = pos.y - 1),
            XY(x = pos.x + 1, y = pos.y),
            XY(x = pos.x, y = pos.y + 1),
        ).filter {
            it.x in 0..<w && it.y in 0..<h && it !in done && (this[it] == '.' || this[it] == 'S')
        }
    }

    private fun part2(input: String): Int {
        return input.length
    }

    private operator fun List<String>.get(xy: XY): Char = this[xy.y][xy.x]

    private data class XY(val x: Int, val y: Int) {
        override fun toString(): String {
            return "[$y,$x]"
        }
    }
}
