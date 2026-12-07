package br.ufu.techversus.ui

import br.ufu.techversus.model.Criterion
import br.ufu.techversus.model.TipoCriterio
import br.ufu.techversus.ui.components.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormattersTest {

    @Test
    fun `formata no padrao brasileiro`() {
        assertEquals("15.000", Formatters.number(15000.0))
        assertEquals("2,4", Formatters.number(2.4, 1))
        assertEquals("8", Formatters.number(8.0, 1))
        assertEquals("0,62", Formatters.fixed(0.6177))
        assertEquals("35%", Formatters.percent(0.354))
    }

    @Test
    fun `valor com prefixo e sufixo do criterio`() {
        val price = Criterion(id = "price", name = "Preço", type = TipoCriterio.CUSTO, prefix = "R$ ")
        val quality = Criterion(id = "q", name = "Qualidade", type = TipoCriterio.BENEFICIO, suffix = "/10")
        assertEquals("R$ 15.000", Formatters.criterionValue(price, 15000.0))
        assertEquals("9/10", Formatters.criterionValue(quality, 9.0))
    }

    @Test
    fun `interpreta o que o usuario digita`() {
        assertEquals(15000.0, Formatters.parseInput("15.000", 0)!!, 0.0)
        assertEquals(15000.0, Formatters.parseInput("15000", 0)!!, 0.0)
        assertEquals(2.4, Formatters.parseInput("2,4", 1)!!, 1e-12)
        assertEquals(2.4, Formatters.parseInput("2.4", 1)!!, 1e-12)
        assertEquals(1234.5, Formatters.parseInput("1.234,5", 1)!!, 1e-12)
        assertNull(Formatters.parseInput("", 0))
        assertNull(Formatters.parseInput("abc", 1))
    }
}
