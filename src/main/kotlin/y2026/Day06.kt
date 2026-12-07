package y2026

import util.expect
import util.input

fun main() {
    expect(0, "Not Found") {
        val adjacent = hashMapOf<Int, MutableSet<Int>>()

        input.forEach { line ->
            line.split("-").also { (f, tos) ->
                val from = f.toInt()
                tos.split(",").forEach { t ->
                    val to = t.toInt()
                    adjacent.computeIfAbsent(from) { hashSetOf() } += to
                    adjacent.computeIfAbsent(to) { hashSetOf() } += from
                }
            }
        }

        val corner = adjacent.entries.firstOrNull { it.value.size == 2 }?.key ?: 0
        fun fillMap(from: Int): Array<IntArray> {
            val result = Array(adjacent.size) { IntArray(adjacent.size) { -1 } }
            val filled = hashSetOf(from)
            result[0][0] = from

            var distance = 1

            var found = true
            var maxRow = 0
            var maxColumn = 0

            while (found) {
                found = false

                for (row in 0..distance) {
                    val column = distance - row
                    val leftLeftBottom =
                        result.getOrNull(row + 1)?.getOrNull(column - 2)?.let { adjacent[it] }.orEmpty()

                    val left = buildSet {
                        addAll(result.getOrNull(row)?.getOrNull(column - 1)?.let { adjacent[it] }
                            .orEmpty())
                        removeAll(filled)
                        removeAll(leftLeftBottom)
                    }
                    val top = result.getOrNull(row - 1)?.getOrNull(column)?.let { adjacent[it] }.orEmpty() - filled
                    val selected = when {
                        left.isEmpty() && top.isEmpty() -> continue
                        left.isEmpty() -> top.first()
                        top.isEmpty() -> left.first()
                        else -> left.intersect(top).first()
                    }

                    found = true
                    filled += selected
                    result[row][column] = selected

                    maxRow = maxOf(maxRow, row)
                    maxColumn = maxOf(maxColumn, column)
                }
                distance++
            }

            return Array(maxRow + 1) { row -> IntArray(maxColumn + 1) { column -> result[row][column] } }
        }

        val map = fillMap(corner)
        val size = map.size

        part1Result = map[size / 2][size / 2]

        val nodes = hashMapOf<Int, Pair<Int, Int>>()
        map.forEachIndexed { row, r ->
            r.forEachIndexed { column, num ->
                nodes[num] = Pair(row, column)
            }
        }

        val rotates = arrayOf(
            //original
            { (row, column): Pair<Int, Int> -> row to column },
            //90
            { (row, column): Pair<Int, Int> -> column to size - row - 1 },
            //180
            { (row, column): Pair<Int, Int> -> size - row - 1 to size - column - 1 },
            //270
            { (row, column): Pair<Int, Int> -> size - column - 1 to row }
        )

        val mirrors = arrayOf(
            //original
            { (row, column): Pair<Int, Int> -> row to column },
            //mirror
            { (row, column): Pair<Int, Int> -> row to size - column - 1 }
        )

        val id1 = 47 to 30
        val id2 = 29 to 59
        val id3 = 56 to 35

        fun match(
            from: Pair<Int, Int>,
            to: Pair<Int, Int>,
            transformedFrom: Pair<Int, Int>,
            transformedTo: Pair<Int, Int>
        ): Boolean {
            return from.first - to.first == transformedFrom.first - transformedTo.first && from.second - to.second == transformedFrom.second - transformedTo.second
        }

        found@ for (rotate in rotates) {
            for (mirror in mirrors) {
                val transformedId1 = nodes[1]?.let { mirror(rotate(it)) } ?: break
                val transformedId2 = nodes[2]?.let { mirror(rotate(it)) } ?: break
                val transformedId3 = nodes[3]?.let { mirror(rotate(it)) } ?: break

                if (match(id1, id2, transformedId1, transformedId2)
                    && match(id2, id3, transformedId2, transformedId3)
                    && match(id1, id3, transformedId1, transformedId3)
                ) {
                    val (r, c) = nodes[2026]?.let { mirror(rotate(it)) } ?: break

                    part2Result = "${r - transformedId1.first + id1.first},${c - transformedId1.second + id1.second}"
                    break@found
                }
            }
        }
    }
}


