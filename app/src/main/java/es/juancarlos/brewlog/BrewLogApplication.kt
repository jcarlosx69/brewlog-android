package es.juancarlos.brewlog

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BrewLogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}