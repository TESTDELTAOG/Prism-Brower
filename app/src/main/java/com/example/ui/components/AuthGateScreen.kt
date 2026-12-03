package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AuthProviderType
import com.example.model.CloudFileKind
import com.example.model.CloudStoredFileItem
import com.example.model.CloudSyncState
import com.example.model.UserSessionInfo
import com.example.ui.theme.PrismAmethyst
import com.example.ui.theme.PrismLavender
import com.example.ui.theme.PrismObsidianBottom
import com.example.ui.theme.PrismPurpleMid
import com.example.ui.theme.PrismPurpleTop
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AuthGateScreen(
    isAuthenticating: Boolean,
    authError: String?,
    onContinueWithGoogle: () -> Unit,
    onContinueWithApple: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onClearError: () -> Unit
) {
    var cardRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cardRevealed = true }
    val cardAlpha by animateFloatAsState(
        targetValue = if (cardRevealed) 1f else 0f,
        animationSpec = tween(420),
        label = "authCardAlpha"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (cardRevealed) 1f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "authCardScale"
    )
    val auraTransition = rememberInfiniteTransition(label = "authAura")
    val auraPulse by auraTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PrismPurpleTop,
                        PrismPurpleMid,
                        PrismObsidianBottom
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PrismAmethyst.copy(alpha = auraPulse),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width * 0.22f, size.height * 0.20f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        StatusCyan.copy(alpha = auraPulse * 0.55f),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.80f, size.height * 0.78f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .alpha(cardAlpha)
                .scale(cardScale)
                .testTag("auth_gate_card"),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF140D23).copy(alpha = 0.88f),
            border = BorderStroke(1.dp, PrismLavender.copy(alpha = 0.28f)),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PrismLogo(size = 94.dp, animateGlow = true)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Welcome to Prism",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Your private multi-browser command center. Sign in with Google or Apple to keep your tabs, bookmarks, passkeys, and Prism Forge extensions private to your account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryDark,
                        textAlign = TextAlign.Center
                    )
                }

                // Privacy Guarantee Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusEmerald.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Private user vault",
                            tint = StatusEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Zero-cross-leakage isolation: every signed-in account stores personal data under its own encrypted user partition.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimaryDark
                        )
                    }
                }

                AnimatedVisibility(
                    visible = authError != null,
                    enter = fadeIn(tween(200)) + expandVertically(),
                    exit = fadeOut(tween(150)) + shrinkVertically()
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StatusCrimson.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = authError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFCA5A5),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onClearError,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss error",
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onContinueWithGoogle,
                        enabled = !isAuthenticating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_google_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0F172A)
                        )
                    ) {
                        if (isAuthenticating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF0F172A)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = "Google Sign-In",
                                tint = Color(0xFF4285F4),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onContinueWithApple,
                        enabled = !isAuthenticating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_apple_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1F1733),
                            contentColor = TextPrimaryDark
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneIphone,
                            contentDescription = "Apple Sign-In",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Continue with Apple",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    )

                    OutlinedButton(
                        onClick = onContinueAsGuest,
                        enabled = !isAuthenticating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_guest_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PrismAmethyst.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = PrismLavender
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = "Guest Mode",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Switch to Guest Mode (Device Only)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
fun AccountProfileSheetContent(
    session: UserSessionInfo,
    isAuthenticating: Boolean,
    authError: String?,
    cloudSyncState: CloudSyncState = CloudSyncState(),
    cloudFiles: List<CloudStoredFileItem> = emptyList(),
    onDismiss: () -> Unit,
    onConnectGoogle: () -> Unit,
    onConnectApple: () -> Unit,
    onSwitchToGuest: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit = {},
    onRestoreNow: () -> Unit = {},
    onBackupWallpaper: () -> Unit = {},
    onBackupThemeAndArchives: () -> Unit = {},
    onRestoreCloudFile: (CloudStoredFileItem) -> Unit = {},
    onDeleteCloudFile: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrismLogo(size = 30.dp, animateGlow = false)
                Column {
                    Text(
                        text = "Prism Account & Privacy",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Private data isolation & account switching",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("close_account_sheet_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close account dialog")
            }
        }

        // Current Session Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (session.isSignedIn) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else StatusCyan.copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (session.isSignedIn) Icons.Rounded.AccountCircle else Icons.Rounded.Shield,
                        contentDescription = session.provider.label,
                        tint = if (session.isSignedIn) MaterialTheme.colorScheme.primary else StatusCyan,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = session.email ?: session.provider.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (session.isSignedIn) {
                            "Private Cloud Vault Active (${session.provider.label})"
                        } else {
                            "Guest Mode — Local device session only"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (session.isSignedIn) StatusEmerald else StatusCyan
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = "Data Privacy",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Only you can read or modify your personal bookmarks, vault entries, and installed extensions. Community Prism Forge submissions undergo a mandatory 7-day AI safety review before anyone else can see them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (authError != null) {
            Text(
                text = authError,
                style = MaterialTheme.typography.bodySmall,
                color = StatusCrimson
            )
        }

        if (!session.isSignedIn || session.provider == AuthProviderType.GUEST) {
            Text(
                text = "CONNECT AN ACCOUNT",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onConnectGoogle,
                enabled = !isAuthenticating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_connect_google_button")
            ) {
                Icon(Icons.Rounded.Public, contentDescription = "Connect Google", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Connect Google Account")
            }
            OutlinedButton(
                onClick = onConnectApple,
                enabled = !isAuthenticating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_connect_apple_button")
            ) {
                Icon(Icons.Rounded.PhoneIphone, contentDescription = "Connect Apple", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Connect Apple Account")
            }
        } else {
            OutlinedButton(
                onClick = onSwitchToGuest,
                enabled = !isAuthenticating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_switch_guest_button")
            ) {
                Icon(Icons.Rounded.PersonOutline, contentDescription = "Switch to Guest Mode", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Switch to Guest Mode")
            }

            Button(
                onClick = onSignOut,
                enabled = !isAuthenticating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusCrimson.copy(alpha = 0.2f),
                    contentColor = StatusCrimson
                ),
                border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_sign_out_button")
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = "Sign out", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out to Account Gate")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        CloudStorageAndSyncCard(
            session = session,
            cloudSyncState = cloudSyncState,
            cloudFiles = cloudFiles,
            onSyncNow = onSyncNow,
            onRestoreNow = onRestoreNow,
            onBackupWallpaper = onBackupWallpaper,
            onBackupThemeAndArchives = onBackupThemeAndArchives,
            onRestoreCloudFile = onRestoreCloudFile,
            onDeleteCloudFile = onDeleteCloudFile,
            onOpenSignIn = if (!session.isSignedIn) onConnectGoogle else null
        )
    }
}

@Composable
fun CloudStorageAndSyncCard(
    session: UserSessionInfo,
    cloudSyncState: CloudSyncState,
    cloudFiles: List<CloudStoredFileItem>,
    onSyncNow: () -> Unit,
    onRestoreNow: () -> Unit,
    onBackupWallpaper: () -> Unit,
    onBackupThemeAndArchives: () -> Unit,
    onRestoreCloudFile: (CloudStoredFileItem) -> Unit,
    onDeleteCloudFile: (String) -> Unit,
    onOpenSignIn: (() -> Unit)? = null
) {
    val usedKb = (cloudSyncState.cloudStorageUsedBytes / 1024L).coerceAtLeast(0L)
    val lastSyncedLabel = remember(cloudSyncState.lastSyncedAtMs) {
        if (cloudSyncState.lastSyncedAtMs <= 0L) null
        else SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(cloudSyncState.lastSyncedAtMs))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cloud_storage_sync_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    if (cloudSyncState.isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = "Cloud Sync & Storage",
                            tint = if (session.isSignedIn) StatusEmerald else StatusCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Cloud Sync & Storage",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = cloudSyncState.statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (session.isSignedIn) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$usedKb KB used",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            if (lastSyncedLabel != null || cloudSyncState.syncedCountsSummary.isNotBlank()) {
                Text(
                    text = buildString {
                        if (lastSyncedLabel != null) append("Last sync: $lastSyncedLabel")
                        if (cloudSyncState.syncedCountsSummary.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(cloudSyncState.syncedCountsSummary)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (cloudSyncState.lastError != null) {
                Text(
                    text = cloudSyncState.lastError,
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusCrimson
                )
            }

            if (!session.isSignedIn && onOpenSignIn != null) {
                Button(
                    onClick = onOpenSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cloud_prompt_sign_in_button")
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = "Sign in to enable Cloud Sync", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign In to Enable Cloud Sync & Storage")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSyncNow,
                        enabled = session.isSignedIn && !cloudSyncState.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cloud_sync_now_button")
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = "Sync now", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync Now", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onRestoreNow,
                        enabled = session.isSignedIn && !cloudSyncState.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cloud_restore_now_button")
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = "Restore from Cloud", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restore", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackupWallpaper,
                        enabled = session.isSignedIn && !cloudSyncState.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cloud_backup_wallpaper_button")
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = "Back up wallpaper photo", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Photo", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onBackupThemeAndArchives,
                        enabled = session.isSignedIn && !cloudSyncState.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cloud_backup_archives_button")
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = "Back up themes and offline archives", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Theme & Web", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            if (cloudFiles.isNotEmpty()) {
                Text(
                    text = "CLOUD SNAPSHOT FILES (${cloudFiles.size})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    cloudFiles.take(8).forEach { file ->
                        val kindTint = when (file.kind) {
                            CloudFileKind.WALLPAPER -> StatusCyan
                            CloudFileKind.ARCHIVE -> StatusEmerald
                            CloudFileKind.THEME_BACKUP -> MaterialTheme.colorScheme.primary
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = when (file.kind) {
                                        CloudFileKind.WALLPAPER -> Icons.Rounded.Image
                                        CloudFileKind.ARCHIVE -> Icons.Rounded.Backup
                                        CloudFileKind.THEME_BACKUP -> Icons.Rounded.CloudDone
                                    },
                                    contentDescription = file.kind.label,
                                    tint = kindTint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.fileName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${file.kind.label} • ${(file.sizeBytes / 1024).coerceAtLeast(1)} KB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onRestoreCloudFile(file) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("cloud_file_restore_${file.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDownload,
                                        contentDescription = "Restore ${file.fileName}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteCloudFile(file.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("cloud_file_delete_${file.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete ${file.fileName}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Cloud Sync backs up your tabs, workspaces, bookmarks, routing rules, notes, site themes & layout profile under your private user partition. Dedicated multi-GB Firebase Storage buckets can also be attached in Firebase Console.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
