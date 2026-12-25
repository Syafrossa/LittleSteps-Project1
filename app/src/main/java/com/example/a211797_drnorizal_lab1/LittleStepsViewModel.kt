package com.example.a211797_drnorizal_lab1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class LittleStepsViewModel : ViewModel() {

    var childProfile by mutableStateOf(ChildProfile())
        private set

    // Save the child's name
    fun saveName(newName: String) {
        val cleanName = newName.trim()

        if (cleanName.isNotEmpty()) {
            childProfile = childProfile.copy(
                name = cleanName,
                isGuest = false
            )
        }
    }

    // Continue without entering a name
    fun continueAsGuest() {
        childProfile = childProfile.copy(
            name = "",
            isGuest = true
        )
    }

    // Store the selected learning module
    fun selectModule(module: String) {
        childProfile = childProfile.copy(
            selectedModule = module
        )
    }
}
