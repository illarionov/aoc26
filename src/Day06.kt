import Day06.Order.*
import kotlin.collections.getOrPut

fun main() = Day06.main()

object Day06 {
    fun main() {
        val testInput = readInput("Day06_test")
        val input = readInput("Day06")

        part1(testInput).also { println("Part 1, test input: $it"); check(it == 6) }
        part1(input).also { println("Part 1, real input: $it"); /* check(it == 2) */ }

        //part2(testInput).also { println("Part 2, test input: $it"); /* check(it == 2) */ }
        part2(input).also { println("Part 2, real input: $it"); /* check(it == 2) */ }
    }

    private fun part1(input: List<String>): Int {
        val wiresOrig: Map<Int, Set<Int>> = input.read()
        println("wires: ${wiresOrig.entries.sortedBy { it.value.size }}")

        val wires = wiresOrig.mapValues { it.value.toMutableSet() }.toMutableMap()

        while (wires.size > 1) {
            trimLayer(wires)
        }

        return wires.keys.first()
    }

    private fun trimLayer(wires: MutableMap<Int, MutableSet<Int>>) {
        val corner = wires.entries.minBy { it.value.size }.key
        require(wires[corner]!!.size == 2)
        val layer = mutableSetOf<Int>()

        var cur = wires[corner]!!.toList().first()
        layer += corner
        layer += cur
        while (cur != corner) {
            val next = wires[cur]!!.firstOrNull { subId ->
                (subId !in layer) && (wires[subId]!!.size <= 3)
            }
            if (next != null) {
                layer += next
                cur = next
            } else {
                break
            }
        }

        println("layer: $layer")
        for (rm in layer) {
            for (item in wires[rm] ?: emptyList()) {
                wires[item]?.remove(rm)
            }
            wires.remove(rm)
        }
    }

    private fun List<String>.read(): Map<Int, Set<Int>> {
        val result = mutableMapOf<Int, MutableSet<Int>>()
        this.forEach { str ->
            val src = str.substringBefore("-").toInt()
            val dsts = str.substringAfter("-").split(",").map { it.toInt() }
            for (d in dsts) {
                result.getOrPut(src) { mutableSetOf() } += d
                result.getOrPut(d) { mutableSetOf() } += src
            }
        }
        return result
    }

    private fun part2(input: List<String>): Int {
        val wires: MutableMap<Int, MutableSet<Int>> = input.read().mapValues { it.value.toMutableSet() }.toMutableMap()
        val wiresNew: MutableMap<Int, MutableMap<Order, Int>> = mutableMapOf()

        val corners = wires.entries.filter { it.value.size == 2 }
        var corner: Int = corners[3].key
        var direction = MAIN_PLUS

        while (wires.size > 1) {
            require(wires[corner]!!.size == 2)

            var cur = corner
            val layer: MutableSet<Int> = mutableSetOf(cur)

            // Link outer layer
            while (true) {
                val adj = wires[cur]!!.toMutableSet()
                val inner = adj.firstOrNull { subId ->
                    wires[subId]!!.size == 4
                }
                if (inner != null) {
                    adj -= inner
                }
                check(adj.size == 2)
                adj -= layer
                val next = when (adj.size) {
                    0 -> null
                    1 -> adj.first()
                    2 -> {
                        if (wiresNew.containsKey(cur)) {
                            val up = wiresNew[cur]!![direction.outer]
                            val nextUp = wiresNew[up]!![direction]
                            adj.first { wiresNew[it]!![direction.outer] == nextUp }
                        } else {
                            adj.first() // XXX no outer
                        }
                    }
                    else -> error("More than 2 unlinked sides")
                }

                if (inner != null) {
                    wiresNew.getOrPut(cur) { mutableMapOf() }[direction.inner] = inner
                    wiresNew.getOrPut(inner) { mutableMapOf() }[direction.inner.reverse] = cur
                }

                if (next != null) {
                    wiresNew.getOrPut(cur) { mutableMapOf() }[direction] = next
                    wiresNew.getOrPut(next) { mutableMapOf() }[direction.reverse] = cur
                    layer += next

                    cur = next
                    if (wires[cur]!!.size == 2) {
                        direction = direction.next
                    }
                } else {
                    wiresNew.getOrPut(corner) { mutableMapOf() }[direction.reverse] = cur
                    wiresNew.getOrPut(cur) { mutableMapOf() }[direction] = corner
                    break
                }
            }

            trimLayer(wires)

            // Gues next layer corner and direction
            val right = wiresNew[corner]!![MAIN_PLUS]
            val newCorner = wiresNew[right]!![CROSS_PLUS]!!

            val bottom = wiresNew[corner]!![CROSS_PLUS]!!
            val newCorner2 = wiresNew[bottom]!![MAIN_PLUS]!!
            check(newCorner == newCorner2)

            corner = newCorner
            direction = MAIN_PLUS
        }

        val center = wires.entries.single().key
        check(wiresNew[center]!!.size == 4)

        println("New wires: $wiresNew")

        for (id in listOf(1,2,3,2026)) {
            Order.entries.forEach { println("$id $it: ${wiresNew.distance(id, it)}") }
            println("")
        }

        // CROSS_MINUS,MAIN_PLUS
        // 46,37


        return input.size
    }

    private enum class Order { MAIN_PLUS, MAIN_MINUS, CROSS_PLUS, CROSS_MINUS }

    private fun Map<Int, Map<Order, Int>>.distance(from: Int, to: Order): Int {
        var cur = from
        var distance = 0
        while (true) {
            val next = this[cur]!![to] ?: break
            distance += 1
            cur = next
        }
        return distance
    }

    private val Order.reverse: Order get() = when (this){
        MAIN_PLUS -> MAIN_MINUS
        MAIN_MINUS -> MAIN_PLUS
        CROSS_PLUS -> CROSS_MINUS
        CROSS_MINUS -> CROSS_PLUS
    }

    private val Order.next: Order get() = when (this) {
        MAIN_PLUS -> CROSS_PLUS
        CROSS_PLUS -> MAIN_MINUS
        MAIN_MINUS -> CROSS_MINUS
        CROSS_MINUS -> MAIN_PLUS
    }

    private val Order.inner: Order get() = when (this) {
        MAIN_PLUS -> CROSS_PLUS
        CROSS_PLUS -> MAIN_MINUS
        MAIN_MINUS -> CROSS_MINUS
        CROSS_MINUS -> MAIN_PLUS
    }

    private val Order.outer: Order get() = when (this) {
        MAIN_PLUS -> CROSS_MINUS
        CROSS_PLUS -> MAIN_PLUS
        MAIN_MINUS -> CROSS_PLUS
        CROSS_MINUS -> MAIN_MINUS
    }
}
