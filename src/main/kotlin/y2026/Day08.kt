package y2026

import util.expect
import util.input

fun main() {
    expect("", "") {
        val seed = input[0].split(" ").last()
        val start = input[1].split(" ").last().toInt()
        val length = input[2].split(" ").last().toInt()

        fun binarySearchPeriodStart(index: Long, maxSeg: Int): Int {
            var left = 1
            var right = maxSeg

            var result = maxSeg
            while (left <= right) {
                val mid = (left + right) / 2

                if (seed.length + (mid - 1L) * mid / 2 <= index) {
                    result = mid
                    left = mid + 1
                } else {
                    right = mid - 1
                }
            }

            return result
        }

        fun search(index: Long, maxSeq: Int = Int.MAX_VALUE / 2): Char {
            return if (index < seed.length) {
                seed[index.toInt()]
            } else {
                val nextMaxSeq = binarySearchPeriodStart(index, maxSeq)
                val start = seed.length + (nextMaxSeq - 1L) * nextMaxSeq / 2
                val nextIndex = nextMaxSeq * 2 - (index - start) - 2

                search(nextIndex, nextMaxSeq)
            }
        }

        part1Result = buildString {
            repeat(length) {
                append(search(start + it - 1L))
            }
        }

        part2Result = buildString {
            repeat(length) {
                append(search(start + it - 1 + 100000000000000))
            }
        }
    }
}


