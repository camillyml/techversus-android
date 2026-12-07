package br.ufu.techversus.data

import br.ufu.techversus.data.remote.FirestoreMapper
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class FirestoreMapperTest {

    private val categories = CatalogJsonParser.parse(
        listOf(File("src/main/assets/dados-categorias-ahp-topsis.json"), File("app/src/main/assets/dados-categorias-ahp-topsis.json"))
            .first { it.exists() }.readText(),
    )

    @Test
    fun `ida e volta pelo formato do Firestore preserva os dados`() {
        categories.forEachIndexed { i, original ->
            val products = original.products.mapIndexed { pi, p ->
                FirestoreMapper.productFromMap(p.id, FirestoreMapper.productToMap(p, pi + 1))
            }
            val map = FirestoreMapper.categoryToMap(original, i + 1)
            val restored = FirestoreMapper.categoryFromMap(original.id, map, products)
            assertEquals(original, restored)
            assertEquals(i + 1, FirestoreMapper.orderOf(map))
        }
    }

    @Test
    fun `numeros inteiros do Firestore (Long) viram Double`() {
        val p = FirestoreMapper.productFromMap("x", mapOf("name" to "X", "values" to mapOf("price" to 15000L, "weight" to 2.4)))
        assertEquals(15000.0, p.values["price"]!!, 0.0)
        assertEquals(2.4, p.values["weight"]!!, 0.0)
    }

    @Test
    fun `matriz achatada volta a ser quadrada`() {
        assertEquals(listOf(listOf(1.0, 2.0), listOf(0.5, 1.0)), FirestoreMapper.unflatten(listOf(1.0, 2.0, 0.5, 1.0)))
        assertEquals(emptyList<List<Double>>(), FirestoreMapper.unflatten(listOf(1.0, 2.0, 3.0)))
    }
}
