package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VaultViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = VaultDatabase.getDatabase(application).vaultDao()
    private val prefs = VaultPreferences(application)

    val secretPin: StateFlow<String> = prefs.secretPinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "1234#")

    val decoyPin: StateFlow<String> = prefs.decoyPinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "0000#")

    val disguiseMode: StateFlow<String> = prefs.disguiseModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Dialer")

    val notes: StateFlow<List<VaultNoteEntity>> = dao.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mediaList: StateFlow<List<VaultMediaEntity>> = dao.getAllMedia()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val intruderLogs: StateFlow<List<IntruderLogEntity>> = dao.getAllIntruderLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lockedApps: StateFlow<List<LockedAppEntity>> = dao.getAllLockedApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clonedApps: StateFlow<List<ClonedAppEntity>> = dao.getAllClonedApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addNote(title: String, content: String, category: String) {
        viewModelScope.launch {
            dao.insertNote(VaultNoteEntity(title = title, content = content, category = category))
        }
    }

    fun deleteNote(note: VaultNoteEntity) {
        viewModelScope.launch {
            dao.deleteNote(note)
        }
    }

    fun addMedia(uri: String, title: String, mediaType: String = "IMAGE") {
        viewModelScope.launch {
            dao.insertMedia(VaultMediaEntity(uri = uri, title = title, mediaType = mediaType))
        }
    }

    fun deleteMedia(media: VaultMediaEntity) {
        viewModelScope.launch {
            dao.deleteMedia(media)
        }
    }

    fun logIntruder(pin: String) {
        viewModelScope.launch {
            dao.insertIntruderLog(IntruderLogEntity(enteredPin = pin, details = "Failed PIN entry attempt on dialer keypad"))
        }
    }

    fun clearIntruderLogs() {
        viewModelScope.launch {
            dao.clearIntruderLogs()
        }
    }

    fun toggleAppLock(app: LockedAppEntity) {
        viewModelScope.launch {
            dao.updateLockedApp(app.copy(isLocked = !app.isLocked))
        }
    }

    fun toggleAppHide(app: LockedAppEntity) {
        viewModelScope.launch {
            dao.updateLockedApp(app.copy(isHidden = !app.isHidden))
        }
    }

    fun addClonedApp(
        originalAppName: String,
        packageName: String,
        accountName: String,
        storageSizeMb: Int,
        virtualUserId: Int
    ) {
        viewModelScope.launch {
            val cloneIndex = (clonedApps.value
                .filter { it.packageName == packageName }
                .maxOfOrNull { it.cloneIndex } ?: 0) + 1
            dao.insertClonedApp(
                ClonedAppEntity(
                    originalAppName = originalAppName,
                    packageName = packageName,
                    cloneIndex = cloneIndex,
                    accountName = accountName,
                    storageSizeMb = storageSizeMb,
                    virtualUserId = virtualUserId
                )
            )
        }
    }

    fun deleteClonedApp(clonedApp: ClonedAppEntity) {
        viewModelScope.launch {
            dao.deleteClonedApp(clonedApp)
        }
    }

    fun updateSecretPin(newPin: String) {
        viewModelScope.launch {
            prefs.saveSecretPin(newPin)
        }
    }

    fun updateDecoyPin(newPin: String) {
        viewModelScope.launch {
            prefs.saveDecoyPin(newPin)
        }
    }

    fun updateDisguiseMode(mode: String) {
        viewModelScope.launch {
            prefs.saveDisguiseMode(mode)
        }
    }
}
