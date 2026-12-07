package y2026

import util.expect
import util.input
import kotlin.math.absoluteValue

fun main() {
    expect(0L, 0L) {
        val cache = mutableMapOf<Int, Set<Int>>()
        fun findFactors(num: Int): Set<Int> {
            if (num in cache) {
                return cache[num].orEmpty()
            }

            val set = mutableSetOf<Int>()

            for (i in 1..num) {
                if (num / i < i) {
                    break
                }
                if (num % i == 0) {
                    set += i
                    set += num / i
                }
            }

            cache[num] = set
            return set
        }

        fun calculate(str: String): Long {
            var result = 0L
            val pairs = arrayListOf<Pair<Char, Int>>()

            val mark = BooleanArray(str.length)

            var leftIndex = 0
            var rightIndex = str.lastIndex

            while (leftIndex <= rightIndex) {
                var index = leftIndex
                if (leftIndex < str.lastIndex - rightIndex) {
                    leftIndex++
                } else {
                    index = rightIndex
                    rightIndex--
                }

                val ch = str[index]

                if (ch != '?') {
                    pairs.forEach { (c, i) ->
                        val diff = (index - i).absoluteValue
                        if (ch != c && !mark[diff - 1]) {
                            findFactors(diff).forEach {
                                mark[it - 1] = true
                            }
                        }
                    }

                    pairs += ch to index
                }
            }

            for (i in mark.indices) {
                result++

                if (!mark[i]) {
                    break
                }
            }

            return result
        }

        val total = buildString {
            input.forEach {
                part1Result += calculate(it)
                append(it)
            }
        }

        part2Result = calculate(total)
    }
}


