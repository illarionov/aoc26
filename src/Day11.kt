import java.util.LinkedList

fun main() = Day11.main()

object Day11 {
    fun main() {
        val testInput = readInput("Day11_test")
        val input = readInput("Day11")

        part1(testInput).also { println("Part 1, test input: $it"); check(it == 3545L) }
        part1(input).also { println("Part 1, real input: $it"); check(it == 70726476L) }

        part2(testInput).also { println("Part 2, test input: $it"); check(it == 40L) }
        part2(input).also { println("Part 2, real input: $it"); check(it == 225739115348332L) }
    }

    private val ADD_R = Regex("""acc = acc \+ ([+-]?\d+)( if acc ([<>]) ([+-]?\d+))?""")
    private val SUB_R = Regex("""acc = ([+-]?\d+) - acc( if acc ([<>]) ([+-]?\d+))?""")

    private fun part1(input: List<String>): Long {
        return calc(input)
    }

    private fun calc(
        input: List<String>,
        start: Long = 2026L
    ): Long {
        var acc = start
        for (s in input) {
            val r = ADD_R.matchEntire(s)?.groupValues
            if (r != null) {
                if (r[2].isNotEmpty()) {
                    val cond = r[3]
                    val n = r[4].toLong()
                    when (cond) {
                        "<" -> if (acc >= n) continue
                        ">" -> if (acc <= n) continue
                        else -> error("UNparsable condition")
                    }
                }
                acc += r[1].toLong()
            } else {
                val r = SUB_R.matchEntire(s)?.groupValues
                require(r != null) { "Unparsable string `$s`" }
                if (r[2].isNotEmpty()) {
                    val cond = r[3]
                    val n = r[4].toLong()
                    when (cond) {
                        "<" -> if (acc >= n) continue
                        ">" -> if (acc <= n) continue
                        else -> error("Unparsable condition")
                    }
                }
                acc = r[1].toLong() - acc
            }
        }
        return acc
    }

    private fun part2(input: List<String>): Long {
        return get2026SrcRanges(input).elements
    }

    private tailrec fun get2026SrcRanges(
        input: List<String>,
        instrIndex: Int = input.lastIndex,
        dsts: RangeSet = RangeSet(2026),
    ): RangeSet {
        if (dsts.isEmpty()) {
            return RangeSet()
        }
        if (instrIndex < 0) {
            return dsts
        }

        val instrString = input[instrIndex]
        // println("Аfter `$instrString` allowed dsts: $dsts")

        val r = ADD_R.matchEntire(instrString)?.groupValues
        if (r != null) {
            val diff = r[1].toLong()
            val fromSrcs: RangeSet

            if (r[2].isNotEmpty()) {
                val cond = r[3]
                val n = r[4].toLong()
                when (cond) {
                    "<" -> {
                        val withCond = dsts.ranges
                            .map { it.start - diff..it.endInclusive - diff }
                            .map { it.valuesLessThan(n) }
                        val withoutCond = dsts.ranges.map { it.valulesGreaterOrEqual(n) }
                        fromSrcs = RangeSet().apply {
                            addAll(withCond)
                            addAll(withoutCond)
                        }
                    }

                    ">" -> {
                        val match = dsts.ranges
                            .map { it.start - diff..it.endInclusive - diff }
                            .map { it.valulesGreaterThan(n) }
                        val notMatch = dsts.ranges.map { it.valuesLessOrEqual(n) }
                        fromSrcs = RangeSet().apply {
                            addAll(match)
                            addAll(notMatch)
                        }
                    }

                    else -> error("Unparsable condition")
                }
            } else {
                val fromSrcsRanges = dsts.ranges.map { it.start - diff..it.endInclusive - diff }
                fromSrcs = RangeSet(fromSrcsRanges)
            }

            return get2026SrcRanges(
                input = input,
                instrIndex = instrIndex - 1,
                dsts = fromSrcs
            )
        } else {
            val r = SUB_R.matchEntire(instrString)?.groupValues
            require(r != null) { "Unparsable string `$instrString`" }
            val diff = r[1].toLong()
            val fromSrcs: RangeSet

            if (r[2].isNotEmpty()) {
                val cond = r[3]
                val n = r[4].toLong()
                when (cond) {
                    "<" -> {
                        val match = dsts.ranges
                            .map { diff - it.endInclusive..diff - it.start }
                            .map { it.valuesLessThan(n) }
                        val notMatch = dsts.ranges.map { it.valulesGreaterOrEqual(n) }
                        fromSrcs = RangeSet().apply {
                            addAll(match)
                            addAll(notMatch)
                        }
                    }

                    ">" -> {
                        val match = dsts.ranges
                            .map { diff - it.endInclusive..diff - it.start }
                            .map { it.valulesGreaterThan(n) }
                        val notMatch = dsts.ranges.map { it.valuesLessOrEqual(n) }
                        fromSrcs = RangeSet().apply {
                            addAll(match)
                            addAll(notMatch)
                        }
                    }

                    else -> error("Unparsable condition")
                }
            } else {
                val fromSrcsRanges = dsts.ranges.map { diff - it.endInclusive..diff - it.start }
                fromSrcs = RangeSet(fromSrcsRanges)
            }

            return get2026SrcRanges(
                input = input,
                instrIndex = instrIndex - 1,
                dsts = fromSrcs
            )
        }
    }
}

