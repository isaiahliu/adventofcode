package y2026

import util.expect
import util.input
import kotlin.math.abs
import kotlin.math.roundToInt

fun main() {
    expect("", "") {
        val regex1 = "(\\w+) is at ([+-]?\\d+),([+-]?\\d+)".toRegex()
        val regex2 = "(\\w+) is ([+-]?\\d+),([+-]?\\d+) from (\\w+)".toRegex()
        val regex3 = "(\\w+) is between (\\w+) and (\\w+)".toRegex()

        class Equation(val terms: Map<String, Int>, val row: Int, val column: Int)

        fun formula(vararg terms: Pair<String, Int>) = terms.groupBy { it.first }
            .mapValues { (_, value) -> value.sumOf { it.second } }
            .filterValues { it != 0 }

        val equations = arrayListOf<Equation>()

        input.forEach { line ->
            regex1.matchEntire(line)?.groupValues?.drop(1)?.also { (n, row, column) ->
                equations += Equation(formula(n to 1), row.toInt(), column.toInt())
            } ?: regex2.matchEntire(line)?.groupValues?.drop(1)?.also { (n, row, column, reference) ->
                equations += Equation(formula(n to 1, reference to -1), row.toInt(), column.toInt())
            } ?: regex3.matchEntire(line)?.groupValues?.drop(1)?.also { (n, from, to) ->
                equations += Equation(formula(n to 2, from to -1, to to -1), 0, 0)
            }
        }

        val nodes = hashMapOf<String, Pair<Int, Int>>()

        fun resolve(equation: Equation, target: String): Pair<Int, Int> {
            var row = equation.row
            var column = equation.column

            equation.terms.forEach { (name, coefficient) ->
                if (name != target) {
                    val (r, c) = nodes.getValue(name)
                    row -= coefficient * r
                    column -= coefficient * c
                }
            }

            val coefficient = equation.terms.getValue(target)

            return row / coefficient to column / coefficient
        }

        var resolved = true

        while (resolved) {
            resolved = false

            equations.forEach { equation ->
                equation.terms.keys.filter { it !in nodes }.also { unknown ->
                    if (unknown.size == 1) {
                        nodes[unknown[0]] = resolve(equation, unknown[0])
                        resolved = true
                    }
                }
            }
        }

        // 推不动的点互相成环，只能联立：消元后取特解
        val unknown = equations.flatMap { it.terms.keys }.filter { it !in nodes }.distinct().sorted()
        val indexes = unknown.withIndex().associate { it.value to it.index }

        val matrix = equations.mapNotNull { equation ->
            var rowResult = equation.row
            var columnResult = equation.column
            val terms = hashMapOf<String, Int>()

            equation.terms.forEach { (name, coefficient) ->
                val value = nodes[name]

                if (value == null) {
                    terms[name] = coefficient
                } else {
                    rowResult -= coefficient * value.first
                    columnResult -= coefficient * value.second
                }
            }

            terms.takeIf { it.isNotEmpty() }?.let {
                DoubleArray(unknown.size + 2).also { row ->
                    terms.forEach { (name, coefficient) -> row[indexes.getValue(name)] = coefficient.toDouble() }
                    row[unknown.size] = rowResult.toDouble()
                    row[unknown.size + 1] = columnResult.toDouble()
                }
            }
        }.toMutableList()

        val pivots = arrayListOf<Int>()

        var rank = 0

        for (column in unknown.indices) {
            if (rank == matrix.size) {
                break
            }

            val pivot = (rank until matrix.size).maxByOrNull { abs(matrix[it][column]) } ?: break

            if (abs(matrix[pivot][column]) < 1e-9) {
                continue
            }

            matrix[rank] = matrix[pivot].also { matrix[pivot] = matrix[rank] }

            val base = matrix[rank]
            val scale = base[column]

            for (index in column..unknown.size + 1) {
                base[index] /= scale
            }

            matrix.forEachIndexed { r, current ->
                if (r != rank) {
                    val factor = current[column]

                    if (factor != 0.0) {
                        for (index in column..unknown.size + 1) {
                            current[index] -= factor * base[index]
                        }
                    }
                }
            }

            pivots += column
            rank++
        }

        pivots.forEachIndexed { index, column ->
            nodes[unknown[column]] = matrix[index][unknown.size].roundToInt() to matrix[index][unknown.size + 1].roundToInt()
        }

        nodes["SHOVEL"]?.also { (r, c) ->
            part1Result = "$r,$c"
        }

        nodes["X"]?.also { (r, c) ->
            part2Result = "$r,$c"
        }
    }
}
