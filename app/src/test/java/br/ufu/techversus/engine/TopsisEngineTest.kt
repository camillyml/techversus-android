package br.ufu.techversus.engine

import br.ufu.techversus.model.Product
import br.ufu.techversus.model.TipoCriterio
import br.ufu.techversus.model.TipoCriterio.BENEFICIO
import br.ufu.techversus.model.TipoCriterio.CUSTO
import org.junit.Assert.assertEquals
import org.junit.Test

class TopsisEngineTest {

    private fun products(vararg names: String) = names.map { Product(id = it, name = it) }

    @Test
    fun `reproduz o ranking da simulacao do professor (C, E, A, D, B)`() {
        val ahp = AhpEngine.calculate(
            listOf(
                listOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 2.0, 3.0, 4.0),
                listOf(3.0, 1.0, 2.0, 3.0, 4.0, 3.0, 5.0, 5.0),
                listOf(2.0, 1.0 / 2, 1.0, 2.0, 3.0, 2.0, 4.0, 4.0),
                listOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
                listOf(1.0 / 2, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0, 1.0 / 2, 2.0, 2.0),
                listOf(1.0 / 2, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
                listOf(1.0 / 3, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0),
                listOf(1.0 / 4, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0),
            ),
        )
        val matrix = listOf(
            listOf(4200.0, 8500.0, 16.0, 512.0, 9.0, 8.0, 1.4, 2.0),
            listOf(3600.0, 6200.0, 8.0, 256.0, 11.0, 6.0, 1.8, 1.0),
            listOf(5300.0, 9800.0, 32.0, 1024.0, 7.0, 9.0, 1.6, 3.0),
            listOf(3900.0, 7000.0, 16.0, 512.0, 10.0, 7.0, 1.3, 2.0),
            listOf(4800.0, 9100.0, 16.0, 512.0, 8.0, 9.0, 1.9, 3.0),
        )
        val types = listOf(CUSTO, BENEFICIO, BENEFICIO, BENEFICIO, BENEFICIO, BENEFICIO, CUSTO, BENEFICIO)
        val r = TopsisEngine.calculate(matrix, ahp.weights, types, products("A", "B", "C", "D", "E"))

        assertEquals(listOf("C", "E", "A", "D", "B"), r.ranking.map { it.product.name })
        val byName = r.results.associateBy { it.product.name }
        assertEquals(0.8419, byName.getValue("C").closenessCoefficient, 0.01)
        assertEquals(0.4365, byName.getValue("E").closenessCoefficient, 0.01)
        assertEquals(0.4068, byName.getValue("A").closenessCoefficient, 0.01)
        assertEquals(0.3423, byName.getValue("D").closenessCoefficient, 0.01)
        assertEquals(0.1570, byName.getValue("B").closenessCoefficient, 0.01)
        assertEquals(0.0266, byName.getValue("C").distanceToIdeal, 0.003)
        assertEquals(0.1418, byName.getValue("C").distanceToAntiIdeal, 0.003)
    }

    @Test
    fun `reproduz o ranking do prototipo de notebooks (C, B, D, A)`() {
        // Ordem: Preço, Desempenho, Bateria, Peso, Qualidade
        val matrix = listOf(
            listOf(15000.0, 95.0, 8.0, 2.4, 9.0),
            listOf(12000.0, 82.0, 15.0, 1.2, 8.0),
            listOf(6000.0, 70.0, 7.0, 1.8, 7.0),
            listOf(9000.0, 55.0, 9.0, 3.1, 9.0),
        )
        val weights = listOf(0.35, 0.28, 0.20, 0.10, 0.07)
        val types = listOf(CUSTO, BENEFICIO, BENEFICIO, CUSTO, BENEFICIO)
        val r = TopsisEngine.calculate(matrix, weights, types, products("A", "B", "C", "D"))

        assertEquals(listOf("C", "B", "D", "A"), r.ranking.map { it.product.name })
        val cc = r.results.map { it.closenessCoefficient }
        assertEquals(0.32, cc[0], 0.005)
        assertEquals(0.53, cc[1], 0.005)
        assertEquals(0.62, cc[2], 0.005)
        assertEquals(0.46, cc[3], 0.005)
        // d+ e d− do vencedor (Notebook C) mostrados no protótipo: 0,09 e 0,15
        assertEquals(0.09, r.results[2].distanceToIdeal, 0.005)
        assertEquals(0.15, r.results[2].distanceToAntiIdeal, 0.005)
        // Matriz ponderada: primeira linha do protótipo (0,24 / 0,17 / 0,08 / 0,05 / 0,04)
        listOf(0.24, 0.17, 0.08, 0.05, 0.04).forEachIndexed { j, v -> assertEquals(v, r.weightedMatrix[0][j], 0.006) }
    }

    @Test
    fun `solucoes ideais respeitam benefício e custo`() {
        val matrix = listOf(listOf(10.0, 1.0), listOf(20.0, 2.0))
        val r = TopsisEngine.calculate(matrix, listOf(0.5, 0.5), listOf(CUSTO, BENEFICIO), products("X", "Y"))
        // Custo: A+ é o menor valor; benefício: A+ é o maior
        assertEquals(r.weightedMatrix[0][0], r.idealPositive[0], 1e-12)
        assertEquals(r.weightedMatrix[1][1], r.idealPositive[1], 1e-12)
        assertEquals(r.weightedMatrix[1][0], r.idealNegative[0], 1e-12)
        assertEquals(r.weightedMatrix[0][1], r.idealNegative[1], 1e-12)
        assertEquals(1, r.results.sumOf { it.rankPosition } - 2)
    }

    @Test
    fun `alternativas identicas nao geram divisao por zero`() {
        val matrix = listOf(listOf(5.0, 5.0), listOf(5.0, 5.0))
        val r = TopsisEngine.calculate(matrix, listOf(0.5, 0.5), listOf(BENEFICIO, TipoCriterio.CUSTO), products("X", "Y"))
        r.results.forEach { assertEquals(0.0, it.closenessCoefficient, 0.0) }
    }

    @Test
    fun `normalizacao vetorial tem norma 1 por coluna`() {
        val matrix = listOf(listOf(3.0, 1.0), listOf(4.0, 1.0))
        val r = TopsisEngine.calculate(matrix, listOf(0.5, 0.5), listOf(BENEFICIO, BENEFICIO), products("X", "Y"))
        for (j in 0..1) {
            val norm = kotlin.math.sqrt(r.normalizedMatrix.sumOf { it[j] * it[j] })
            assertEquals(1.0, norm, 1e-12)
        }
        assertEquals(0.6, r.normalizedMatrix[0][0], 1e-12)
        assertEquals(0.8, r.normalizedMatrix[1][0], 1e-12)
    }
}
