package com.example.aggloggen

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow


// ViewModeln äger listan med äggregistreringar
class EggEntryViewModel : ViewModel() {

    val eggEntries = MutableStateFlow(listOf<EggEntry>())

    // Lägger till en ny äggregistrering i listan
    fun addEggEntry(eggEntry: EggEntry) {
        eggEntries.value = eggEntries.value + eggEntry
    }
}