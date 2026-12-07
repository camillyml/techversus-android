package br.ufu.techversus.data.remote

import br.ufu.techversus.data.RemoteCatalogDataSource
import br.ufu.techversus.model.Category
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await

/**
 * Lê (e, se necessário, popula) as categorias no Cloud Firestore.
 *
 * Requisições feitas:
 * - `GET categories` (todas as categorias);
 * - `GET categories/{id}/products` para cada categoria, em paralelo.
 */
class FirestoreCatalogDataSource(
    private val db: FirebaseFirestore,
) : RemoteCatalogDataSource {

    override suspend fun fetchCategories(): List<Category> = coroutineScope {
        val categoryDocs = db.collection(CATEGORIES).get().await().documents
            .sortedBy { FirestoreMapper.orderOf(it.data.orEmpty()) }

        categoryDocs.map { doc ->
            async {
                val products = doc.reference.collection(PRODUCTS).get().await().documents
                    .sortedBy { FirestoreMapper.orderOf(it.data.orEmpty()) }
                    .map { FirestoreMapper.productFromMap(it.id, it.data.orEmpty()) }
                FirestoreMapper.categoryFromMap(doc.id, doc.data.orEmpty(), products)
            }
        }.awaitAll()
    }

    override suspend fun seed(categories: List<Category>) {
        val batch = db.batch()
        categories.forEachIndexed { ci, category ->
            val categoryRef = db.collection(CATEGORIES).document(category.id)
            batch.set(categoryRef, FirestoreMapper.categoryToMap(category, ci + 1))
            category.products.forEachIndexed { pi, product ->
                batch.set(
                    categoryRef.collection(PRODUCTS).document(product.id),
                    FirestoreMapper.productToMap(product, pi + 1),
                )
            }
        }
        batch.commit().await()
    }

    companion object {
        const val CATEGORIES = "categories"
        const val PRODUCTS = "products"
    }
}
