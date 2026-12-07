package br.ufu.techversus.model

/**
 * Natureza de um critério de avaliação.
 *
 * - [BENEFICIO]: quanto maior o valor, melhor (ex.: bateria, desempenho).
 * - [CUSTO]: quanto menor o valor, melhor (ex.: preço, peso).
 */
enum class TipoCriterio { BENEFICIO, CUSTO }

/**
 * Critério de avaliação de uma categoria (ex.: Preço, Bateria).
 *
 * Os campos de apresentação (unidade, passo, casas decimais) vêm da base de dados,
 * assim uma categoria nova não exige mudança de código.
 */
data class Criterion(
    val id: String,
    /** Nome curto usado nas comparações e nos pesos (ex.: "Desempenho"). */
    val name: String,
    /** Nome completo usado nos detalhes do produto (ex.: "Desempenho (CPU/RAM)"). */
    val fullName: String = name,
    /** Abreviação para cabeçalhos de tabela (ex.: "Desemp."). */
    val shortName: String = name,
    /** Frase de apoio exibida na tela de valores (ex.: "Valor de compra em reais"). */
    val description: String = "",
    val type: TipoCriterio,
    /** Unidade por extenso para títulos (ex.: "horas", "nota 1-10"). */
    val unit: String = "",
    /** Unidade curta para tabelas (ex.: "h", "1-10"). */
    val unitShort: String = unit,
    /** Texto antes do valor formatado (ex.: "R$ "). */
    val prefix: String = "",
    /** Texto depois do valor formatado (ex.: " kg", "/10"). */
    val suffix: String = "",
    /** Chave do ícone (price, performance, battery, weight, quality, camera, storage). */
    val icon: String = "",
    /** Casas decimais exibidas e aceitas na digitação. */
    val decimals: Int = 0,
    /** Incremento dos botões − e + na tela de valores. */
    val step: Double = 1.0,
    val minValue: Double? = null,
    val maxValue: Double? = null,
)

/** Produto (alternativa) avaliado dentro de uma categoria. */
data class Product(
    val id: String,
    /** Ex.: "Notebook A". */
    val name: String,
    /** Ex.: "Workstation". */
    val subtitle: String = "",
    val model: String = "",
    val manufacturer: String = "",
    /** Frase curta exibida na lista de produtos. */
    val summary: String = "",
    /** Texto exibido nos detalhes do produto. */
    val description: String = "",
    /** Linha de especificação (ex.: "16 núcleos · 64 GB RAM"). */
    val highlights: String = "",
    /** URL de uma foto. Vazio = ilustração padrão. */
    val imageUrl: String = "",
    /** Valor do produto em cada critério, indexado pelo id do critério. */
    val values: Map<String, Double> = emptyMap(),
) {
    /** "Notebook A · Workstation" */
    val displayName: String get() = if (subtitle.isBlank()) name else "$name · $subtitle"
}

/** Categoria de produtos com seus critérios, produtos e matriz de comparação padrão. */
data class Category(
    val id: String,
    val name: String,
    val description: String = "",
    /** Etiqueta do domínio (ex.: "TI / Hardware"). */
    val tag: String = "",
    /** Chave do ícone (laptop, smartphone, car, cloud). */
    val icon: String = "",
    val criteria: List<Criterion>,
    val products: List<Product>,
    /**
     * Matriz de comparação pareada inicial (n × n, escala de Saaty), na ordem de [criteria].
     * Vazia = todos os critérios com igual importância.
     */
    val pairwiseMatrix: List<List<Double>> = emptyList(),
)

/** Origem dos dados exibidos no app. */
enum class DataOrigin { FIREBASE, LOCAL }

/** Resultado da carga do catálogo pelo repositório. */
data class Catalog(
    val categories: List<Category>,
    val origin: DataOrigin,
    /** Motivo de ter usado os dados locais, quando o Firebase falhou. */
    val fallbackReason: String? = null,
)
