package fr.paris8.machinelink.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import fr.paris8.machinelink.data.local.AppDatabase

object AppContainer {

    private var database: AppDatabase? = null

    val machineRepository: MachineRepository by lazy {
        val db = checkNotNull(database) {
            "AppContainer n'a pas été initialisé. Appeler AppContainer.init(context) dans Application.onCreate()."
        }
        RoomMachineRepository(
            machineDao = db.machineDao(),
            mesureDao = db.mesureDao(),
            alerteDao = db.alerteDao()
        )
    }

    fun init(context: Context) {
        if (database == null) {
            synchronized(this) {
                if (database == null) {
                    database = Room.databaseBuilder<AppDatabase>(
                        context = context.applicationContext,
                        name = "machinelink.db"
                    )
                    .setDriver(AndroidSQLiteDriver())
                    .build()
                }
            }
        }
    }
}
