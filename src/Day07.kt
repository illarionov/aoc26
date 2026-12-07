import kotlin.run

fun main() = Day07.main()

object Day07 {
    fun main() {
        val testInput = readInput("Day07_test")
        val input = readInput("Day07")

        // part1(testInput).also { println("Part 1, test input: $it"); check(it == LocInfo.IsAt("SHOVEL", 10185,13797)) }
         //part1(input).also { println("Part 1, real input: $it"); /* check(it == 2) */ }

        // part2(testInput).also { println("Part 2, test input: $it"); /* check(it == 2) */ }
        part2(input).also { println("Part 2, real input: $it"); /* check(it == 2) */ }
    }

    private val resolved = mutableMapOf<String, LocInfo.IsAt>()

    private fun part1(input: List<String>): LocInfo {
        val locations = parseLocInfo(input)
        return part1Find(locations, "SHOVEL")
    }

    private fun part1Find(
        input: Map<String, List<LocInfo>>,
        str: String
    ): LocInfo.IsAt {
        return when (val l = input[str]!!.first()) {
            is LocInfo.IsAt -> { l }
            is LocInfo.IsAtFrom -> {
                val from = part1Find(input, l.from)
                LocInfo.IsAt(
                    src = str,
                    x = l.x + from.x,
                    y = l.y + from.y
                )
            }
            is LocInfo.IsBetween -> {
                val a = part1Find(input, l.from)
                val b = part1Find(input, l.to)
                LocInfo.IsAt(
                    src = str,
                    x = (a.x + b.x) / 2,
                    y = (a.y + b.y) / 2
                )
            }
        }.also {
            resolved[str] = it
        }
    }

    private fun part2(input: List<String>): Int {
        val locations: Map<String, List<LocInfo>> = parseLocInfo(input)
        println("Resolved coordinates: $resolved")

        val loc = Part2Resolver(locations).run()
        //val loc = Part2Resolver(locations).run2()
        println("x: $loc")

        return input.size
    }

    private fun parseLocInfo(input: List<String>): Map<String, List<LocInfo>> {
        val inpt = input.map(::parseLocInfo)
        return inpt.groupBy { it.src }
    }

    private val IS_AT_REGEX = Regex("""(\w+) is at ([+-]?\d+),([+-]?\d+)""")
    private val IS_AT_FROM_REGEX = Regex("""(\w+) is ([+-]?\d+),([+-]?\d+) from (\w+)""")
    private val IS_WETWEEN = Regex("""(\w+) is between (\w+) and (\w+)""")

    private fun parseLocInfo(input: String): LocInfo {
        IS_AT_REGEX.matchEntire(input)?.let { match ->
            return LocInfo.IsAt(
                src = match.groupValues[1],
                x = match.groupValues[2].toInt(),
                y = match.groupValues[3].toInt(),
            )
        }
        IS_AT_FROM_REGEX.matchEntire(input)?.let { match ->
            return LocInfo.IsAtFrom(
                src = match.groupValues[1],
                x = match.groupValues[2].toInt(),
                y = match.groupValues[3].toInt(),
                from = match.groupValues[4],
            )
        }
        IS_WETWEEN.matchEntire(input)?.let { match ->
            return LocInfo.IsBetween(
                src = match.groupValues[1],
                from = match.groupValues[2],
                to = match.groupValues[3],
            )
        }
        error("Unparsable input `$input`")
    }

    sealed interface LocInfo {
        val src: String

        data class IsAt(
            override val src: String,
            val x: Int,
            val y: Int
        ) : LocInfo

        data class IsAtFrom(
            override val src: String,
            val from: String,
            val x: Int,
            val y: Int
        ) : LocInfo

        data class IsBetween(
            override val src: String,
            val from: String,
            val to: String,
        ) : LocInfo
    }

