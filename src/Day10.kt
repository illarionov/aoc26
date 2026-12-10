fun main() = Day10.main()

object Day10 {
    fun main() {
        val testInput = readInputLine("Day10_test")
        val input = readInputLine("Day10")

//        part1(testInput).also { println("Part 1, test input: $it"); check(it == 48384L) }
//        part1(input).also { println("Part 1, real input: $it"); check(it == 35693199360) }

        part2(testInput).also { println("Part 2, test input: $it"); check(it == 21L * 16 * 34) }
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

    private fun part2(input: String): Long {
        val regions = input.split("\n\n")
        return regions.mapIndexed { index, field ->
            calculateMinMovesBroadcast(index, field.lines())
        }.fold(1L) { acc, i -> acc * i }
    }

    private fun calculateMinMovesBroadcast(no: Int, field: List<String>): Long {
        val robots = mutableSetOf<XY>()
        field.forEachIndexed { y, row ->
            row.forEachIndexed { x, ch ->
                if (ch == '@') robots += XY(x, y)
            }
        }
        return calculateMinMovesBroadcast(field, robots.toList()).toLong().also {
            println("Found min instructions for field $no: $it")
        }
    }

    private fun calculateMinMovesBroadcast(
        field: List<String>,
        robotsStart: List<XY>,
    ): Int {
        var min = Int.MAX_VALUE
        val dq = ArrayDeque<State>()
        dq.addLast(State(robotsStart, List(robotsStart.size) { mutableSetOf() }, emptyList()))
        while (dq.isNotEmpty()) {
            val state = dq.last()

            // println("Checking $state")

            if (state.isEnd(field)) {
                min = minOf(min, state.instrs.size)
                dq.removeLast()
                println("Found min $min with instrs: ${state.instrs}")
                continue
            }
            if (state.instrs.size >= min) {
                dq.removeLast()
                continue
            }

            dq.removeLast()
            for (next in state.getPossibleMoves(field)) {
                val newState = state.move(field, next)
                dq.addLast(newState)
            }
        }

        check(min != Int.MAX_VALUE) { "shelter not found" }

        return min
    }

    private fun State.getPossibleMoves(field: List<String>): List<Instr> {
        return Instr.entries.filter { move ->
            robots.indices.any { robotNo -> robotCanMove(field, robotNo, move) }
                    && !isVisited(field, move)
        }
    }

    private fun State.isVisited(
        field: List<String>,
        instr: Instr,
    ): Boolean {
        val newRobots: List<XY> = robots.map { field.moveRobotSafe(it, instr) }
        return newRobots.indices.all { newRobots[it] in paths[it] }
    }

    private fun State.robotCanMove(
        field: List<String>,
        robotNo: Int,
        instr: Instr,
    ): Boolean {
        val h = field.size
        val w = field[0].length

        val pos = robots[robotNo]
        val newPos = pos.move(instr)

        return newPos.x in 0..<w && newPos.y in 0..<h && (field[newPos] == '.' || field[newPos] == 'S' || field[newPos] == '@')
    }

    private data class State(
        val robots: List<XY>,
        val paths: List<Set<XY>>,
        val instrs: List<Instr>,
    )

    private fun State.isEnd(field: List<String>) = robots.all { field[it] == 'S' }

    private fun State.move(
        field: List<String>,
        instr: Instr
    ): State {
        val newRobots = robots.map { field.moveRobotSafe(it, instr) }
        val newPaths = paths.mapIndexed { robotNo, paths -> paths + robots[robotNo] }
        return State(
            robots = newRobots,
            paths = newPaths,
            instrs = instrs + instr
        )
    }

    private operator fun List<String>.get(xy: XY): Char = this[xy.y][xy.x]

    private data class XY(val x: Int, val y: Int) {
        override fun toString(): String {
            return "[$y,$x]"
        }
    }

    private fun XY.move(instr: Instr): XY = when (instr) {
        Instr.U -> XY(x = this.x, y = this.y - 1)
        Instr.L -> XY(x = this.x - 1, y = this.y)
        Instr.R -> XY(x = this.x + 1, y = this.y)
        Instr.D -> XY(x = this.x, y = this.y + 1)
    }

    private fun List<String>.moveRobotSafe(pos: XY, instr: Instr): XY {
        val h = this.size
        val w = this[0].length

        (val x, val y) = pos.move(instr)
        val coerced = XY(
            x = x.coerceIn(0, w - 1),
            y = y.coerceIn(0, h - 1),
        )
        return when (this[coerced]) {
            '.', 'S', '@' -> coerced
            else -> pos
        }
    }

    private enum class Instr { U, L, R, D }
}
