package com.example.aggloggen

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow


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