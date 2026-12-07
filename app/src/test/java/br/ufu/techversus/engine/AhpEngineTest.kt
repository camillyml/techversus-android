package br.ufu.techversus.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AhpEngineTest {

    /** Matriz 8 × 8 da simulação do material de apoio (ProjetoDisciplina_PDM20262_AHP+TOPSIS). */
    private val professorMatrix = listOf(
        listOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 2.0, 3.0, 4.0),
        listOf(3.0, 1.0, 2.0, 3.0, 4.0, 3.0, 5.0, 5.0),
        listOf(2.0, 1.0 / 2, 1.0, 2.0, 3.0, 2.0, 4.0, 4.0),
        listOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
        listOf(1.0 / 2, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0, 1.0 / 2, 2.0, 2.0),
        listOf(1.0 / 2, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
        listOf(1.0 / 3, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0),
        listOf(1.0 / 4, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0),
    )

    @Test
    fun `reproduz a simulacao do professor (8 criterios)`() {
        val r = AhpEngine.calculate(professorMatrix, AhpEngine.WeightMethod.GEOMETRIC_MEAN)
        assertEquals(0.2974, r.weights[1], 0.0005)
        assertEquals(0.1317, r.weights[0], 0.0005)
        assertEquals(1.0, r.weights.sum(), 1e-9)
        // Desempenho (CPU) é o critério de maior peso na simulação (≈ 0,30)
        assertEquals(1, r.weights.indices.maxByOrNull { r.weights[it] })
        assertEquals(1.41, r.randomIndex, 1e-9)
        assertTrue("RC deve ser consistente", r.isConsistent)
        assertEquals(8.1467, r.lambdaMax, 0.0005)
        assertEquals(0.0210, r.consistencyIndex, 0.0005)
        assertEquals(0.0149, r.consistencyRatio, 0.0005)
    }

    @Test
    fun `metodo do enunciado (colunas normalizadas) tambem reproduz a consistencia da simulacao`() {
        val r = AhpEngine.calculate(professorMatrix)
        assertEquals(8.147, r.lambdaMax, 0.001)
        assertEquals(0.0149, r.consistencyRatio, 0.0005)
        assertTrue(r.isConsistent)
    }

    @Test
    fun `matriz de igual importancia tem pesos iguais e RC zero`() {
        val m = AhpEngine.matrixFromUpperTriangle(5, List(10) { 1.0 })
        val r = AhpEngine.calculate(m)
        r.weights.forEach { assertEquals(0.2, it, 1e-9) }
        assertEquals(5.0, r.lambdaMax, 1e-9)
        assertEquals(0.0, r.consistencyRatio, 1e-9)
        assertTrue(r.isConsistent)
    }

    @Test
    fun `comparacoes padrao do prototipo sao consistentes (RC 0,08)`() {
        val m = AhpEngine.matrixFromUpperTriangle(5, listOf(2.0, 1.0, 4.0, 5.0, 3.0, 2.0, 3.0, 3.0, 2.0, 2.0))
        val r = AhpEngine.calculate(m)
        assertEquals(0.0789, r.consistencyRatio, 0.001)
        assertTrue(r.isConsistent)
        // Preço é o critério mais importante; pesos ≈ 35 / 27 / 21 / 10 / 7 %
        assertEquals(0, r.weights.indices.maxByOrNull { r.weights[it] })
        listOf(0.351, 0.269, 0.206, 0.102, 0.072).forEachIndexed { i, w -> assertEquals(w, r.weights[i], 0.002) }
        // Com a média geométrica o resultado é quase o mesmo (RC 0,0776)
        val gm = AhpEngine.calculate(m, AhpEngine.WeightMethod.GEOMETRIC_MEAN)
        assertEquals(0.0776, gm.consistencyRatio, 0.001)
    }

    @Test
    fun `comparacoes contraditorias geram RC acima de 0,10`() {
        val m = AhpEngine.matrixFromUpperTriangle(5, listOf(1.0 / 5, 9.0, 1.0 / 7, 9.0, 9.0, 1.0 / 9, 9.0, 9.0, 1.0 / 9, 9.0))
        val r = AhpEngine.calculate(m)
        assertTrue(r.consistencyRatio > 0.10)
        assertFalse(r.isConsistent)
    }

    @Test
    fun `metodo das colunas normalizadas da resultado proximo da media geometrica`() {
        val gm = AhpEngine.calculate(professorMatrix, AhpEngine.WeightMethod.GEOMETRIC_MEAN)
        val col = AhpEngine.calculate(professorMatrix, AhpEngine.WeightMethod.COLUMN_NORMALIZATION)
        gm.weights.zip(col.weights).forEach { (a, b) -> assertEquals(a, b, 0.02) }
        assertTrue(col.isConsistent)
    }

    @Test
    fun `monta matriz reciproca a partir do triangulo superior`() {
        val m = AhpEngine.matrixFromUpperTriangle(3, listOf(3.0, 5.0, 2.0))
        assertEquals(1.0, m[0][0], 0.0)
        assertEquals(3.0, m[0][1], 0.0)
        assertEquals(1.0 / 3, m[1][0], 1e-12)
        assertEquals(1.0 / 5, m[2][0], 1e-12)
        assertEquals(1.0 / 2, m[2][1], 1e-12)
        assertEquals(listOf(0 to 1, 0 to 2, 1 to 2), AhpEngine.comparisonPairs(3))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejeita matriz nao reciproca`() {
        AhpEngine.calculate(listOf(listOf(1.0, 3.0), listOf(3.0, 1.0)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejeita matriz nao quadrada`() {
        AhpEngine.calculate(listOf(listOf(1.0, 3.0), listOf(1.0 / 3)))
    }
}
