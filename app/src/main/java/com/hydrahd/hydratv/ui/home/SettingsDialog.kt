package com.hydrahd.hydratv.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun SettingsDialog(
    currentBaseUrl: String,
    autoResume: Boolean,
    onAutoResumeChange: (Boolean) -> Unit,
    onSave: (String) -> Unit,
    onClearWatchHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    var baseUrl by remember(currentBaseUrl) {
        mutableStateOf(currentBaseUrl)
    }

    var confirmClearHistory by remember {
        mutableStateOf(false)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Settings")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("HydraHD base URL") },
                    placeholder = { Text("https://hydrahd.gd") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = autoResume,
                        onCheckedChange = onAutoResumeChange
                    )
                    Text("Always auto-resume")
                }
                Button(
                    onClick = { confirmClearHistory = true }
                ) {
                    Text(
                        text = "Clear Watch History",
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(baseUrl.trim()) }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = {
                confirmClearHistory = false
            },
            title = {
                Text("Clear Watch History?")
            },
            text = {
                Text("This will permanently delete all saved playback progress.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearWatchHistory()
                        confirmClearHistory = false
                    }
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmClearHistory = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
