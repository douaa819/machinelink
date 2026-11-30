package fr.paris8.machinelink.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [
        MachineEntity::class,
        MesureEntity::class,
        AlerteEntity::class,
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun machineDao(): MachineDao
    abstract fun mesureDao(): MesureDao
    abstract fun alerteDao(): AlerteDao
}
