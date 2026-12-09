import kotlin.collections.sorted

fun main() = Day09.main()

object Day09 {
    fun main() {
        val testInput = readInput("Day09_test")
        val input = readInput("Day09")

        part1(testInput).also { println("Part 1, test input: $it"); check(it == 1853455L) }
        part1(input).also { println("Part 1, real input: $it"); check(it == 7906715229L) }

        part2(testInput).also { println("Part 2, test input: $it"); check(it == 2_663_193L) }
        part2(input).also { println("Part 2, real input: $it"); /* check(it == 2) */ }
    }

    private fun part1(input: List<String>): Long {
        val mb: MutableList<MutableList<Char>> = input.mapTo(mutableListOf()) { it.toMutableList() }

        reduceAllSingleTraces(mb)

        return calculateCost(mb)
    }

    private fun reduceAllSingleTraces(
        mb: MutableList<MutableList<Char>>
    ) {
        var changed = true
        while (changed) {
            changed = reduceTraces(mb)
        }
    }

    private fun reduceTraces(
        mb: MutableList<MutableList<Char>>
    ): Boolean {
        var changed = false
        for ([y, row] in mb.withIndex()) {
            for ([x, ch] in row.withIndex()) {
                if (ch != '.') continue
                val new = detectPipe(
                    top = if (y > 0) mb[y - 1][x] else '#',
                    right = if (x < row.lastIndex) mb[y][x + 1] else '#',
                    bottom = if (y < mb.lastIndex) mb[y + 1][x] else '#',
                    left = if (x > 0) mb[y][x - 1] else '#'
                )
                if (new != ch) {
                    mb[y][x] = new
                    changed = true
                }
            }
        }

        return changed
    }

    private fun detectPipe(
        top: Char,
        right: Char,
        bottom: Char,
        left: Char,
    ): Char {
        val pipes = getPossibleTraces(top, right, bottom, left)
        if (pipes.isEmpty()) {
            throw ImpossibleCombination()
        }
        return if (pipes.size == 1) {
            pipes.first()
        } else {
            '.'
        }
    }

    private fun getPossibleTraces(
        top: Char,
        right: Char,
        bottom: Char,
        left: Char,
    ): Set<Char> {
        val pipes = knownPipes.toMutableSet()
        when (top) {
            '.' -> Unit
            '|', 'F', '7' -> pipes -= setOf('-', 'F', '7')
            else -> pipes -= setOf('|', 'L', 'J')
        }
        when (right) {
            '.' -> Unit
            '-', '7', 'J' -> pipes -= setOf('|', '7', 'J')
            else -> pipes -= setOf('-', 'F', 'L')
        }
        when (bottom) {
            '.' -> Unit
            '|', 'L', 'J' -> pipes -= setOf('-', 'L', 'J')
            else -> pipes -= setOf('|', 'F', '7')
        }
        when (left) {
            '.' -> Unit
            '-', 'F', 'L' -> pipes -= setOf('|', 'F', 'L')
            else -> pipes -= setOf('-', '7', 'J')
        }
        return pipes
    }


    private fun part2(input: List<String>): Long {
        val mb: MutableList<MutableList<Char>> = input.mapTo(mutableListOf()) { it.toMutableList() }

        reduceAllSingleTraces(mb)

        val closedLoop = tryFindLoop(mb, null) ?: error("Not found")

        return calculateCost(closedLoop)
    }

    private fun tryFindLoop(
        mb: List<List<Char>>,
        override: Triple<Int, Int, Char>?
    ): List<List<Char>>? {
        //println("Trying $override")
        val newMb = mb.mapTo(mutableListOf()) { it.toMutableList() }.apply {
            if (override != null) {
                this[override.first][override.second] = override.third
            }
        }

        try {
            reduceAllSingleTraces(newMb)
        } catch (_: ImpossibleCombination) {
            return null
        }

        val variants: Map<Pair<Int, Int>, Set<Char>> = newMb.getPossiblePipes()
        if (variants.isEmpty()) {
            if (isSingleGiantLoop(newMb)) {
                printPipe(newMb)
                return newMb
            }
        }
        return variants.entries.sortedByDescending {
            getPositioFactor(y = it.key.first, x = it.key.second)
        }.firstNotNullOfOrNull { [coords, overrides] ->
            overrides
                .sortedBy { it.cost }
                .firstNotNullOfOrNull { override ->
                    tryFindLoop(
                        mb = newMb,
                        override = Triple(coords.first, coords.second, override)
                    )
                }
        }
    }