private fun ClosedRange<Long>.valuesLessThan(n: Long): ClosedRange<Long> {
    return if (start >= n) {
        LongRange.EMPTY
    } else {
        start..endInclusive.coerceAtMost(n - 1)
    }
}

private fun ClosedRange<Long>.valuesLessOrEqual(n: Long): ClosedRange<Long> {
    return if (start > n) {
        LongRange.EMPTY
    } else {
        start..endInclusive.coerceAtMost(n)
    }
}

private fun ClosedRange<Long>.valulesGreaterThan(n: Long): ClosedRange<Long> {
    return if (endInclusive <= n) {
        LongRange.EMPTY
    } else {
        start.coerceAtLeast(n + 1)..endInclusive
    }
}

private fun ClosedRange<Long>.valulesGreaterOrEqual(n: Long): ClosedRange<Long> {
    return if (endInclusive < n) {
        LongRange.EMPTY
    } else {
        start.coerceAtLeast(n)..endInclusive
    }
}

private class RangeSet() : MutableSet<ClosedRange<Long>> {
    val ranges = LinkedList<ClosedRange<Long>>()

    constructor(element: Long) : this() {
        ranges += element..element
    }

    constructor(src: List<ClosedRange<Long>>) : this() {
        ranges += src
    }

    override fun iterator(): MutableIterator<ClosedRange<Long>> {
        TODO("Not yet implemented")
    }

    override fun add(element: ClosedRange<Long>): Boolean {
        if (element.isEmpty()) {
            return false
        }

        var new = element
        var addIndex = -1

        val iterator = ranges.iterator()
        while (iterator.hasNext()) {
            val existing = iterator.next()
            addIndex++

            if (new.endInclusive < existing.start - 1) {
                ranges.add(addIndex, new)
                return true
            }

            if (new.start < existing.start) {
                if (new.endInclusive < existing.endInclusive)
                    new = new.start..existing.endInclusive
                iterator.remove()
                addIndex--
                continue
            }

            if (new.endInclusive <= existing.endInclusive)
                return false
            if (new.start <= existing.endInclusive + 1) {
                new = existing.start..new.endInclusive
                iterator.remove()
                addIndex--
            }
        }

        ranges.add(new)
        return true
    }

    override fun remove(element: ClosedRange<Long>): Boolean {
        TODO("Not yet implemented")
    }

    override fun addAll(elements: Collection<ClosedRange<Long>>): Boolean {
        return elements.map { add(it) }.any()
    }

    override fun removeAll(elements: Collection<ClosedRange<Long>>): Boolean {
        TODO("Not yet implemented")
    }

    override fun retainAll(elements: Collection<ClosedRange<Long>>): Boolean {
        TODO("Not yet implemented")
    }

    override fun clear() {
        ranges.clear()
    }

    override val size: Int
        get() = ranges.size

    val elements: Long
        get() = ranges.sumOf { it.endInclusive - it.start + 1 }

    override fun isEmpty(): Boolean {
        return ranges.isEmpty()
    }

    override fun contains(element: ClosedRange<Long>): Boolean {
        for (range in ranges)
            if (element.start >= range.start && element.endInclusive <= range.endInclusive)
                return true

        return false
    }

    override fun containsAll(elements: Collection<ClosedRange<Long>>): Boolean {
        return elements.all { contains(it) }
    }

    override fun toString(): String {
        return "RangeSet(ranges=$ranges)"
    }
}