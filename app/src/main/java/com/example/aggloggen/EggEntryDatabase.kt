package com.example.aggloggen

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase



// Tabellen: en rad för varje äggregistrering
@Entity(tableName = "egg_entries")
data class EggEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val eggCount: Int
)

// Funktioner för att läsa och skriva i databasen
@Dao
interface EggEntryDao {

    // Hämtar alla äggregistreringar
    @Query("SELECT * FROM egg_entries")
    fun getAll(): Flow<List<EggEntry>>

    // Lägger till en äggregistrering
    @Insert
    suspend fun insert(eggEntry: EggEntry)
}
// Databasen: knyter ihop tabellen och frågorna
@Database(entities = [EggEntry::class], version = 1)
abstract class EggEntryDatabase : RoomDatabase() {

    abstract fun eggEntryDao(): EggEntryDao

    companion object {
        @Volatile
        private var instance: EggEntryDatabase? = null

        fun get(context: Context): EggEntryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EggEntryDatabase::class.java,
                    "egg_entries.db"
                ).build().also { instance = it }
            }
    }
}