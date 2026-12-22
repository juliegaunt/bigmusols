package io.github.juliegaunt.bigmusols.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EquipmentEntity::class,
        WeightEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BigMusolsDatabase : RoomDatabase() {

    abstract fun equipmentDao(): EquipmentDao

    companion object {
        const val FILE_NAME = "bigmusols.db"

        fun build(context: Context): BigMusolsDatabase =
            Room.databaseBuilder(context, BigMusolsDatabase::class.java, FILE_NAME).build()
    }
}
