import kotlin.math.pow

fun main() = Day05.main()

object Day05 {
    fun main() {
        val input = setOf<Op>(
            // redcated
        )
        val testInput = setOf(
            Op.Num(9),
            Op.Mul(9),
            Op.Div(2),
            Op.Chg(1, 9),
            Op.Oct,
            Op.Bksp,
        )

        part1(testInput.toList()).also { println("Part 1, test input: $it"); check(it == 4268) }
        part1(input.toList()).also { println("Part 1, real input: $it"); /* check(it == 2) */ }

        part2(testInput.toList()).also { println("Part 2, test input: $it"); check(it == 35332647) }
        part2(input.toList()).also { println("Part 2, real input: $it"); check(it == 43594368) }
    }

    private fun part1(input: List<Op>): Int {
        val pow = input.size + 1

        val nums =  (0 until pow.toDouble().pow(3).toInt()).mapTo(mutableSetOf()) { n ->
            var p = n
            var onScreen = 0
            while (p > 0) {
                onScreen = onScreen.apply(p % pow, input)
                p /= pow
            }
            onScreen
        }
        return nums.sum()
    }

    private fun part2(ops: List<Op>): Int {
        val reachable: MutableSet<Pair<Op, Int>> = mutableSetOf()
        val q = ArrayDeque<Pair<Int, Int>>()
        ops.forEachIndexed { index, op -> q.add(index to 0 ) }

        while (q.isNotEmpty()) {
            val [opIdx, onScreen] = q.last()
            val onScreenNew = onScreen.apply(ops[opIdx])
            if (onScreenNew > 9999) {
                q.removeLast()
                continue
            } else if (reachable.contains(ops[opIdx] to onScreenNew)) {
                q.removeLast()
                continue
            }

            reachable += ops[opIdx] to onScreenNew
            ops.forEachIndexed { index, op ->
                q.add(index to onScreenNew )
            }
        }

        return reachable.map { it.second }.toSet().sum()
    }

    private fun Int.apply(no: Int, input: List<Op>): Int {
        if (no == 0) {
            return this
        }
        return apply(input[no - 1])
    }

    private fun Int.apply(op: Op): Int = when (op) {
        Op.Bksp -> this / 10
        is Op.Chg -> this.toString().replace(op.from.toString(), op.to.toString()).toInt()
        is Op.Div -> this / op.divs
        is Op.Mul -> this * op.mul
        is Op.Num -> 10 * this + op.digit
        Op.Oct -> this.toString(8).toInt()
    }

    sealed interface Op {
        data class Num(val digit: Int): Op { override fun toString(): String { return "[$digit]" } }
        data class Mul(val mul: Int): Op { override fun toString(): String { return "[*$mul]" } }
        data class Div(val divs: Int): Op { override fun toString(): String { return "[/$divs]" } }
        data class Chg(val from: Int, val to: Int): Op { override fun toString(): String { return "[$from -> $to]" } }
        data object Oct: Op { override fun toString(): String { return "[oct]" } }
        data object Bksp: Op { override fun toString(): String { return "[bksp]" } }
    }
}
