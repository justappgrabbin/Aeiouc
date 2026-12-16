package com.example.axios.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ConstituentEntity::class,
        ProductionRuleEntity::class,
        TwinProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AxiosDatabase : RoomDatabase() {
    abstract fun axiosDao(): AxiosDao

    companion object {
        @Volatile
        private var instance: AxiosDatabase? = null

        fun getInstance(context: Context): AxiosDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AxiosDatabase::class.java,
                    "axios_computer.db"
                ).build().also { instance = it }
            }
        }
    }
}