    private fun List<List<Char>>.getPossiblePipes(): Map<Pair<Int, Int>, Set<Char>> {
        val result: MutableMap<Pair<Int, Int>, Set<Char>> = mutableMapOf()

        val mb = this

        this.forEachIndexed { y, row ->
            row.forEachIndexed { x, ch ->
                if (ch == '.') {
                    val pipes = getPossibleTraces(
                        top = if (y > 0) mb[y - 1][x] else '#',
                        right = if (x < row.lastIndex) mb[y][x + 1] else '#',
                        bottom = if (y < mb.lastIndex) mb[y + 1][x] else '#',
                        left = if (x > 0) mb[y][x - 1] else '#'
                    )
                    result[y to x] = pipes
                }
            }
        }
        return result
    }

    private fun isSingleGiantLoop(
        mb: List<List<Char>>,
    ): Boolean {
        val pipes = mutableSetOf<Pair<Int, Int>>()
        mb.forEachIndexed { y, row ->
            row.forEachIndexed { x, ch ->
                if (knownPipes.contains(ch)) {
                    pipes += y to x
                }
            }
        }
        val first = pipes.first()
        pipes.remove(first)
        var current = first
        do {
            val [y, x] = current
            val new = when (mb[current.first][current.second]) {
                '|' -> {
                    val bottom = y + 1 to x
                    if (bottom in pipes) {
                        bottom
                    } else {
                        y - 1 to x
                    }
                }

                '-' -> {
                    val right = y to x + 1
                    if (right in pipes) {
                        right
                    } else {
                        y to x - 1
                    }
                }

                'F' -> {
                    val right = y to x + 1
                    if (right in pipes) {
                        right
                    } else {
                        y + 1 to x
                    }
                }

                '7' -> {
                    val bottom = y + 1 to x
                    if (bottom in pipes) {
                        bottom
                    } else {
                        y to x - 1
                    }
                }

                'L' -> {
                    val right = y to x + 1
                    if (right in pipes) {
                        right
                    } else {
                        y - 1 to x
                    }
                }

                'J' -> {
                    val left = y to x - 1
                    if (left in pipes) {
                        left
                    } else {
                        y - 1 to x
                    }
                }

                else -> error("Not a pipe")
            }
            if (!pipes.contains(new)) {
                return new == first && pipes.isEmpty()
            } else {
                pipes.remove(new)
                current = new
            }
        } while (true)
    }

    private fun calculateCost(mb: List<List<Char>>): Long {
        var total = 0L
        mb.forEachIndexed { y, row ->
            row.forEachIndexed { x, ch ->
                if (knownPipes.contains(ch)) {
                    total += getCost(y, x, ch)
                }
            }
        }
        return total
    }

    private fun printPipe(map: List<List<Char>>) {
        println("Map:")
        map.forEach { println(it.joinToString("")) }
    }

    private fun getCost(y: Int, x: Int, pipe: Char): Int = pipe.cost * getPositioFactor(y, x)
    private fun getPositioFactor(y: Int, x: Int): Int = 1 + y + 1000 * x

    private val List<String>.width: Int get() = this[0].length
    private val List<String>.height: Int get() = this.size
    private val Char.cost: Int
        get() = when (this) {
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> error("Unsupported char $this")
        }
    private val knownPipes = setOf('|', '-', 'F', '7', 'L', 'J')

    private class ImpossibleCombination : IllegalStateException()
}
