package y2026

import util.expect
import util.input

fun main() {
    expect(0L, 0L) {
        val list = arrayListOf<Pair<Int, Int>>()
        input.forEachIndexed { r, row ->
            row.forEachIndexed { c, ch ->
                if (ch == '#') {
                    list += r to c
                }
            }
        }

        val set = list.toSet()
        for (i in list.indices) {
            val (r1, c1) = list[i]
            for (j in i + 1 until list.size) {
                val (r2, c2) = list[j]

                if (r1 == r2 && c1 <= c2 || r1 < r2 && c1 < c2) {
                    val targetR1 = r2 + (c2 - c1)
                    val targetC1 = c2 + (r1 - r2)
                    val targetR2 = r1 + (c2 - c1)
                    val targetC2 = c1 + (r1 - r2)

                    if (set.contains(targetR1 to targetC1) && set.contains(targetR2 to targetC2)) {
                        if (r1 == r2) {
                            part1Result++
                        }
                        part2Result++
                    }
                }
            }
        }
    }
}


