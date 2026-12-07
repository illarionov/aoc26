import com.sun.tools.javac.jvm.ByteCodes.ret
import kotlin.math.min

fun main() = Day03.main()

object Day03 {
    fun main() {
        val testInput = readInput("Day03_test")
        val input = readInput("Day03")

        //part1(testInput).also { println("Part 1, test input: $it"); check(it == 5) }
        part1(input).also { println("Part 1, real input: $it"); check(it == 288) }

        part2(testInput).also { println("Part 2, test input: $it"); check(it == 1) }
        part2(input).also { println("Part 2, real input: $it"); check(it == 1164)  }
    }

    private fun part1(input: List<String>): Int {
        val g = input.map { it.toList() }
        val squares: MutableSet<List<Int>> = mutableSetOf()

        val w = g[0].size
        val h = g.size
        for (y in 0 until h - 1) {
            for (x in 0 until w - 1) {
                val maxRadius = minOf(w - x, h - y)
                for (r in 1 until maxRadius) {
                    if (g[y][x] != '#' || g[y][x + r] != '#' || g[y + r][x] != '#' || g[y + r][x + r] != '#') {
                        continue
                    }
                    val sq = listOf(
                        y * h + x,
                        y * h + x + r,
                        (y + r) * h + x,
                        (y + r) * h + x + r,
                    ).sorted()
                    squares.add(sq)
                }
            }
        }

        return squares.size
    }

    private fun part2(input: List<String>): Int {
        val g = input.map { it.toList() }
        val squares: MutableSet<List<Int>> = mutableSetOf()

        val w = g[0].size
        val h = g.size
        var cc = 0
        for (y in 0 until h) {
            for (x in 0 until w) {
                val maxRadius = minOf(w - x, h - y)
                for (r in 1 until  maxRadius) {
                    for (rot in 0 until r) {
                        val sq = getRotatedSquare(g, x, y, r, rot)
//                        println("")
//                        printCheckedSquare(g, sq)
                        cc += 1
                        if (!g.match(sq)) {
                            continue
                        }
                        squares.add(sq)
                    }
                }
            }
        }

        println(cc) //32_936_190

        return squares.size
    }

    private fun getRotatedSquare(
        g: List<List<Char>>,
        x: Int,
        y: Int,
        r: Int,
        rot: Int
    ): List<Int> {
        val xRange = x .. x + r
        val yRange = y .. y + r

        val tl = rotate(x, y, xRange, yRange, rot, 0).toInt(g)
        val tr = rotate(x + r, y, xRange, yRange, rot, 1).toInt(g)
        val br = rotate(x+r, y+r, xRange, yRange, rot, 2).toInt(g)
        val bl = rotate(x, y+r, xRange, yRange, rot, 3).toInt(g)

        return listOf(tl, tr, bl, br).toList()
    }

    private fun rotate(
        x: Int,
        y: Int,
        xRange: IntRange,
        yRange: IntRange,
        radius: Int,
        direction: Int
    ): Pair<Int, Int> {
        var newX = x
        var newY = y
        var left = radius
        var dir = direction

        while (left > 0) {
            when (dir) {
                0 -> {
                    val xRight = minOf(xRange.last - x, left)
                    newX += xRight
                    left -= xRight
                }
                1 -> {
                    val yBottom = minOf(yRange.last - y, left)
                    newY += yBottom
                    left -= yBottom
                }
                2 -> {
                    val xLeft = minOf(x - xRange.first, left)
                    newX -= xLeft
                    left -= xLeft
                }
                3 -> {
                    val yTop = minOf(y - yRange.first, left)
                    newY -= yTop
                    left -= yTop
                }
            }
            dir = (dir + 1) % 4
        }

        require(left == 0)

        return newX to newY
    }

    private fun Pair<Int, Int>.toInt(g: List<List<Char>>): Int {
        return this.second * g[0].size + this.first
    }

    private fun List<List<Char>>.match(coords: List<Int>?): Boolean {
        if (coords == null) {
            return false
        }
        val w = this[0].size
        return coords.all { c ->
            val y = c / w
            val x = c % w
            this[y][x] == '#'
        }
    }

    fun printCheckedSquare(
        g: List<List<Char>>,
        coords: List<Int>,
    ) {
        val match = if (g.match(coords)) "+" else ""
        println("Coords: $coords` $match")
        val w = g[0].size
        val cs = coords.toSet()
        for (y in g.indices) {
            val s = g[y].mapIndexed { x, ch ->
                if (y * w + x in cs) {
                    'o'
                } else {
                    ch
                }
            }.joinToString("")
            println(s)
        }
    }
}