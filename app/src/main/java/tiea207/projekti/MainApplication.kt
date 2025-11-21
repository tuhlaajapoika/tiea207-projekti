package tiea207.projekti

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * An application class that is instantiated by the Android OS.
 * Lives for the entire duration of the application process.
 *
 * The main purpose is to initialise the dependency container.
 */
@HiltAndroidApp
class MainApplication : Application()