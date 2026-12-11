package app.rostro

import android.app.Application
import app.rostro.di.AppContainer

class RostroApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
