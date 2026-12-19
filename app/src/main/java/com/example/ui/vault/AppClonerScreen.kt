package com.example.ui.vault

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import coil.compose.rememberAsyncImagePainter
import com.example.cloning.VirtualCloneEngine
import com.example.data.ClonedAppEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AppClonerScreen(
    clonedApps: List<ClonedAppEntity>,
    onAddClone: (String, String, String, Int, Int) -> Unit,
    onDeleteClone: (ClonedAppEntity) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }
    var selectedApp by remember { mutableStateOf<InstalledApp?>(null) }
    var isInstalling by remember { mutableStateOf(false) }
    val allocatedVirtualUserIds = remember { mutableStateListOf<Int>() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedApp = null
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Clone App")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Private App Copies",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Apps run inside Dialer Vault with separate virtual app data. Some apps may not support virtualized operation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (clonedApps.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Layers,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No virtual app copies yet")
                        Text(
                            "Tap + to select an installed app",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(clonedApps, key = { it.id }) { clone ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${clone.originalAppName} (Copy #${clone.cloneIndex})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "Virtual profile ${clone.virtualUserId} - ${clone.packageName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    try {
                                        if (!VirtualCloneEngine.launch(clone.packageName, clone.virtualUserId)) {
                                            Toast.makeText(
                                                context,
                                                "The virtual app could not be launched. Try removing and adding it again.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    } catch (error: Exception) {
                                        Toast.makeText(
                                            context,
                                            error.message ?: "Virtual app launch failed",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = "Launch ${clone.originalAppName}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    coroutineScope.launch {
                                        try {
                                            VirtualCloneEngine.uninstall(
                                                clone.packageName,
                                                clone.virtualUserId
                                            )
                                            onDeleteClone(clone)
                                            allocatedVirtualUserIds.remove(clone.virtualUserId)
                                        } catch (error: Exception) {
                                            Toast.makeText(
                                                context,
                                                error.message ?: "Could not remove virtual app",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remove ${clone.originalAppName}",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!isInstalling) showAddDialog = false
                },
                properties = DialogProperties(dismissOnBackPress = !isInstalling, dismissOnClickOutside = !isInstalling),
                title = { Text("Create virtual app copy") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showAppPicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isInstalling
                        ) {
                            Text(if (selectedApp == null) "Choose installed app" else "Change app")
                        }
                        selectedApp?.let { app ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = rememberAsyncImagePainter(app.icon),
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(app.name, style = MaterialTheme.typography.titleSmall)
                                    Text(app.packageName, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Text(
                            if (isInstalling) "Installing app into the private virtual space..."
                            else "The selected app will run in an isolated virtual app profile managed by Dialer Vault.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = selectedApp != null && !isInstalling,
                        onClick = {
                            val app = selectedApp ?: return@TextButton
                            val userId = firstAvailableVirtualUserId(clonedApps, allocatedVirtualUserIds)
                            allocatedVirtualUserIds.add(userId)
                            isInstalling = true
                            coroutineScope.launch {
                                try {
                                    VirtualCloneEngine.install(context, app.packageName, userId)
                                    onAddClone(
                                        app.name,
                                        app.packageName,
                                        "Virtual profile $userId",
                                        0,
                                        userId
                                    )
                                    showAddDialog = false
                                    Toast.makeText(
                                        context,
                                        "${app.name} was installed in the virtual space",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } catch (error: Exception) {
                                    allocatedVirtualUserIds.remove(userId)
                                    Toast.makeText(
                                        context,
                                        error.message ?: "Could not create virtual app copy",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } finally {
                                    isInstalling = false
                                }
                            }
                        }
                    ) {
                        Text(if (isInstalling) "Installing..." else "Create copy")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showAddDialog = false },
                        enabled = !isInstalling
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showAppPicker) {
            InstalledAppPickerDialog(
                context = context,
                onDismiss = { showAppPicker = false },
                onAppSelected = { app ->
                    selectedApp = app
                    showAppPicker = false
                }
            )
        }
    }
}

private fun firstAvailableVirtualUserId(
    clonedApps: List<ClonedAppEntity>,
    allocatedVirtualUserIds: List<Int>
): Int {
    val usedIds = clonedApps.mapTo(mutableSetOf()) { it.virtualUserId }
    usedIds.addAll(allocatedVirtualUserIds)
    return generateSequence(0) { it + 1 }.first { it !in usedIds }
}

private data class InstalledApp(
    val name: String,
    val packageName: String,
    val icon: Drawable
)

private fun getInstalledLauncherApps(context: Context): List<InstalledApp> {
    val packageManager = context.packageManager
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return packageManager.queryIntentActivities(launcherIntent, 0)
        .mapNotNull { resolveInfo ->
            val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
            if (activityInfo.packageName == context.packageName) return@mapNotNull null
            InstalledApp(
                name = resolveInfo.loadLabel(packageManager).toString(),
                packageName = activityInfo.packageName,
                icon = resolveInfo.loadIcon(packageManager)
            )
        }
        .distinctBy { it.packageName }
        .sortedBy { it.name.lowercase() }
}

@Composable
private fun InstalledAppPickerDialog(
    context: Context,
    onDismiss: () -> Unit,
    onAppSelected: (InstalledApp) -> Unit
) {
    var installedApps by remember { mutableStateOf(emptyList<InstalledApp>()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(context) {
        installedApps = withContext(Dispatchers.IO) {
            getInstalledLauncherApps(context)
        }
        isLoading = false
    }

    val filteredApps = installedApps.filter { app ->
        app.name.contains(searchText, ignoreCase = true) ||
            app.packageName.contains(searchText, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose installed app") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Search apps") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                when {
                    isLoading -> Text("Loading installed apps...")
                    filteredApps.isEmpty() -> Text(
                        if (installedApps.isEmpty()) "No launchable apps found."
                        else "No apps match your search."
                    )
                    else -> LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            TextButton(
                                onClick = { onAppSelected(app) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = rememberAsyncImagePainter(app.icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(app.name)
                                        Text(
                                            app.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
