package y2026

import util.expect
import util.input
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() {
    expect(0L, 0L) {
        val points = mutableSetOf<Pair<Int, Int>>()

        input.forEachIndexed { r1, row ->
            row.forEachIndexed { c1, ch ->
                if (ch == '#') {
                    points.forEach { (r2, c2) ->
                        val dr = c2 - c1
                        val dc = r1 - r2

                        if ((r2 + dr) to (c2 + dc) in points && (r1 + dr) to (c1 + dc) in points) {
                            part1Result += (r1 - r2).sign.absoluteValue xor 1
                            part2Result++
                        }
                    }

                    points += r1 to c1
                }
            }
        }
    }
}