    private class Part2Resolver(
        initialmap: Map<String, List<LocInfo>>
    ) {
        private val resolved = mutableMapOf<String, LocInfo.IsAt>().apply {
            initialmap.values.forEach { loc: List<LocInfo> ->
                loc.filterIsInstance<LocInfo.IsAt>().forEach { this[it.src] = it }
            }
        }
        private val map: Map<String, MutableSet<LocInfo>> = initialmap.map { (k, v) ->
            k to v.filter { it !is LocInfo.IsAt }.toMutableSet()
        }.toMap()
        private val mapUp: Map<String, MutableSet<LocInfo>> = buildMap {
            initialmap.values.forEach { infos ->
                infos.forEach { info ->
                    when (info) {
                        is LocInfo.IsAt -> Unit
                        is LocInfo.IsAtFrom -> {
                            getOrPut(info.from) { mutableSetOf() } += info
                            getOrPut(info.src) { mutableSetOf() } += info
                        }
                        is LocInfo.IsBetween -> {
                            getOrPut(info.from) { mutableSetOf() } += info
                            getOrPut(info.to) { mutableSetOf() } += info
                            getOrPut(info.src) { mutableSetOf() } += info
                        }
                    }
                }
            }
        }

        private val deq = ArrayDeque<Pair<LocInfo, String>>()

        private val unresolved = mutableSetOf<Pair<LocInfo, String>>()

        fun run2(): LocInfo.IsAt {
            //resolveAll("SHOVEL")
            println("Resolved coords: $resolved")
            println("Resolved coords: ${resolved.size}")

            while (!resolved.containsKey("X")) {
                val unresolvedCoords: Set<String> = buildSet {
                    map.forEach { (key, infos) ->
                        add(key)
                        infos.forEach {
                            when (it) {
                                is LocInfo.IsAt -> Unit
                                is LocInfo.IsAtFrom -> {
                                    add(it.from)
                                }
                                is LocInfo.IsBetween -> {
                                    add(it.from)
                                    add(it.to)
                                }
                            }
                        }
                    }
                }.filter { it !in resolved }.toSet()

                if (unresolvedCoords.isEmpty()) {
                    error("No unresolved coords")
                }
                val before = resolved.size
                println("Resolving ${unresolvedCoords.size} keys. resolved: ${before}")
                for (key in unresolvedCoords) {
                    resolveAll(key)
                    if (resolved.containsKey("X")) {
                        break
                    }
                }
                if (before == resolved.size) {
                    println("No new keys resolved")
                    println("Resolved keys: ${resolved.keys}")
                    println("Unresolved keys: ${unresolvedCoords.sorted()}")
                    break
                }
            }
            return resolved["X"]!!
        }

        fun run(): LocInfo.IsAt  {
            //resolveAll("SHOVEL")
            println("Resolved coords: $resolved")

            mapUp["X"]?.forEach { infos: LocInfo ->
                val v = infos to when (infos) {
                    is LocInfo.IsAt -> ""
                    is LocInfo.IsAtFrom -> "FROM"
                    is LocInfo.IsBetween -> if (infos.from == "X") {
                        "FROM"
                    } else {
                        "TO"
                    }
                }
                deq += v
                unresolved += v
            }
            println("xLoc:\n${deq}" )

            while (resolved["X"] == null) {
                val x = deq.lastOrNull() ?: run {
                    println("Deque is empty")
                    break
                }
                tryFold(x.first, x.second)
            }
            return resolved["X"]!!
        }

        private fun tryFold(loc: LocInfo, resolveParam: String) {
            println("Trying to resolve $loc:$resolveParam")
//            if (unresolved.contains(loc to resolveParam)) {
//                return
//            } else {
//
//            }

            when (loc) {
                is LocInfo.IsAt -> error("Unexpected location")
                is LocInfo.IsAtFrom -> {
                    when (resolveParam) {
                        "FROM" -> {
                            val src = resolved[loc.src]
                            if (src != null) {
                                val new = LocInfo.IsAt(
                                    src = loc.from,
                                    x = loc.x - src.x,
                                    y = loc.y - src.y
                                )
                                val old = resolved.put(new.src, new)
                                println("src `$src` resolved. Location: $new")
                                if (old != null && old != new) {
                                    println("Key ${loc.from} resolved twice: ${new}, ${old}")
                                }
                                deq.removeLastOrNull()

                                val check1 = LocInfo.IsAt(
                                    src = loc.from,
                                    x = loc.x + new.x,
                                    y = loc.y + new.y
                                )
                                require(check1 == src)
                            } else {
                                addParents(loc.src)
                            }
                        }
                        "SRC" -> {
                            val from = resolved[loc.from]
                            if (from != null) {
                                val new = LocInfo.IsAt(
                                    src = loc.src,
                                    x = loc.x + from.x,
                                    y = loc.y + from.y
                                )
                                val old = resolved.put(new.src, new)
                                println("src `${new.src}` resolved. Location: $new")
                                if (old != null && old != new) {
                                    println("Key ${loc.from} resolved twice: ${new}, ${old}")
                                }
                                deq.removeLastOrNull()
                            } else {
                                addParents(loc.from)
                            }
                        }
                    }
                }
                is LocInfo.IsBetween -> {
                    when (resolveParam) {
                        "FROM" -> {
                            val to = resolved[loc.to]
                            if (to == null) {
                                addParents(loc.to)
                            } else {
                                val src = resolved[loc.src]
                                if (src == null) {
                                    addParents(loc.src)
                                } else {
                                    deq.removeLastOrNull()
                                    val new = LocInfo.IsAt(
                                        src = loc.from,
                                        x = src.x - to.x,
                                        y = src.y - to.y
                                    )
                                    val old = resolved.put(new.src, new)
                                    println("src `${new.src}` resolved. Location: $new")
                                    if (old != null && old != new) {
                                        println("Key ${loc.from} resolved twice: ${new}, ${old}")
                                    }
                                }
                            }
                        }
                        "TO" -> {
                            val from = resolved[loc.from]
                            if (from == null) {
                                addParents(loc.from)
                            } else {
                                val src = resolved[loc.src]
                                if (src == null) {
                                    addParents(loc.src)
                                } else {
                                    deq.removeLastOrNull()
                                    val new = LocInfo.IsAt(
                                        src = loc.from,
                                        x = src.x + from.x,
                                        y = src.y + from.y
                                    )
                                    val old = resolved.put(new.src, new)
                                    println("src `${new.src}` resolved. Location: $new")
                                    if (old != null && old != new) {
                                        println("Key ${loc.from} resolved twice: ${new}, ${old}")
                                    }
                                }
                            }
                        }
                        "SRC" -> {
                            val from = resolved[loc.from]
                            if (from == null) {
                                addParents(loc.from)
                            } else {
                                val to = resolved[loc.to]
                                if (to == null) {
                                    addParents(loc.to)
                                } else {
                                    deq.removeLastOrNull()
                                    val new = LocInfo.IsAt(
                                        src = loc.src,
                                        x = (from.x + to.x) / 2,
                                        y = (from.y + to.y) / 2
                                    )
                                    val old = resolved.put(new.src, new)
                                    println("src `${new.src}` resolved. Location: $new")
                                    if (old != null && old != new) {
                                        println("Key ${loc.from} resolved twice: ${new}, ${old}")
                                    }
                                }
                            }
                        }
                        else -> error("Unexpected param")
                    }
                }
            }
        }

        private fun addParents(
            src: String
        ) {
            val srcs = mapUp[src]?.map { l ->
                when (l) {
                    is LocInfo.IsAt -> l to ""
                    is LocInfo.IsAtFrom -> l to if (l.from == src) {
                        "FROM"
                    } else {
                        "SRC"
                    }
                    is LocInfo.IsBetween -> l to if (l.from == src) {
                        "FROM"
                    } else if (l.to == src ){
                        "TO"
                    } else {
                        "SRC"
                    }
                }
            }
                ?.filter { !unresolved.contains(it) }
                ?.filter { !deq.contains(it) }
                ?: error("No parents for $src")

            if (srcs.isNotEmpty()) {
                println("src `${src}` not resolved. Enqueue it $srcs")
                srcs.forEach {
                    deq.add(it)
                }
            } else {
                println("src $src can not be resolved, remove it from queue")
                val last = deq.removeLastOrNull()!!
                unresolved += last
            }
        }

        private fun resolveAll(
            str: String
        ) {
            for (loc in (map[str] ?: emptyList())) {
//                if (resolved.containsKey(loc.src)) {
//                    continue
//                }
                when (loc) {
                    is LocInfo.IsAt -> error("Should be inresolved")
                    is LocInfo.IsAtFrom -> {
                        resolveAll(loc.from)
                        resolved[loc.from]?.let {
                            val new = LocInfo.IsAt(
                                src = str,
                                x = loc.x + it.x,
                                y = loc.y + it.y,
                            )
                            val old = resolved.put(str, new)
                            if (old != null && old != new) {
                                println("key $str resolved differently: $old, $new")
                            }
                        }
                    }
                    is LocInfo.IsBetween -> {
                        resolveAll(loc.from)
                        resolveAll(loc.to)

                        val a = resolved[loc.from]
                        val b = resolved[loc.to]
                        if (a != null && b != null) {
                            val new = LocInfo.IsAt(
                                src = str,
                                x = (a.x + b.x) / 2,
                                y = (a.y + b.y) / 2
                            )
                            val old = resolved.put(str, new)
                            if (old != null && old != new) {
                                println("key $str resolved differently: $old, $new")
                            }
                        }
                    }
                }
            }
        }
    }
}
