package br.ufu.techversus.data

import br.ufu.techversus.model.Category
import br.ufu.techversus.model.DataOrigin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class DefaultCatalogRepositoryTest {

    private val localData = listOf(Category(id = "local", name = "Local", criteria = emptyList(), products = emptyList()))
    private val remoteData = listOf(Category(id = "remota", name = "Remota", criteria = emptyList(), products = emptyList()))

    private val local = object : LocalCatalogDataSource {
        override suspend fun loadCategories() = localData
    }

    private class FakeRemote(
        var stored: List<Category> = emptyList(),
        val fail: Boolean = false,
        val hang: Boolean = false,
    ) : RemoteCatalogDataSource {
        var seeded = false
        override suspend fun fetchCategories(): List<Category> {
            if (hang) awaitCancellation()
            if (fail) error("sem conexão")
            return stored
        }
        override suspend fun seed(categories: List<Category>) {
            seeded = true
            stored = categories
        }
    }

    private fun repo(remote: RemoteCatalogDataSource?, seed: Boolean = false) =
        DefaultCatalogRepository(local, remote, seed, remoteTimeoutMillis = 200, ioDispatcher = Dispatchers.Unconfined)

    @Test
    fun `sem Firebase configurado usa os dados locais`() = runTest {
        val catalog = repo(remote = null).loadCatalog()
        assertEquals(DataOrigin.LOCAL, catalog.origin)
        assertEquals(localData, catalog.categories)
        assertNotNull(catalog.fallbackReason)
    }

    @Test
    fun `com Firebase disponivel usa os dados remotos`() = runTest {
        val catalog = repo(FakeRemote(stored = remoteData)).loadCatalog()
        assertEquals(DataOrigin.FIREBASE, catalog.origin)
        assertEquals(remoteData, catalog.categories)
    }

    @Test
    fun `erro no Firebase cai para os dados locais`() = runTest {
        val catalog = repo(FakeRemote(fail = true)).loadCatalog()
        assertEquals(DataOrigin.LOCAL, catalog.origin)
        assertEquals(localData, catalog.categories)
    }

    @Test
    fun `Firebase sem resposta cai para os dados locais por tempo esgotado`() = runTest {
        val catalog = repo(FakeRemote(hang = true)).loadCatalog()
        assertEquals(DataOrigin.LOCAL, catalog.origin)
        assertEquals("O Firebase não respondeu a tempo (sem conexão?).", catalog.fallbackReason)
    }

    @Test
    fun `Firestore vazio e populado com os dados locais`() = runTest {
        val remote = FakeRemote()
        val catalog = repo(remote, seed = true).loadCatalog()
        assertEquals(true, remote.seeded)
        assertEquals(DataOrigin.FIREBASE, catalog.origin)
        assertEquals(localData, catalog.categories)
    }

    @Test
    fun `Firestore vazio sem permissao de popular usa os dados locais`() = runTest {
        val catalog = repo(FakeRemote(), seed = false).loadCatalog()
        assertEquals(DataOrigin.LOCAL, catalog.origin)
    }
}
