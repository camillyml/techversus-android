package br.ufu.techversus.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class SaatyScaleTest {

    @Test
    fun `posicao do controle vira valor da matriz`() {
        assertEquals(1.0, SaatyScale.toMatrixValue(0), 0.0)
        assertEquals(3.0, SaatyScale.toMatrixValue(-2), 0.0) // esquerda mais importante
        assertEquals(9.0, SaatyScale.toMatrixValue(-8), 0.0)
        assertEquals(1.0 / 5, SaatyScale.toMatrixValue(4), 1e-12) // direita mais importante
        assertEquals(1.0 / 9, SaatyScale.toMatrixValue(99), 1e-12) // limitado a 9
    }

    @Test
    fun `valor da matriz vira posicao do controle`() {
        for (p in SaatyScale.MIN_POSITION..SaatyScale.MAX_POSITION) {
            assertEquals(p, SaatyScale.fromMatrixValue(SaatyScale.toMatrixValue(p)))
        }
        assertEquals(-2, SaatyScale.fromMatrixValue(3.0))
        assertEquals(2, SaatyScale.fromMatrixValue(0.3333333333))
    }

    @Test
    fun `rotulos seguem o prototipo`() {
        assertEquals("1: Igual importância", SaatyScale.label(0))
        assertEquals("2: Entre igual e um pouco mais", SaatyScale.label(-1))
        assertEquals("3: Um pouco mais importante", SaatyScale.label(2))
        assertEquals("5: Bem mais importante", SaatyScale.label(-4))
        assertEquals(listOf(9, 7, 5, 3, 1, 3, 5, 7, 9), SaatyScale.TICK_LABELS)
    }
}
