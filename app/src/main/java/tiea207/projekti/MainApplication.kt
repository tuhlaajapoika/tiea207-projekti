package tiea207.projekti

import android.app.Application

/**
 * An application class that is instantiated by the Android OS.
 * Lives for the entire duration of the application process.
 *
 * The main purpose is to initialise the dependency container.
 */
class MainApplication : Application() {
    // This container will be created once and live for the entire duration of the application process.
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        // Initialise the dependency container.
        container = AppContainerImpl(this)
    }
}