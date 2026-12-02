package y2026

import util.expect
import util.input

fun main() {
    expect(0L, 0L) {
        input.map { it.toInt() }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.also {
            part1Result = it.take(3).fold(1L) { a, b -> a * b.key }
            part2Result = it.takeLast(3).fold(1L) { a, b -> a * b.key }
        }
    }
}


