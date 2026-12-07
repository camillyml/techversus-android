package br.ufu.techversus

import android.app.Application
import br.ufu.techversus.di.AppContainer

/** Classe Application: guarda o contêiner de dependências. */
class TechVersusApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
