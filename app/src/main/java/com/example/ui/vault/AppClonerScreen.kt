package com.example.ui.vault

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.CrossProfileApps
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.MainActivity
import com.example.data.ClonedAppEntity
import com.example.profile.CloneProfileState
import com.example.profile.VaultDeviceAdminReceiver
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppClonerScreen(
    clonedApps: List<ClonedAppEntity>,
    onAddClone: (String, String, String, Int) -> Unit,
    onDeleteClone: (ClonedAppEntity) -> Unit
) {
    val context = LocalContext.current
    val devicePolicyManager = context.getSystemService(DevicePolicyManager::class.java)
    val isWorkProfileOwner = remember(context) {
        devicePolicyManager.isProfileOwnerApp(context.packageName)
    }
    var showAddDialog by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }
    var selectedApp by remember { mutableStateOf<InstalledApp?>(null) }
    var pendingClone by remember { mutableStateOf<PendingClone?>(null) }
    val profileCloneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val clone = pendingClone
        pendingClone = null
        if (result.resultCode == Activity.RESULT_OK && clone != null) {
            CloneProfileState.registerPersonalProfileClone(context, clone.app.packageName)
            onAddClone(
                clone.app.name,
                clone.app.packageName,
                "Work Profile",
                0
            )
            Toast.makeText(
                context,
                "Work Profile created. Open Dialer Vault from the Work tab to launch the isolated app.",
                Toast.LENGTH_LONG
            ).show()
        } else {
            Toast.makeText(context, "Work profile setup was not completed", Toast.LENGTH_SHORT).show()
        }
    }

    val personalProfileClones = clonedApps.filter {
        CloneProfileState.isRegisteredPersonalProfileClone(context, it.packageName)
    }

    Scaffold(
        floatingActionButton = {
            if (!isWorkProfileOwner) {
                FloatingActionButton(
                    onClick = {
                        selectedApp = null
                        showAddDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Clone App")
                }
            }
        }
    ) { padding ->
        if (isWorkProfileOwner) {
            WorkProfileAppsContent(
                context = context,
                modifier = Modifier.padding(padding)
            )
        } else if (personalProfileClones.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No Work Profile copies set up",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap + to create an isolated copy in Android Work Profile",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Android Work Profile",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selected apps run in Android's separate Work Profile with separate app data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(personalProfileClones) { clone ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${clone.originalAppName} (Clone #${clone.cloneIndex})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Runs separately in Android Work Profile",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Work Profile • ${clone.packageName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        launchWorkProfileClone(context)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Open Work Profile",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteClone(clone) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Clone",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Create Work Profile Copy") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAppPicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (selectedApp == null) "Choose installed app" else "Change app")
                        }
                        selectedApp?.let { app ->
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
                                    Text(app.name, style = MaterialTheme.typography.titleSmall)
                                    Text(app.packageName, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Text(
                            text = "Android will create a separate Work Profile and install the selected app there. You must approve the system setup.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            selectedApp?.let { app ->
                                val crossProfileApps =
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                        context.getSystemService(CrossProfileApps::class.java)
                                    } else {
                                        null
                                    }
                                when {
                                    crossProfileApps?.targetUserProfiles?.isNotEmpty() == true ->
                                        Toast.makeText(
                                            context,
                                            "A Work Profile already exists. Install additional apps from its Play Store.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    Build.VERSION.SDK_INT < Build.VERSION_CODES.P ->
                                        Toast.makeText(
                                            context,
                                            "Android Work Profiles require Android 9 or later.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    !devicePolicyManager.isProvisioningAllowed(
                                        DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE
                                    ) ->
                                        Toast.makeText(
                                            context,
                                            "This device cannot create a managed Work Profile.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    else -> {
                                        val admin = ComponentName(
                                            context,
                                            VaultDeviceAdminReceiver::class.java
                                        )
                                        val extras = Bundle().apply {
                                            putString(CloneProfileState.EXTRA_APP_PACKAGE, app.packageName)
                                            putString(CloneProfileState.EXTRA_APP_NAME, app.name)
                                        }
                                        val intent = Intent(
                                            DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE
                                        ).apply {
                                            putExtra(
                                                DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                                                admin
                                            )
                                            putExtra(
                                                DevicePolicyManager.EXTRA_PROVISIONING_ADMIN_EXTRAS_BUNDLE,
                                                extras
                                            )
                                        }
                                        pendingClone = PendingClone(app)
                                        showAddDialog = false
                                        try {
                                            profileCloneLauncher.launch(intent)
                                        } catch (_: ActivityNotFoundException) {
                                            pendingClone = null
                                            Toast.makeText(
                                                context,
                                                "This device has no Work Profile setup service.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }
                        },
                        enabled = selectedApp != null
                    ) {
                        Text("Create Work Profile Copy")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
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

private data class InstalledApp(
    val name: String,
    val packageName: String,
    val icon: Drawable
)

private data class PendingClone(val app: InstalledApp)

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

private fun launchWorkProfileClone(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        Toast.makeText(context, "Work Profile launching requires Android 9 or later.", Toast.LENGTH_LONG).show()
        return
    }

    val crossProfileApps = context.getSystemService(CrossProfileApps::class.java)
    val workProfile = crossProfileApps?.targetUserProfiles?.firstOrNull()
    if (crossProfileApps == null || workProfile == null) {
        Toast.makeText(context, "Set up a Work Profile first.", Toast.LENGTH_LONG).show()
        return
    }

    try {
        crossProfileApps.startMainActivity(
            ComponentName(context, MainActivity::class.java),
            workProfile
        )
    } catch (error: SecurityException) {
        Toast.makeText(
            context,
            "Android blocked opening Dialer Vault in the Work Profile. Open its Work Profile icon instead.",
            Toast.LENGTH_LONG
        ).show()
    }
}

@Composable
private fun WorkProfileAppsContent(context: Context, modifier: Modifier = Modifier) {
    var installedApps by remember { mutableStateOf(emptyList<InstalledApp>()) }
    var isLoading by remember { mutableStateOf(true) }
    val requestedTarget = remember(context) {
        CloneProfileState.getManagedProfileTarget(context)
    }

    LaunchedEffect(context) {
        installedApps = withContext(Dispatchers.IO) {
            getInstalledLauncherApps(context)
        }
        isLoading = false
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Apps in Work Profile",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "These apps have separate data from their personal-profile versions.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (requestedTarget != null && !requestedTarget.installed) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${requestedTarget.appName} could not be installed automatically. Install it from the Work Profile Play Store.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        if (isLoading) {
            item { Text("Loading Work Profile apps…") }
        } else if (installedApps.isEmpty()) {
            item {
                Text(
                    "No launchable apps are installed in this Work Profile.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            items(installedApps, key = { it.packageName }) { app ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(app.icon),
                            contentDescription = null,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                app.packageName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                val launchIntent =
                                    context.packageManager.getLaunchIntentForPackage(app.packageName)
                                if (launchIntent == null) {
                                    Toast.makeText(
                                        context,
                                        "${app.name} has no launchable activity in this profile.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    context.startActivity(launchIntent)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Launch ${app.name}",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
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
                    isLoading -> Text("Loading installed apps…")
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
