package y2026

import util.expect
import util.input

fun main() {
    expect(0, 0) {
        val calculators = input[0].split(" ").map {
            val inst = it.drop(1).dropLast(1)
            when {
                inst == "bksp" -> { num: Int -> num / 10 }
                inst == "oct" -> { num: Int -> num.toString(8).toInt() }
                inst[0] == '*' -> { num -> num * (inst.drop(1).toInt()) }
                inst[0] == '/' -> { num -> num / (inst.drop(1).toInt()) }
                "->" in inst -> inst.split("->").let { (from, to) ->
                    { num: Int -> num.toString().replace(from, to).toInt() }
                }

                else -> { num: Int -> num * 10 + inst.toInt() }
            }
        }.toTypedArray()

        val all = hashSetOf<Int>()

        val newValues = hashSetOf(0)
        var times = 0
        while (newValues.isNotEmpty()) {
            newValues.toSet().also { newValues.clear() }.forEach {
                calculators.forEach { cal ->
                    val result = cal(it)
                    if (result < 10000 && all.add(result)) {
                        newValues.add(result)
                    }
                }
            }

            if (++times == 3) {
                part1Result = all.sum()
            }
        }

        part2Result = all.sum()
    }
}


