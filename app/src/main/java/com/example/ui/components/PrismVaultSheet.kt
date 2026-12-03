package com.example.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.VaultEntryEntity
import com.example.model.VaultAutofillRequest
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun PrismVaultSheetContent(
    entries: List<VaultEntryEntity>,
    isVaultUnlocked: Boolean,
    hasVaultPin: Boolean,
    isDeviceLockSecure: Boolean,
    activeUrl: String,
    onDismiss: () -> Unit,
    onCreateDeviceUnlockIntent: () -> Intent?,
    onDeviceAuthSuccess: () -> Unit,
    onSetupVaultPin: (String) -> Boolean,
    onUnlockVaultWithPin: (String) -> Boolean,
    onLockVault: () -> Unit,
    onDecryptSecret: (VaultEntryEntity) -> String,
    onAddVaultEntry: (siteDomain: String, username: String, rawSecret: String, passkeyEnabled: Boolean, passwordHint: String) -> Unit,
    onRequestAutofill: (VaultEntryEntity) -> Unit,
    onDeleteVaultEntry: (Int) -> Unit
) {
    val context = LocalContext.current
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var showAddForm by remember { mutableStateOf(false) }

    var siteDomain by remember(activeUrl) {
        mutableStateOf(
            runCatching { android.net.Uri.parse(activeUrl).host?.removePrefix("www.") }.getOrNull().orEmpty()
        )
    }
    var username by remember { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    var passkeyEnabled by remember { mutableStateOf(true) }
    var revealedIds by remember { mutableStateOf(setOf<Int>()) }

    val deviceLockLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            pinError = null
            onDeviceAuthSuccess()
        } else {
            pinError = "Device authentication cancelled."
        }
    }

    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isVaultUnlocked) StatusEmerald.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isVaultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = "Prism Vault status",
                        tint = if (isVaultUnlocked) StatusEmerald else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Prism Vault",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Android Keystore AES-256-GCM Local Credentials",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isVaultUnlocked) {
                OutlinedButton(
                    onClick = onLockVault,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("vault_lock_button")
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = "Lock Vault", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lock", style = MaterialTheme.typography.labelSmall)
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("close_vault_sheet_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close Prism Vault")
            }
        }

        AnimatedContent(
            targetState = isVaultUnlocked,
            transitionSpec = {
                fadeIn(tween(240)) togetherWith fadeOut(tween(160))
            },
            label = "vaultLockCrossfade"
        ) { unlocked ->
        if (!unlocked) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = "Hardware Keystore Protection",
                                tint = StatusEmerald
                            )
                            Text(
                                text = "Credentials are encrypted on-device with Android Keystore hardware keys and never leave without confirmation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (isDeviceLockSecure) {
                            Button(
                                onClick = {
                                    val intent = onCreateDeviceUnlockIntent()
                                    if (intent != null) {
                                        deviceLockLauncher.launch(intent)
                                    } else {
                                        onDeviceAuthSuccess()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("vault_device_unlock_button")
                            ) {
                                Icon(Icons.Rounded.Fingerprint, contentDescription = "Unlock with Device Lock", modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Unlock with Device Lock / Biometrics", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Text(
                            text = if (hasVaultPin) "ENTER VAULT MASTER PIN" else "CREATE VAULT MASTER PIN (4–8 DIGITS)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { if (it.length <= 8) pinInput = it.filter(Char::isDigit) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vault_pin_input"),
                                label = { Text(if (hasVaultPin) "Master PIN" else "New Master PIN") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    if (hasVaultPin) {
                                        if (!onUnlockVaultWithPin(pinInput)) {
                                            pinError = "Incorrect Vault Master PIN."
                                        } else {
                                            pinError = null
                                            pinInput = ""
                                        }
                                    } else {
                                        if (!onSetupVaultPin(pinInput)) {
                                            pinError = "PIN must be 4–8 digits."
                                        } else {
                                            pinError = null
                                            pinInput = ""
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("vault_pin_submit_button")
                            ) {
                                Text(if (hasVaultPin) "Unlock" else "Set PIN")
                            }
                        }

                        AnimatedVisibility(
                            visible = pinError != null,
                            enter = fadeIn(tween(180)) + expandVertically(),
                            exit = fadeOut(tween(150)) + shrinkVertically()
                        ) {
                            Text(
                                text = pinError.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusCrimson
                            )
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Unlocked State
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${entries.size} Encrypted Credentials",
                    style = MaterialTheme.typography.labelMedium,
                    color = StatusEmerald,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showAddForm = !showAddForm },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("vault_toggle_add_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add credential", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(if (showAddForm) "Hide Form" else "Add Credential", style = MaterialTheme.typography.labelMedium)
                }
            }

            AnimatedVisibility(
                visible = showAddForm,
                enter = fadeIn(tween(220)) + expandVertically(),
                exit = fadeOut(tween(180)) + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = siteDomain,
                            onValueChange = { siteDomain = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_add_domain_input"),
                            label = { Text("Website Domain (e.g. github.com)") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_add_username_input"),
                            label = { Text("Username or Email") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = secret,
                            onValueChange = { secret = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_add_secret_input"),
                            label = { Text("Password / API Secret") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Switch(checked = passkeyEnabled, onCheckedChange = { passkeyEnabled = it })
                                Text("Passkey + Keystore GCM", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = {
                                    if (siteDomain.isNotBlank() && username.isNotBlank() && secret.isNotBlank()) {
                                        onAddVaultEntry(siteDomain.trim(), username.trim(), secret, passkeyEnabled, hint.trim())
                                        username = ""
                                        secret = ""
                                        hint = ""
                                        showAddForm = false
                                    }
                                },
                                enabled = siteDomain.isNotBlank() && username.isNotBlank() && secret.isNotBlank(),
                                modifier = Modifier.testTag("vault_save_entry_button")
                            ) {
                                Text("Encrypt & Save")
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries, key = { it.id }) { entry ->
                    val revealed = entry.id in revealedIds
                    val decrypted = remember(entry.id, revealed, isVaultUnlocked) {
                        if (revealed) onDecryptSecret(entry) else "••••••••••••"
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("vault_entry_card_${entry.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (entry.passkeyEnabled) Icons.Rounded.Key else Icons.Rounded.Password,
                                        contentDescription = entry.siteDomain,
                                        tint = StatusCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = entry.siteDomain,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = entry.username,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    IconButton(
                                        onClick = {
                                            revealedIds = if (revealed) revealedIds - entry.id else revealedIds + entry.id
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (revealed) "Hide secret" else "Reveal secret",
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val plain = onDecryptSecret(entry)
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("Prism Vault Secret", plain))
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy password", modifier = Modifier.size(17.dp))
                                    }
                                    IconButton(
                                        onClick = { onDeleteVaultEntry(entry.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete credential", tint = StatusCrimson, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = decrypted,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (revealed) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { onRequestAutofill(entry) },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("vault_autofill_button_${entry.id}")
                                ) {
                                    Text("Autofill Active Site", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            }
        }
        }
    }
}

@Composable
fun VaultAutofillConfirmDialog(
    request: VaultAutofillRequest?,
    activeDomain: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (request == null) return

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Rounded.Security, contentDescription = "Confirm Autofill", tint = StatusEmerald)
        },
        title = {
            Text("Confirm Prism Vault Autofill?", fontWeight = FontWeight.Bold)
        },
        text = {
            Text(
                "Inject Keystore-encrypted credentials for ${request.username} (${request.siteDomain}) into the active page ($activeDomain)?"
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_vault_autofill_button")
            ) {
                Text("Autofill Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
