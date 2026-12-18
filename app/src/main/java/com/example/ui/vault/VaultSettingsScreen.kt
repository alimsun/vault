package com.example.ui.vault

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.common.DefaultDialerControl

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

            DefaultDialerControl()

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
