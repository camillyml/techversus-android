package br.ufu.techversus.data.remote

import br.ufu.techversus.data.dto.parseCriterionType
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.Criterion
import br.ufu.techversus.model.Product
import br.ufu.techversus.model.TipoCriterio
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Conversão entre os documentos do Firestore (mapas) e o modelo do app.
 *
 * Estrutura no Firestore:
 * - coleção `categories`, um documento por categoria:
 *   `{ name, description, tag, icon, order, criteria: [ {...} ], pairwiseMatrix: [n·n números] }`
 * - subcoleção `categories/{id}/products`, um documento por produto:
 *   `{ name, subtitle, model, manufacturer, summary, description, highlights, imageUrl, order, values: { price: 15000, ... } }`
 *
 * O Firestore não aceita lista dentro de lista, por isso a matriz pareada é gravada "achatada"
 * (linha a linha). Fica separado do SDK do Firebase para poder ser testado na JVM.
 */
object FirestoreMapper {

    fun categoryFromMap(id: String, data: Map<String, Any?>, products: List<Product>): Category {
        val criteria = (data["criteria"] as? List<*>).orEmpty()
            .mapIndexedNotNull { i, item -> (item as? Map<*, *>)?.let { criterionFromMap(i, it) } }
        return Category(
            id = id,
            name = data.string("name") ?: id,
            description = data.string("description").orEmpty(),
            tag = data.string("tag").orEmpty(),
            icon = data.string("icon").orEmpty(),
            criteria = criteria,
            products = products,
            pairwiseMatrix = unflatten((data["pairwiseMatrix"] as? List<*>).orEmpty().mapNotNull { (it as? Number)?.toDouble() }),
        )
    }

    fun productFromMap(id: String, data: Map<String, Any?>): Product = Product(
        id = id,
        name = data.string("name") ?: id,
        subtitle = data.string("subtitle").orEmpty(),
        model = data.string("model").orEmpty(),
        manufacturer = data.string("manufacturer").orEmpty(),
        summary = data.string("summary").orEmpty(),
        description = data.string("description").orEmpty(),
        highlights = data.string("highlights").orEmpty(),
        imageUrl = data.string("imageUrl").orEmpty(),
        values = (data["values"] as? Map<*, *>).orEmpty()
            .mapNotNull { (k, v) -> if (k is String && v is Number) k to v.toDouble() else null }
            .toMap(),
    )

    /** Ordem de exibição gravada no documento (documentos sem o campo vão para o fim). */
    fun orderOf(data: Map<String, Any?>): Int = (data["order"] as? Number)?.toInt() ?: Int.MAX_VALUE

    fun categoryToMap(category: Category, order: Int): Map<String, Any?> = mapOf(
        "name" to category.name,
        "description" to category.description,
        "tag" to category.tag,
        "icon" to category.icon,
        "order" to order,
        "criteria" to category.criteria.map { criterionToMap(it) },
        "pairwiseMatrix" to category.pairwiseMatrix.flatten(),
    )

    fun productToMap(product: Product, order: Int): Map<String, Any?> = mapOf(
        "name" to product.name,
        "subtitle" to product.subtitle,
        "model" to product.model,
        "manufacturer" to product.manufacturer,
        "summary" to product.summary,
        "description" to product.description,
        "highlights" to product.highlights,
        "imageUrl" to product.imageUrl,
        "order" to order,
        "values" to product.values,
    )

    private fun criterionFromMap(index: Int, m: Map<*, *>): Criterion {
        val name = m.string("name") ?: "Critério ${index + 1}"
        val unit = m.string("unit").orEmpty()
        return Criterion(
            id = m.string("id") ?: "c${index + 1}",
            name = name,
            fullName = m.string("fullName") ?: name,
            shortName = m.string("shortName") ?: name,
            description = m.string("description").orEmpty(),
            type = parseCriterionType(m.string("type")),
            unit = unit,
            unitShort = m.string("unitShort") ?: unit,
            prefix = m.string("prefix").orEmpty(),
            suffix = m.string("suffix").orEmpty(),
            icon = m.string("icon").orEmpty(),
            decimals = (m["decimals"] as? Number)?.toInt() ?: 0,
            step = (m["step"] as? Number)?.toDouble() ?: 1.0,
            minValue = (m["minValue"] as? Number)?.toDouble(),
            maxValue = (m["maxValue"] as? Number)?.toDouble(),
        )
    }

    private fun criterionToMap(c: Criterion): Map<String, Any?> = mapOf(
        "id" to c.id,
        "name" to c.name,
        "fullName" to c.fullName,
        "shortName" to c.shortName,
        "description" to c.description,
        "type" to if (c.type == TipoCriterio.CUSTO) "CUSTO" else "BENEFICIO",
        "unit" to c.unit,
        "unitShort" to c.unitShort,
        "prefix" to c.prefix,
        "suffix" to c.suffix,
        "icon" to c.icon,
        "decimals" to c.decimals,
        "step" to c.step,
        "minValue" to c.minValue,
        "maxValue" to c.maxValue,
    )

    /** Lista com n·n números → matriz n × n (lista vazia ou tamanho inválido → matriz vazia). */
    fun unflatten(flat: List<Double>): List<List<Double>> {
        if (flat.isEmpty()) return emptyList()
        val n = sqrt(flat.size.toDouble()).roundToInt()
        if (n * n != flat.size) return emptyList()
        return flat.chunked(n)
    }

    private fun Map<*, *>.string(key: String): String? = this[key] as? String
}
