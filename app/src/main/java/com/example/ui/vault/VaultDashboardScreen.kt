package com.example.ui.vault

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.ClonedAppEntity
import com.example.data.IntruderLogEntity
import com.example.data.LockedAppEntity
import com.example.data.VaultMediaEntity
import com.example.data.VaultNoteEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultDashboardScreen(
    isDecoy: Boolean,
    notes: List<VaultNoteEntity>,
    mediaList: List<VaultMediaEntity>,
    intruderLogs: List<IntruderLogEntity>,
    lockedApps: List<LockedAppEntity>,
    clonedApps: List<ClonedAppEntity>,
    secretPin: String,
    decoyPin: String,
    onAddNote: (String, String, String) -> Unit,
    onDeleteNote: (VaultNoteEntity) -> Unit,
    onAddMedia: (String, String) -> Unit,
    onDeleteMedia: (VaultMediaEntity) -> Unit,
    onClearLogs: () -> Unit,
    onToggleLock: (LockedAppEntity) -> Unit,
    onToggleHide: (LockedAppEntity) -> Unit,
    onAddClone: (String, String, String, Int) -> Unit,
    onDeleteClone: (ClonedAppEntity) -> Unit,
    onUpdateSecretPin: (String) -> Unit,
    onUpdateDecoyPin: (String) -> Unit,
    onLockVault: () -> Unit,
    initialTab: Int = 0
) {
    val tabs = if (isDecoy) {
        listOf("Photos", "Notes", "Clones")
    } else {
        listOf("Photos", "Notes", "Apps", "Clones", "Intruders", "Settings")
    }
    var selectedTab by remember(isDecoy, initialTab) {
        mutableIntStateOf(initialTab.coerceIn(tabs.indices))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isDecoy) "Decoy Vault" else "Secure Vault") },
                actions = {
                    IconButton(onClick = onLockVault) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = "Lock Vault")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            when (title) {
                                "Photos" -> Icon(Icons.Default.Image, contentDescription = title)
                                "Notes" -> Icon(Icons.Default.Note, contentDescription = title)
                                "Apps" -> Icon(Icons.Default.Apps, contentDescription = title)
                                "Clones" -> Icon(Icons.Default.Layers, contentDescription = title)
                                "Intruders" -> Icon(Icons.Default.Security, contentDescription = title)
                                "Settings" -> Icon(Icons.Default.Settings, contentDescription = title)
                            }
                        },
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (tabs[selectedTab]) {
                "Photos" -> PrivatePhotosScreen(
                    mediaList = mediaList,
                    onAddMedia = onAddMedia,
                    onDeleteMedia = onDeleteMedia
                )
                "Notes" -> SecretNotesScreen(
                    notes = notes,
                    onAddNote = onAddNote,
                    onDeleteNote = onDeleteNote
                )
                "Apps" -> AppHiderScreen(
                    lockedApps = lockedApps,
                    onToggleLock = onToggleLock,
                    onToggleHide = onToggleHide
                )
                "Clones" -> AppClonerScreen(
                    clonedApps = clonedApps,
                    onAddClone = onAddClone,
                    onDeleteClone = onDeleteClone
                )
                "Intruders" -> IntruderLogScreen(
                    logs = intruderLogs,
                    onClearLogs = onClearLogs
                )
                "Settings" -> VaultSettingsScreen(
                    currentSecretPin = secretPin,
                    currentDecoyPin = decoyPin,
                    onUpdateSecretPin = onUpdateSecretPin,
                    onUpdateDecoyPin = onUpdateDecoyPin
                )
            }
        }
    }
}
