fun main() = Day08.main()

object Day08 {
    fun main() {
        val testInput = readInput("Day08_test")
        val input = readInput("Day08")

        part2("abcde", 60, 8).also { println("Part 1, test input: $it"); check(it == "dceacbed") }
        part2("ndsmjrhf", 1489, 16).also { println("Part 1, real input: $it"); check(it == "hrjmnmnfhrjdsnfm") }

        part2("abcde", 60 + 100_000_000_000_000, 8).also { println("Part 2, test input: $it"); check(it == "edebcaac") }
        part2("ndsmjrhf", 1489 + 100000000000000, 16).also { println("Part 2, real input: $it"); check(it == "dsnfjrhjdsnfhrmj") }
    }

    private fun part1(
        seed: String,
        pwStart: Int,
        pwLength: Int,
    ): String {
        val sb = StringBuilder(seed)
        var start = 0
        var length = 1
        while (sb.length <= pwStart + pwLength) {
            val subs = sb.substring(start, start + length).reversed()
            // println(sb)
            sb.append(subs)
            println("sb length: ${sb.length}, step: $length, start: $start sb: $sb")
            start += 1
            length += 1
        }
        println("sb length: ${sb.length}, step: $length, sb: $sb")

        return sb.substring(pwStart - 1, pwStart + pwLength - 1)
    }

    private fun part2(
        seed: String,
        pwStart: Long,
        pwLength: Int,
    ): String {
        var step = 0L
        var totalLength = seed.length.toLong()
        while (totalLength <= pwStart - 1 + pwLength) {
            step += 1
            totalLength += step
        }

        return (0 until pwLength).joinToString("") { i ->
            val realPos: Long = (pwStart - 1 + i)
            getCharAt(
                seed = seed,
                pos = realPos,
                step = step,
                stLength = totalLength
            ).toString()
        }
    }

    private tailrec fun getCharAt(
        seed: String,
        pos: Long,
        step: Long,
        stLength: Long,
    ): Char {
        require(pos < stLength) {
            "pos: $pos, length: $stLength, step: $step"
        }

        if (pos < seed.length) {
            return seed[pos.toInt()]
        }

        val split = stLength - step
        val nextPos = if (pos >= split) {
            (step - 1 - 1) + (stLength - pos)
        } else {
            pos
        }

        require(step > 0)

        return getCharAt(
            seed = seed,
            pos = nextPos,
            step = step - 1,
            stLength = stLength - step
        )
    }
}
