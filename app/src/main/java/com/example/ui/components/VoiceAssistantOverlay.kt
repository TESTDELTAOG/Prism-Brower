package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.model.AiUiState
import com.example.model.VoiceAssistantAnswer
import com.example.ui.theme.PrismAmethyst
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun VoiceAssistantOverlay(
    visible: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialTranscript: String,
    speechError: String?,
    answerState: AiUiState<VoiceAssistantAnswer>,
    isRecognitionAvailable: Boolean,
    onDismiss: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onToggleSpeak: (String) -> Unit,
    onSubmitTextPrompt: (String) -> Unit,
    onSearchWeb: (String) -> Unit,
    onSearchMedia: (String) -> Unit
) {
    if (!visible) return

    val context = LocalContext.current
    var typedPrompt by remember { mutableStateOf("") }
    var micPermissionError by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionError = null
            onStartListening()
        } else {
            micPermissionError = "Microphone permission was denied. You can still type your question below."
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "voicePulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    var sheetVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { sheetVisible = true }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(onClick = onDismiss)
                .padding(16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = sheetVisible,
                enter = fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 5 },
                exit = fadeOut(tween(160))
            ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .clickable(enabled = false) {}
                    .testTag("voice_assistant_sheet"),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                tonalElevation = 14.dp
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
                            PrismLogo(size = 30.dp, animateGlow = isListening)
                            Column {
                                Text(
                                    text = "Prism Voice Assistant",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Hands-free Gemini voice answers & browser actions",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_voice_assistant_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Voice Assistant")
                        }
                    }

                    // Listening Orb & Mic Controls
                    val orbBorderColor by animateColorAsState(
                        targetValue = if (isListening) StatusCyan.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline,
                        animationSpec = tween(260),
                        label = "voiceOrbBorder"
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, orbBorderColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .scale(if (isListening) pulseScale else 1f)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = if (isListening) {
                                                listOf(StatusCyan, AccentIndigo)
                                            } else {
                                                listOf(PrismAmethyst, AccentIndigo)
                                            }
                                        )
                                    )
                                    .clickable {
                                        if (isListening) {
                                            onStopListening()
                                        } else {
                                            val hasMic = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasMic) {
                                                micPermissionError = null
                                                onStartListening()
                                            } else {
                                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    }
                                    .testTag("voice_mic_orb_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isListening -> Icons.Rounded.GraphicEq
                                        !isRecognitionAvailable -> Icons.Rounded.MicOff
                                        else -> Icons.Rounded.Mic
                                    },
                                    contentDescription = if (isListening) "Stop listening" else "Start voice listening",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Text(
                                text = when {
                                    isListening && partialTranscript.isNotBlank() -> "\"$partialTranscript\""
                                    isListening -> "Listening now... speak naturally"
                                    partialTranscript.isNotBlank() -> "Heard: \"$partialTranscript\""
                                    else -> "Tap the orb to talk, or hold your phone's Home button when Prism is default assistant"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isListening) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isListening) StatusCyan else MaterialTheme.colorScheme.onSurface
                            )

                            val activeError = micPermissionError ?: speechError
                            if (activeError != null) {
                                Text(
                                    text = activeError,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusCrimson
                                )
                            }
                        }
                    }

                    // Typed Fallback Input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = typedPrompt,
                            onValueChange = { typedPrompt = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_text_input"),
                            placeholder = { Text("Or ask Prism Assistant by typing...") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (typedPrompt.isNotBlank()) {
                                        onSubmitTextPrompt(typedPrompt)
                                        typedPrompt = ""
                                    }
                                }
                            )
                        )
                        IconButton(
                            onClick = {
                                if (typedPrompt.isNotBlank()) {
                                    onSubmitTextPrompt(typedPrompt)
                                    typedPrompt = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("voice_text_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Ask Voice Assistant",
                                tint = Color.White
                            )
                        }
                    }

                    // Rich Voice + Card Response
                    AnimatedContent(
                        targetState = answerState,
                        transitionSpec = {
                            fadeIn(tween(240)) togetherWith fadeOut(tween(160))
                        },
                        label = "voiceAnswerCrossfade"
                    ) { currentAnswer ->
                    when (currentAnswer) {
                        is AiUiState.Loading -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Thinking with Gemini...", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        is AiUiState.Success -> {
                            val ans = currentAnswer.data
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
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
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = ans.cardTitle,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = ans.cardTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onToggleSpeak(ans.spokenReply) },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .height(36.dp)
                                                .testTag("voice_speak_toggle_button")
                                        ) {
                                            Icon(
                                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                                contentDescription = if (isSpeaking) "Stop speaking" else "Speak reply",
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isSpeaking) "Stop" else "Speak", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }

                                    Text(
                                        text = ans.cardBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    if (!ans.suggestedSearchQuery.isNullOrBlank() || !ans.suggestedMediaQuery.isNullOrBlank()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (!ans.suggestedSearchQuery.isNullOrBlank()) {
                                                Button(
                                                    onClick = { onSearchWeb(ans.suggestedSearchQuery) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("voice_action_search_web")
                                                ) {
                                                    Icon(Icons.Rounded.Public, contentDescription = "Search web", modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text("Search Web", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                            if (!ans.suggestedMediaQuery.isNullOrBlank()) {
                                                OutlinedButton(
                                                    onClick = { onSearchMedia(ans.suggestedMediaQuery) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("voice_action_search_media")
                                                ) {
                                                    Icon(Icons.Rounded.Collections, contentDescription = "Search media", modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text("Media", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is AiUiState.Error -> {
                            Text(
                                text = currentAnswer.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusCrimson
                            )
                        }

                        else -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = StatusEmerald.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "Try asking: \"Summarize quantum chips\", \"Find safe space rocket videos\", or \"How do I protect my browser cookies?\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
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
