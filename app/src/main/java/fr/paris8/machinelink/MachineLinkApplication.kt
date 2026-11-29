package fr.paris8.machinelink

import android.app.Application
import fr.paris8.machinelink.data.AppContainer

class MachineLinkApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
