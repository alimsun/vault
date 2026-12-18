package com.example

import android.app.admin.DevicePolicyManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.dialer.DialerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.vault.VaultDashboardScreen
import com.example.viewmodel.VaultViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: VaultViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val isManagedProfile = getSystemService(DevicePolicyManager::class.java)
            .isProfileOwnerApp(packageName)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember {
                        mutableStateOf<AppScreen>(
                            if (isManagedProfile) AppScreen.Vault else AppScreen.Dialer
                        )
                    }

                    val secretPin by viewModel.secretPin.collectAsState()
                    val decoyPin by viewModel.decoyPin.collectAsState()
                    val notes by viewModel.notes.collectAsState()
                    val mediaList by viewModel.mediaList.collectAsState()
                    val intruderLogs by viewModel.intruderLogs.collectAsState()
                    val lockedApps by viewModel.lockedApps.collectAsState()
                    val clonedApps by viewModel.clonedApps.collectAsState()

                    when (currentScreen) {
                        AppScreen.Dialer -> DialerScreen(
                            secretPin = secretPin,
                            decoyPin = decoyPin,
                            onUnlockVault = { currentScreen = AppScreen.Vault },
                            onUnlockDecoyVault = { currentScreen = AppScreen.DecoyVault },
                            onIntruderAttempt = { pin -> viewModel.logIntruder(pin) }
                        )
                        AppScreen.Vault -> VaultDashboardScreen(
                            isDecoy = false,
                            notes = notes,
                            mediaList = mediaList,
                            intruderLogs = intruderLogs,
                            lockedApps = lockedApps,
                            clonedApps = clonedApps,
                            secretPin = secretPin,
                            decoyPin = decoyPin,
                            onAddNote = { title, content, cat -> viewModel.addNote(title, content, cat) },
                            onDeleteNote = { note -> viewModel.deleteNote(note) },
                            onAddMedia = { uri, title -> viewModel.addMedia(uri, title) },
                            onDeleteMedia = { media -> viewModel.deleteMedia(media) },
                            onClearLogs = { viewModel.clearIntruderLogs() },
                            onToggleLock = { app -> viewModel.toggleAppLock(app) },
                            onToggleHide = { app -> viewModel.toggleAppHide(app) },
                            onAddClone = { appName, pkg, account, storage -> viewModel.addClonedApp(appName, pkg, account, storage) },
                            onDeleteClone = { clone -> viewModel.deleteClonedApp(clone) },
                            onUpdateSecretPin = { pin -> viewModel.updateSecretPin(pin) },
                            onUpdateDecoyPin = { pin -> viewModel.updateDecoyPin(pin) },
                            onLockVault = { currentScreen = AppScreen.Dialer },
                            initialTab = if (isManagedProfile) 3 else 0
                        )
                        AppScreen.DecoyVault -> VaultDashboardScreen(
                            isDecoy = true,
                            notes = notes,
                            mediaList = mediaList,
                            intruderLogs = intruderLogs,
                            lockedApps = lockedApps,
                            clonedApps = clonedApps,
                            secretPin = secretPin,
                            decoyPin = decoyPin,
                            onAddNote = { title, content, cat -> viewModel.addNote(title, content, cat) },
                            onDeleteNote = { note -> viewModel.deleteNote(note) },
                            onAddMedia = { uri, title -> viewModel.addMedia(uri, title) },
                            onDeleteMedia = { media -> viewModel.deleteMedia(media) },
                            onClearLogs = { viewModel.clearIntruderLogs() },
                            onToggleLock = { app -> viewModel.toggleAppLock(app) },
                            onToggleHide = { app -> viewModel.toggleAppHide(app) },
                            onAddClone = { appName, pkg, account, storage -> viewModel.addClonedApp(appName, pkg, account, storage) },
                            onDeleteClone = { clone -> viewModel.deleteClonedApp(clone) },
                            onUpdateSecretPin = { pin -> viewModel.updateSecretPin(pin) },
                            onUpdateDecoyPin = { pin -> viewModel.updateDecoyPin(pin) },
                            onLockVault = { currentScreen = AppScreen.Dialer }
                        )
                    }
                }
            }
        }
    }
}

sealed class AppScreen {
    object Dialer : AppScreen()
    object Vault : AppScreen()
    object DecoyVault : AppScreen()
}
