import kotlin.collections.filterTo
import kotlin.collections.isNotEmpty
import kotlin.math.pow

fun main() = Day12.main()

object Day12 {
    fun main() {
        val testInput = readString("Day12_test")
        val input = readString("Day12")

        part1(testInput).also { println("Part 1, test input: $it"); check(it == 19_472_200L) }
        part1(input).also { println("Part 1, real input: $it"); /* check(it == 2) */ }

        part2(testInput).also { println("Part 2, test input: $it"); /* check(it == 2) */ }
        part2(input).also { println("Part 2, real input: $it"); /* check(it == 2) */ }
    }

    private fun part1(input: String): Long {
        val rooms = parseRooms(input)
        println("rooms: ${rooms.size} ${rooms.rooms}")

        val inputs = rooms.inputs.toList()

        println("inputs size: ${inputs.size}")
        return rooms.inputs.minOf { input ->
            getMinPath(rooms, input).also {
                if (it != Long.MAX_VALUE) {
                    println("min path for $input: $it")
                }
            }
        }
    }

    private class DqItem(
        val steps: Long,
        val pos: Pos,
        val path: Set<Pos>,
    )

    private fun getMinPath(
        rooms: Rooms,
        from: Pos,
    ): Long {
        var minDistance = Long.MAX_VALUE
        val dq: ArrayDeque<DqItem> = ArrayDeque()

        dq.addLast(
            DqItem(
                steps = 0,
                pos = from,
                path = setOf(from)
            )
        )

        while (dq.isNotEmpty()) {
            val dqItem = dq.removeLast()

            // println("pos: ${dqItem.pos}, cost: ${dqItem.steps}, path: ${dqItem.path}")

            if (rooms.isOutGate(dqItem.pos)) {
                minDistance = minOf(minDistance, dqItem.steps)
                break
            }

            if (dqItem.steps >= minDistance) {
                continue
            }

            val next: List<Pair<Pos, Long>> = rooms
                .getAdj(dqItem.pos)
                // .sortedBy { it.first.x }
                .sortedByDescending { it.second }
                .filterTo(mutableListOf()) { it.first !in dqItem.path }

            next.forEach { [next, cost] ->
                dq.addLast(
                    DqItem(
                        steps = dqItem.steps + cost,
                        pos = next,
                        path = dqItem.path + next
                    )
                )
            }
        }

        return minDistance
    }

    private fun part2(input: String): Long {
        TODO()
    }

    private class Rooms(
        val rooms: Map<Char, Room>,
        val size: Int,
    ) {
        val totalSize: Long = size.toDouble().pow(10).toLong()

        private val center = (size - 1) / 2L

        val inputs: Sequence<Pos> = sequence {
            val y = (size - 1) / 2
            for (top in 0 ..< totalSize step size.toLong()) {
                yield(top + y)
            }
        }.map { Pos(y = it, x = 0) }

        fun isOutGate(pos: Pos): Boolean = pos.x == totalSize - 1 && pos.y % size == center

        fun getAdj(
            from: Pos
        ): List<Pair<Pos, Long>> {
            val [roomName, currentGate] = getRoomGate(from)
            val room = rooms[roomName]!!

            val adj = mutableListOf<Pair<Pos, Long>>()
            for (gate in Gate.entries) {
                if (gate == currentGate) continue
                val steps = room.getSteps(currentGate, gate)
                if (steps != Long.MAX_VALUE) {
                    adj += room.gate(gate).toGlobalPos(from) to steps
                }
            }
            when (currentGate) {
                Gate.IN -> if (from.x != 0L) {
                    adj += Pos(y = from.y, x = from.x - 1) to 1
                }
                Gate.UP -> if (from.y != 0L) {
                    adj += Pos(y = from.y - 1, x = from.x) to 1
                }
                Gate.OUT -> if (from.x < totalSize - 1) {
                    adj += Pos(y = from.y, x = from.x + 1) to 1
                }
                Gate.DOWN -> if (from.y < totalSize - 1) {
                    adj += Pos(y = from.y + 1, x = from.x) to 1
                }
            }
            return adj
        }

        private fun getRoomGate(pos: Pos): Pair<Char, Gate> {
            val roomName = getRoom(pos)
            val room = rooms[roomName]!!

            val localPos = Pos(y = pos.y % size, x = pos.x % size)
            val gate = Gate.entries.firstOrNull { room.gate(it) == localPos } ?: run {
                error("$localPos is not a gate pos")
            }

            return roomName to gate
        }

        private fun Pos.toGlobalPos(
            srcPos: Pos,
        ): Pos {
            require(this.x < size && this.y < size)
            val roomTopLeftX = srcPos.x - srcPos.x % size
            val roomTopLeftY = srcPos.y - srcPos.y % size
            return Pos(
                x = roomTopLeftX + this.x,
                y = roomTopLeftY + this.y,
            )
        }

        private fun getRoom(
            pos: Pos,
            level: Int = 8
        ): Char {
            val up = Pos(
                x = pos.x / size,
                y = pos.y / size,
            )

            return if (level == 1) {
                rooms['T']!!.recursive[up]!!
            } else {
                val roomUpName = getRoom(up, level - 1)
                val roomUp = requireNotNull(rooms[roomUpName]) { "Room $roomUpName not found" }
                val p = size.toDouble().pow(level).toLong()
                val current = Pos(
                    x = pos.x / p,
                    y = pos.y / p
                )

                requireNotNull(roomUp.recursive[current]) {
                    "Room at $up not found"
                }
            }
        }
    }

