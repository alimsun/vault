package com.example.ui.vault

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun VaultSettingsScreen(
    currentSecretPin: String,
    currentDecoyPin: String,
    onUpdateSecretPin: (String) -> Unit,
    onUpdateDecoyPin: (String) -> Unit
) {
    val context = LocalContext.current
    var secretPinInput by remember { mutableStateOf(currentSecretPin) }
    var decoyPinInput by remember { mutableStateOf(currentDecoyPin) }

    val defaultDialerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Toast.makeText(context, "Default Phone App status updated", Toast.LENGTH_SHORT).show()
    }

    fun requestDefaultDialer() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                if (!roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                    defaultDialerLauncher.launch(intent)
                } else {
                    Toast.makeText(context, "App is already the default phone app!", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, context.packageName)
            }
            defaultDialerLauncher.launch(intent)
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Vault Settings & Default Dialer",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = { requestDefaultDialer() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Text("Set as Default Phone App")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = secretPinInput,
                onValueChange = { secretPinInput = it },
                label = { Text("Secret PIN (e.g. 1234#)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    if (secretPinInput.isNotBlank()) {
                        onUpdateSecretPin(secretPinInput)
                        Toast.makeText(context, "Secret PIN updated successfully", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Secret PIN")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = decoyPinInput,
                onValueChange = { decoyPinInput = it },
                label = { Text("Decoy PIN (e.g. 0000#)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    if (decoyPinInput.isNotBlank()) {
                        onUpdateDecoyPin(decoyPinInput)
                        Toast.makeText(context, "Decoy PIN updated successfully", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Text("Save Decoy PIN")
            }
        }
    }
}
