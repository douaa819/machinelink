package fr.paris8.machinelink.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import fr.paris8.machinelink.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

object AppContainer {

    private var database: AppDatabase? = null
    private var appContext: Context? = null

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val machineRepository: MachineRepository by lazy {
        val db = checkNotNull(database) {
            "AppContainer n'a pas été initialisé. Appeler AppContainer.init(context) dans Application.onCreate()."
        }
        val context = checkNotNull(appContext) {
            "AppContainer n'a pas été initialisé. Appeler AppContainer.init(context) dans Application.onCreate()."
        }
        RoomMachineRepository(
            machineDao = db.machineDao(),
            mesureDao = db.mesureDao(),
            alerteDao = db.alerteDao(),
            notificationManager = MachineNotificationManager(context),
            context = context,
            scope = applicationScope
        )
    }

    fun init(context: Context) {
        if (database == null) {
            synchronized(this) {
                if (database == null) {
                    val applicationContext = context.applicationContext
                    appContext = applicationContext
                    database = Room.databaseBuilder<AppDatabase>(
                        context = applicationContext,
                        name = "machinelink.db"
                    )
                    .setDriver(AndroidSQLiteDriver())
                    .build()
                }
            }
        }
    }
}
