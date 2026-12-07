package br.ufu.techversus.data.dto

import br.ufu.techversus.model.Category
import br.ufu.techversus.model.Criterion
import br.ufu.techversus.model.Product
import br.ufu.techversus.model.TipoCriterio

/*
 * Objetos de transferência (DTO) do arquivo JSON de categorias.
 *
 * Estrutura sugerida no enunciado (dados-categorias-ahp-topsis.json):
 * { "categories": [ { id, name, description, criteria[], pairwiseMatrix[][], products[] } ] }
 *
 * Todos os campos são anuláveis porque o Gson não respeita a nulidade do Kotlin.
 * A conversão para o modelo do app (com valores padrão) fica em toDomain().
 */

data class CatalogDto(
    val categories: List<CategoryDto>? = null,
)

data class CategoryDto(
    val id: String? = null,
    val name: String? = null,
    val description: String? = null,
    val tag: String? = null,
    val icon: String? = null,
    val criteria: List<CriterionDto>? = null,
    val pairwiseMatrix: List<List<Double>>? = null,
    val products: List<ProductDto>? = null,
)

data class CriterionDto(
    val id: String? = null,
    val name: String? = null,
    val fullName: String? = null,
    val shortName: String? = null,
    val description: String? = null,
    val type: String? = null,
    val unit: String? = null,
    val unitShort: String? = null,
    val prefix: String? = null,
    val suffix: String? = null,
    val icon: String? = null,
    val decimals: Int? = null,
    val step: Double? = null,
    val minValue: Double? = null,
    val maxValue: Double? = null,
)

data class ProductDto(
    val id: String? = null,
    val name: String? = null,
    val subtitle: String? = null,
    val model: String? = null,
    val manufacturer: String? = null,
    val summary: String? = null,
    val description: String? = null,
    val highlights: String? = null,
    val imageUrl: String? = null,
    val values: Map<String, Double>? = null,
)

/** Converte "CUSTO"/"cost"/"BENEFICIO"/"benefit" (sem diferenciar maiúsculas) no enum. */
fun parseCriterionType(raw: String?): TipoCriterio = when (raw?.trim()?.uppercase()) {
    "CUSTO", "COST" -> TipoCriterio.CUSTO
    else -> TipoCriterio.BENEFICIO
}

fun CriterionDto.toDomain(index: Int): Criterion {
    val resolvedName = name ?: "Critério ${index + 1}"
    return Criterion(
        id = id ?: "c${index + 1}",
        name = resolvedName,
        fullName = fullName ?: resolvedName,
        shortName = shortName ?: resolvedName,
        description = description.orEmpty(),
        type = parseCriterionType(type),
        unit = unit.orEmpty(),
        unitShort = unitShort ?: unit.orEmpty(),
        prefix = prefix.orEmpty(),
        suffix = suffix.orEmpty(),
        icon = icon.orEmpty(),
        decimals = decimals ?: 0,
        step = step ?: 1.0,
        minValue = minValue,
        maxValue = maxValue,
    )
}

fun ProductDto.toDomain(index: Int): Product = Product(
    id = id ?: "p${index + 1}",
    name = name ?: "Produto ${index + 1}",
    subtitle = subtitle.orEmpty(),
    model = model.orEmpty(),
    manufacturer = manufacturer.orEmpty(),
    summary = summary.orEmpty(),
    description = description.orEmpty(),
    highlights = highlights.orEmpty(),
    imageUrl = imageUrl.orEmpty(),
    values = values.orEmpty(),
)

fun CategoryDto.toDomain(index: Int): Category = Category(
    id = id ?: "categoria_${index + 1}",
    name = name ?: "Categoria ${index + 1}",
    description = description.orEmpty(),
    tag = tag.orEmpty(),
    icon = icon.orEmpty(),
    criteria = criteria.orEmpty().mapIndexed { i, c -> c.toDomain(i) },
    products = products.orEmpty().mapIndexed { i, p -> p.toDomain(i) },
    pairwiseMatrix = pairwiseMatrix.orEmpty(),
)
