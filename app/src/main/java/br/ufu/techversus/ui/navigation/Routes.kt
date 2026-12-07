package br.ufu.techversus.ui.navigation

/** Rotas do NavHost (mapa de navegação do relatório da Etapa 1). */
object Routes {
    const val SPLASH = "splash"
    const val CATEGORIES = "categories"
    const val PRODUCTS = "products/{categoryId}"
    const val PRODUCT_DETAIL = "product/{categoryId}/{productId}"
    const val AHP = "ahp"
    const val VALUES = "values/{index}"
    const val SUMMARY = "summary"
    const val RANKING = "ranking"
    const val ANALYSIS = "analysis"

    const val ARG_CATEGORY_ID = "categoryId"
    const val ARG_PRODUCT_ID = "productId"
    const val ARG_INDEX = "index"

    fun products(categoryId: String) = "products/$categoryId"
    fun productDetail(categoryId: String, productId: String) = "product/$categoryId/$productId"
    fun values(index: Int) = "values/$index"
}
