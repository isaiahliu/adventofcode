package y2026

import util.expect
import util.input

fun main() {
    expect(0L, 0L) {
        val routes = "roygbv".mapIndexed { index, ch -> ch to index }.toMap()

        input[0].fold('r') { current, next ->
            val c = routes[current] ?: 0
            val n = (routes[next] ?: 0) - 1

            part1Result += (n - c).mod(6) + 1

            next
        }

        val counts = input[0].groupingBy { it }.eachCount()

        var prev = 'r'

        "rvbgyo".forEach { next ->
            counts[next]?.also {
                val c = routes[prev] ?: 0
                val n = (routes[next] ?: 0) - 1

                part2Result += (n - c).mod(6) + 1
                part2Result += (it - 1) * 6

                prev = next
            }
        }
    }
}


