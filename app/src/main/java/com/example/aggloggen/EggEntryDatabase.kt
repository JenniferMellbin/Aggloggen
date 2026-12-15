package com.example.aggloggen

import android.content.Context
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import androidx.room.Update



// Tabellen med äggregistreringar
@Entity(tableName = "egg_entries")
data class EggEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val eggCount: Int,
    val notes: String = ""
)

// Funktioner för att läsa och skriva i databasen
@Dao
interface EggEntryDao {

    // Hämtar registreringar med senaste datum först
    @Query("SELECT * FROM egg_entries ORDER BY date DESC")
    fun getAll(): Flow<List<EggEntry>>

    // Lägger till en äggregistrering
    @Insert
    suspend fun insert(eggEntry: EggEntry)

    // Hämtar en specifik äggregistrering med hjälp av dess id
    @Query("SELECT * FROM egg_entries WHERE id = :id")
    fun getById(id: Int): Flow<EggEntry?>

    // Uppdaterar en befintlig äggregistrering
    @Update
    suspend fun update(eggEntry: EggEntry)


    // Tar bort en äggregistrering
    @Delete
    suspend fun delete(eggEntry: EggEntry)

    // Ökar antalet ägg med ett
    @Query("UPDATE egg_entries SET eggCount = eggCount + 1 WHERE id = :id")
    suspend fun incrementEggCount(id: Int)
}

// Databasen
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