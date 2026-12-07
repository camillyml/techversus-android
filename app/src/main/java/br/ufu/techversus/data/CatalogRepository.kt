package br.ufu.techversus.data

import br.ufu.techversus.model.Catalog
import br.ufu.techversus.model.Category
import br.ufu.techversus.model.DataOrigin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/** Fonte dos dados embutidos no app (arquivo JSON em assets). */
interface LocalCatalogDataSource {
    suspend fun loadCategories(): List<Category>
}

/** Fonte remota (Firebase Cloud Firestore). */
interface RemoteCatalogDataSource {
    suspend fun fetchCategories(): List<Category>

    /** Grava as categorias na base remota (usado para popular um Firestore vazio). */
    suspend fun seed(categories: List<Category>)
}

/** Ponto único de acesso aos dados para o ViewModel. */
interface CatalogRepository {
    suspend fun loadCatalog(): Catalog
}

/**
 * Busca as categorias no Firebase e, se ele não estiver configurado, estiver vazio
 * ou sem conexão, usa os dados locais. Assim o app sempre funciona na apresentação.
 *
 * @param remote null quando o projeto não tem google-services.json.
 * @param seedRemoteWhenEmpty se true e o Firestore estiver vazio, envia os dados locais para ele.
 */
class DefaultCatalogRepository(
    private val local: LocalCatalogDataSource,
    private val remote: RemoteCatalogDataSource?,
    private val seedRemoteWhenEmpty: Boolean = false,
    private val remoteTimeoutMillis: Long = 10_000,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : CatalogRepository {

    override suspend fun loadCatalog(): Catalog = withContext(ioDispatcher) {
        if (remote == null) {
            return@withContext Catalog(
                categories = local.loadCategories(),
                origin = DataOrigin.LOCAL,
                fallbackReason = "Firebase não configurado (falta o google-services.json).",
            )
        }
        try {
            var categories = withTimeout(remoteTimeoutMillis) { remote.fetchCategories() }
            if (categories.isEmpty() && seedRemoteWhenEmpty) {
                val localCategories = local.loadCategories()
                withTimeout(remoteTimeoutMillis) { remote.seed(localCategories) }
                categories = withTimeout(remoteTimeoutMillis) { remote.fetchCategories() }
            }
            if (categories.isNotEmpty()) {
                Catalog(categories, DataOrigin.FIREBASE)
            } else {
                Catalog(local.loadCategories(), DataOrigin.LOCAL, "A coleção \"categories\" do Firestore está vazia.")
            }
        } catch (e: Exception) {
            if (e is CancellationException && e !is TimeoutCancellationException) throw e
            val reason = if (e is TimeoutCancellationException) {
                "O Firebase não respondeu a tempo (sem conexão?)."
            } else {
                "Não foi possível ler o Firebase: ${e.message ?: e::class.simpleName}"
            }
            Catalog(local.loadCategories(), DataOrigin.LOCAL, reason)
        }
    }
}
