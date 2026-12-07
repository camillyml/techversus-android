package br.ufu.techversus.data

import br.ufu.techversus.engine.AhpEngine
import br.ufu.techversus.model.TipoCriterio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogJsonParserTest {

    private fun assetJson(): String {
        // Os testes unitários rodam a partir da pasta do módulo (app/).
        val candidates = listOf(
            File("src/main/assets/dados-categorias-ahp-topsis.json"),
            File("app/src/main/assets/dados-categorias-ahp-topsis.json"),
        )
        return candidates.first { it.exists() }.readText()
    }

    @Test
    fun `arquivo local tem as duas categorias com 5 criterios e 4 produtos`() {
        val categories = CatalogJsonParser.parse(assetJson())
        assertEquals(listOf("notebooks_corporativos", "smartphones_premium"), categories.map { it.id })
        categories.forEach { c ->
            assertEquals(5, c.criteria.size)
            assertEquals(4, c.products.size)
            assertEquals(5, c.pairwiseMatrix.size)
            // todo produto tem valor para todos os critérios
            c.products.forEach { p -> c.criteria.forEach { cr -> assertTrue("${p.id}/${cr.id}", p.values.containsKey(cr.id)) } }
            // a matriz padrão é recíproca e consistente
            assertTrue(AhpEngine.calculate(c.pairwiseMatrix).isConsistent)
        }
    }

    @Test
    fun `tipos de criterio dos notebooks seguem o enunciado`() {
        val notebooks = CatalogJsonParser.parse(assetJson()).first()
        val types = notebooks.criteria.associate { it.id to it.type }
        assertEquals(TipoCriterio.CUSTO, types["price"])
        assertEquals(TipoCriterio.BENEFICIO, types["performance"])
        assertEquals(TipoCriterio.BENEFICIO, types["battery"])
        assertEquals(TipoCriterio.CUSTO, types["weight"])
        assertEquals(TipoCriterio.BENEFICIO, types["quality"])
        assertEquals(15000.0, notebooks.products.first().values["price"]!!, 0.0)
    }

    @Test
    fun `campos ausentes recebem valores padrao`() {
        val json = """{ "categories": [ { "name": "X", "criteria": [ { "name": "Preço", "type": "custo" } ], "products": [ { "values": { "c1": 10 } } ] } ] }"""
        val c = CatalogJsonParser.parse(json).single()
        assertEquals("categoria_1", c.id)
        assertEquals("c1", c.criteria.single().id)
        assertEquals(TipoCriterio.CUSTO, c.criteria.single().type)
        assertEquals("Produto 1", c.products.single().name)
        assertEquals(10.0, c.products.single().values["c1"]!!, 0.0)
    }
}
