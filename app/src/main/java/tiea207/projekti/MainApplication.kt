package tiea207.projekti

import android.app.Application

// This class will be instantiated by the Android OS itself.
class MainApplication : Application() {
    // This container will be created once and live for the entire duration of the application process.
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        // Initialize the dependency container.
        container = AppContainerImpl(this)
    }
}