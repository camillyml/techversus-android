package br.ufu.techversus.data.local

import android.content.Context
import br.ufu.techversus.data.CatalogJsonParser
import br.ufu.techversus.data.LocalCatalogDataSource
import br.ufu.techversus.model.Category

/**
 * Lê as categorias do arquivo `assets/dados-categorias-ahp-topsis.json`.
 * É a cópia local dos dados: usada sem internet, sem Firebase configurado e para popular o Firestore.
 */
class AssetCatalogDataSource(
    private val context: Context,
    private val fileName: String = FILE_NAME,
) : LocalCatalogDataSource {

    override suspend fun loadCategories(): List<Category> {
        val json = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return CatalogJsonParser.parse(json)
    }

    companion object {
        const val FILE_NAME = "dados-categorias-ahp-topsis.json"
    }
}
