package com.example.aggloggen

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow



class EggEntryViewModel(application: Application) : AndroidViewModel(application) {

    // Hämtar DAO från databasen
    private val dao = EggEntryDatabase.get(application).eggEntryDao()

    // Hämtar äggregistreringar från databasen
    val eggEntries = dao.getAll().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    // Sparar en äggregistrering
    fun addEggEntry(eggEntry: EggEntry) {
        viewModelScope.launch {
            dao.insert(eggEntry)
        }
    }
    // Hämtar en specifik äggregistrering från databasen
    fun getEggEntry(id: Int): Flow<EggEntry?> = dao.getById(id)

    // Sparar ändringar i en befintlig äggregistrering
    fun updateEggEntry(eggEntry: EggEntry) {
        viewModelScope.launch {
            dao.update(eggEntry)
        }
    }

    // Tar bort en äggregistrering
    fun deleteEggEntry(eggEntry: EggEntry) {
        viewModelScope.launch {
            dao.delete(eggEntry)
        }
    }

    // Ökar antalet ägg med ett
    fun incrementEggCount(id: Int) {
        viewModelScope.launch {
            dao.incrementEggCount(id)
        }
    }
}