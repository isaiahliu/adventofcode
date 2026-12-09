package y2026

import util.expect
import util.input

fun main() {
    expect(0L, 0L) {
        val TOP = 0
        val RIGHT = 1
        val BOTTOM = 2
        val LEFT = 3

        class NodeMark(val mark: Int, val cost: Int, val char: Char)

        val TOP_BOTTOM = NodeMark(0b0101, 2, '|')
        val LEFT_RIGHT = NodeMark(0b1010, 3, '-')
        val BOTTOM_RIGHT = NodeMark(0b0110, 5, 'F')
        val BOTTOM_LEFT = NodeMark(0b1100, 7, '7')
        val TOP_RIGHT = NodeMark(0b0011, 11, 'L')
        val TOP_LEFT = NodeMark(0b1001, 13, 'J')
        val DOT = NodeMark(0b1111, 0, '.')

        val marks = arrayOf(
            BOTTOM_RIGHT, TOP_BOTTOM, LEFT_RIGHT, BOTTOM_LEFT, TOP_RIGHT, TOP_LEFT
        )

        class Node(val r: Int, val c: Int, var mark: NodeMark) {
            var neighbors = hashMapOf<Int, Node>()

            private val factor = (r + c * 1000 + 1)
            fun cost(): Int {
                return factor * mark.cost
            }

            val visitedMarks = hashSetOf<NodeMark>()
        }

        fun NodeMark.match(neighbors: Map<Int, Node>): Boolean {
            arrayOf(TOP, RIGHT, BOTTOM, LEFT).forEach { direction ->
                val neighbor = neighbors[direction]
                val forceConnected = neighbor?.mark?.takeIf { it != DOT }?.takeIf {
                    it.mark and (1 shl ((direction + 2) % 4)) > 0
                } != null

                if ((1 shl direction) and mark > 0) {
                    val neighbor = neighbors[direction] ?: return false

                    if (neighbor.mark.mark and (1 shl ((direction + 2) % 4)) == 0) {
                        return false
                    }
                } else if (forceConnected) {
                    return false
                }
            }

            return true
        }

        fun Node.guessMarks(): List<NodeMark> {
            return buildList {
                if (mark != DOT) {
                    add(mark)
                } else {
                    marks.forEach {
                        if (it.match(neighbors)) {
                            add(it)
                        }
                    }
                }
            }
        }

        fun Node.autoFill() {
            if (mark == DOT) {
                val marks = guessMarks()
                if (marks.size == 1) {
                    mark = marks.first()

                    neighbors.values.forEach { it.autoFill() }
                }
            }
        }

        val nodes = arrayListOf<Node>()
        val nodeMap = input.mapIndexed { r, row ->
            row.mapIndexed { c, ch ->
                when (ch) {
                    '#' -> null
                    '|' -> Node(r, c, TOP_BOTTOM)
                    '-' -> Node(r, c, LEFT_RIGHT)
                    'F' -> Node(r, c, BOTTOM_RIGHT)
                    '7' -> Node(r, c, BOTTOM_LEFT)
                    'L' -> Node(r, c, TOP_RIGHT)
                    'J' -> Node(r, c, TOP_LEFT)
                    else -> Node(r, c, DOT)
                }?.also {
                    nodes += it
                }
            }.toTypedArray()
        }.toTypedArray()

        nodeMap.indices.forEach { r ->
            nodeMap[r].indices.forEach { c ->
                val node = nodeMap[r][c] ?: return@forEach

                nodeMap.getOrNull(r - 1)?.getOrNull(c)?.also {
                    node.neighbors[TOP] = it
                    it.neighbors[BOTTOM] = node
                }

                nodeMap.getOrNull(r)?.getOrNull(c - 1)?.also {
                    node.neighbors[LEFT] = it
                    it.neighbors[RIGHT] = node
                }
            }
        }

        fun log() {
            nodeMap.forEachIndexed { r, row ->
                row.forEachIndexed { c, mark ->
                    print(mark?.mark?.char ?: '#')
                }

                println()
            }
            println()
            println()
        }

        nodes.forEach {
            it.autoFill()
        }

        part1Result = nodes.sumOf { it.cost().toLong() }

        fun Node.links(): List<Node> {
            return neighbors.filter { (direction, neighbor) ->
                mark.mark and (1 shl direction) > 0 &&
                        neighbor.mark != DOT &&
                        neighbor.mark.mark and (1 shl ((direction + 2) % 4)) > 0
            }.values.toList()
        }

        // 已经闭起来的环只能是整张图，提前闭环 / 全部填满却还有断头都要剪掉
        fun legal(): Boolean {
            val visited = hashSetOf<Node>()
            val complete = nodes.none { it.mark == DOT }

            for (start in nodes) {
                if (start.mark == DOT || start in visited) {
                    continue
                }

                var size = 0
                var connected = true
                val queue = ArrayDeque<Node>().also { it += start }

                while (queue.isNotEmpty()) {
                    val node = queue.removeFirst()

                    if (visited.add(node)) {
                        size++

                        node.links().also { links ->
                            if (links.size != 2) {
                                connected = false
                            }

                            links.forEach { queue += it }
                        }
                    }
                }

                if (connected) {
                    if (size != nodes.size) {
                        return false
                    }
                } else if (complete) {
                    return false
                }
            }

            return true
        }

        fun search(): Boolean {
            val trail = arrayListOf<Node>()

            fun undo() {
                trail.forEach { it.mark = DOT }
            }

            var changed = true

            while (changed) {
                changed = false

                nodes.forEach { node ->
                    if (node.mark == DOT) {
                        val candidates = node.guessMarks()

                        if (candidates.isEmpty()) {
                            undo()

                            return false
                        }

                        if (candidates.size == 1) {
                            node.mark = candidates.first()
                            trail += node
                            changed = true
                        }
                    }
                }
            }

            if (!legal()) {
                undo()

                return false
            }

            val unknown = nodes.filter { it.mark == DOT }

            if (unknown.isEmpty()) {
                return true
            }

            val target = unknown.minBy { it.guessMarks().size }

            for (candidate in target.guessMarks()) {
                target.mark = candidate

                if (search()) {
                    return true
                }

                target.mark = DOT
            }

            undo()

            return false
        }

        search()

        part2Result = nodes.sumOf { it.cost().toLong() }
    }
}
