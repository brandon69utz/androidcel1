package com.example.pro1

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Database
import androidx.room.RoomDatabase

@Entity(tableName = "sensor_data")
data class SensorRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String,
    val value: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface SensorDao {
    @Insert
    suspend fun insert(record: SensorRecord)

    @Query("SELECT * FROM sensor_data ORDER BY timestamp DESC")
    suspend fun getAll(): List<SensorRecord>
}

@Database(entities = [SensorRecord::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sensorDao(): SensorDao
}