    private fun parseRooms(input: String): Rooms {
        val rooms = mutableMapOf<Char, Room>()
        for (block in input.split("\n\n\n")) {
            val [header, recursiveBlock, mundaneBlock] = block.split("\n\n")
            val name = header.substringAfter("Room \"").substringBefore("\"").first()
            val size = recursiveBlock.split("\n").size
            val recursive = recursiveBlock.split("\n").flatMapIndexed { y, str ->
                str.mapIndexed { x, ch -> Pos(y.toLong(), x.toLong()) to ch }
            }.toMap()
            val mundane = mundaneBlock.split("\n")
                .flatMapIndexed { y, str ->
                    str.mapIndexedNotNull { x, ch ->
                        if (ch == '.') {
                            Pos(y.toLong(), x.toLong())
                        } else {
                            null
                        }
                    }
                }
                .toSet()
            rooms[name] = Room(
                name = name,
                recursive = recursive,
                size = size,
                mundane = mundane,
            )
        }
        val size = rooms.values.first().size
        require(rooms.values.all { it.size == size })
        return Rooms(
            rooms = rooms,
            size = size,
        )
    }

    private data class Room(
        val name: Char,
        val recursive: Map<Pos, Char>,
        val mundane: Set<Pos>,
        val size: Int,
    ) {
        private val costs: MutableMap<Pair<Gate, Gate>, Long> = mutableMapOf()

        init {
            val ins = (0L..<size).map { Pos(y = it, x = 0) }.filter { it in mundane }
            require(ins.single() == gate(Gate.IN)) { "Input gate should be only one. ins: $ins" }

            val outs = (0L..<size).map { Pos(y = it, x = size - 1L) }.filter { it in mundane }
            require(outs.single() == gate(Gate.OUT)) { "Output gate should be only one" }

            val ups = (0L..<size).map { Pos(y = 0, x = it) }.filter { it in mundane }
            require(ups.single() == gate(Gate.UP)) { "Up gate should be only one" }

            val downs = (0L..<size).map { Pos(y = size - 1L, x = it) }.filter { it in mundane }
            require(downs.single() == gate(Gate.DOWN)) { "Up gate should be only one" }

            getSteps(Gate.IN, Gate.UP)
            getSteps(Gate.IN, Gate.OUT)
            getSteps(Gate.IN, Gate.DOWN)
            getSteps(Gate.UP, Gate.OUT)
            getSteps(Gate.UP, Gate.DOWN)
            getSteps(Gate.DOWN, Gate.OUT)
            // println("costs: $costs")
        }

        fun getSteps(from: Gate, to: Gate): Long {
            require(from != to)
            costs[to to from]?.let { return it }
            return costs.getOrPut(from to to) { calculateMinCost(from, to) }
        }
    }

    private fun Room.calculateMinCost(from: Gate, to: Gate): Long {
        return getMinSteps(gate(from), gate(to), emptySet())
    }

    private fun Room.getMinSteps(cur: Pos, dst: Pos, path: Set<Pos>): Long {
        if (cur == dst) {
            return path.size.toLong()
        }

        val next = listOf(
            Pos(x = cur.x + 1, y = cur.y),
            Pos(x = cur.x, y = cur.y + 1),
            Pos(x = cur.x - 1, y = cur.y),
            Pos(x = cur.x, y = cur.y - 1),
        ).filter { it !in path && it in this.mundane }

        if (next.isEmpty()) {
            return Long.MAX_VALUE
        }

        val newPath = path + cur

        return next.minOf { getMinSteps(it, dst, newPath) }
    }


    private fun Room.gate(gate: Gate): Pos = when (gate) {
        Gate.IN -> Pos(y = (size - 1) / 2L, x = 0)
        Gate.OUT -> Pos(y = (size - 1) / 2L, x = size - 1L)
        Gate.UP -> Pos(y = 0, x = (size - 1) / 2L)
        Gate.DOWN -> Pos(y = size - 1L, x = (size - 1) / 2L)
    }

    private data class Pos(val y: Long, val x: Long)

    private enum class Gate { IN, UP, OUT, DOWN }

    private val SORT: Map<Gate, Int> = listOf(Gate.OUT, Gate.DOWN, Gate.UP, Gate.IN)
        .withIndex()
        .associate { (val index, val value) -> value to index }
}
