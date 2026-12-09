package com.example.aggloggen

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch


// ViewModeln äger listan med äggregistreringar
class EggEntryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = EggEntryDatabase.get(application).eggEntryDao()


    // Hämtar äggregistreringar från databasen
    val eggEntries = dao.getAll().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )


    // Sparar en äggregistrering i databasen
    fun addEggEntry(eggEntry: EggEntry) {
        viewModelScope.launch {
            dao.insert(eggEntry)
        }
    }
    }
