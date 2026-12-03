package y2026

import util.expect
import util.input

fun main() {
    expect(0L, 0L) {
        val seq = "oygbvr"

        val routes = seq.mapIndexed { index, ch -> ch to index }.toMap()
        fun distance(a: Char, b: Char): Int {
            val c = routes[a] ?: 0
            val n = (routes[b] ?: 0) - 1
            return (n - c).mod(6) + 1
        }

        input[0].fold('r') { current, next ->
            part1Result += distance(current, next)
            next
        }

        val counts = input[0].groupingBy { it }.eachCount()

        seq.reversed().fold('r') { current, next ->
            counts[next]?.let {
                part2Result += distance(current, next)
                part2Result += (it - 1) * 6

                next
            } ?: current
        }
    }
}


