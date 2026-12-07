package br.ufu.techversus.data

import br.ufu.techversus.data.dto.CatalogDto
import br.ufu.techversus.data.dto.toDomain
import br.ufu.techversus.model.Category
import com.google.gson.Gson

/** Lê o JSON de categorias (estrutura do enunciado) com o Gson. */
object CatalogJsonParser {
    private val gson = Gson()

    fun parse(json: String): List<Category> {
        val dto = gson.fromJson(json, CatalogDto::class.java) ?: return emptyList()
        return dto.categories.orEmpty().mapIndexed { i, c -> c.toDomain(i) }
    }
}
