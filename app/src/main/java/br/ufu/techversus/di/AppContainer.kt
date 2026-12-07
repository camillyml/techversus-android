package br.ufu.techversus.di

import android.content.Context
import br.ufu.techversus.BuildConfig
import br.ufu.techversus.data.CatalogRepository
import br.ufu.techversus.data.DefaultCatalogRepository
import br.ufu.techversus.data.local.AssetCatalogDataSource
import br.ufu.techversus.data.remote.FirestoreCatalogDataSource
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Injeção de dependências manual (sem Hilt, para manter o projeto simples).
 * Cria o repositório uma única vez para o app inteiro.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    /** true quando o google-services.json foi adicionado e o Firebase inicializou. */
    val isFirebaseConfigured: Boolean =
        FirebaseApp.getApps(appContext).isNotEmpty() || FirebaseApp.initializeApp(appContext) != null

    val catalogRepository: CatalogRepository by lazy {
        DefaultCatalogRepository(
            local = AssetCatalogDataSource(appContext),
            remote = if (isFirebaseConfigured) FirestoreCatalogDataSource(FirebaseFirestore.getInstance()) else null,
            // Em builds de depuração, um Firestore vazio é populado com o JSON local na primeira execução.
            seedRemoteWhenEmpty = BuildConfig.DEBUG,
        )
    }
}
