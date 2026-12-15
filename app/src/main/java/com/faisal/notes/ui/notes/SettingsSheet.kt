package com.faisal.notes.ui.notes

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.faisal.notes.BuildConfig
import com.faisal.notes.data.local.LocalNotesTransfer
import com.faisal.notes.data.local.NotesFontSize
import com.faisal.notes.data.local.NotesFontStyle
import com.faisal.notes.data.local.ThemeMode
import com.faisal.notes.data.sync.SyncState
import com.faisal.notes.notifications.NoteReminderScheduler
import com.faisal.notes.notifications.NotificationHelper
import com.faisal.notes.security.BiometricHelper
import com.faisal.notes.ui.components.GradientActionButton
import com.faisal.notes.ui.theme.AccentTheme
import com.faisal.notes.ui.theme.LocalAmoledBlack
import com.faisal.notes.ui.theme.isAppInDark
import com.faisal.notes.ui.theme.primaryText
import com.faisal.notes.util.DateTimeFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    uiState: NotesUiState,
    isDeletingAccount: Boolean,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onSyncNow: () -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentChange: (String) -> Unit,
    onFontStyleChange: (NotesFontStyle) -> Unit,
    onFontSizeChange: (NotesFontSize) -> Unit,
    onCompactChange: (Boolean) -> Unit,
    onMoveDoneChange: (Boolean) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onAppLockChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = isAppInDark()
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching { LocalNotesTransfer.exportJson(context, uri) }
                    .onSuccess { count -> onToast("Exported $count notes to JSON backup") }
                    .onFailure { onToast("Export failed: ${it.localizedMessage ?: "unknown error"}") }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching { LocalNotesTransfer.importJson(context, uri) }
                    .onSuccess { added -> onToast("Imported $added new note(s)") }
                    .onFailure { onToast("Import failed: ${it.localizedMessage ?: "invalid file"}") }
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Settings", style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Close")
                }
            }

            // Account & Cloud Sync
            SectionCard(title = "Google Account & Sync") {
                val user = uiState.authUser
                if (user != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!user.photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = user.photoUrl,
                                    contentDescription = user.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(user.initials, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primaryText)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.displayName ?: user.firstName, style = MaterialTheme.typography.titleSmall)
                            if (!user.email.isNullOrBlank()) {
                                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = when (val s = uiState.syncState) {
                                    SyncState.Syncing -> "Syncing…"
                                    is SyncState.Error -> s.message
                                    is SyncState.Synced -> DateTimeFormatter.formatRelativeSync(s.timestamp)
                                    SyncState.Idle -> DateTimeFormatter.formatRelativeSync(uiState.lastSyncedAt)
                                },
                                fontSize = 11.sp,
                                color = if (uiState.syncState is SyncState.Error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    ToggleRow("Auto-sync in background", "Sync edits automatically when online", Icons.Rounded.CloudSync, uiState.autoSyncEnabled, onAutoSyncChange)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        GradientActionButton(
                            onClick = onSyncNow,
                            enabled = uiState.syncState !is SyncState.Syncing,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Text("Sync now", fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign out")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { showDeleteAccountConfirm = true },
                        enabled = !isDeletingAccount,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isDeletingAccount) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Outlined.DeleteForever, null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text("Delete Account & Cloud Data")
                    }
                } else {
                    Text(
                        text = if (uiState.isCloudConfigured) {
                            "Sign in with Google to back up and sync your notes across Android devices."
                        } else {
                            "Add your Firebase google-services.json to enable Google Sign-In and cloud sync. Local notes work fully offline."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GradientActionButton(
                        onClick = onGoogleSignIn,
                        enabled = !uiState.isSigningIn,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (uiState.isSigningIn) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Sign in with Google", fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }

            // Appearance
            SectionCard(title = "Appearance") {
                Text("Theme", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = uiState.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(mode.label, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Accent color", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                val isAmoled = LocalAmoledBlack.current
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccentTheme.all.forEach { accent ->
                        val selected = uiState.accentThemeId == accent.id
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accent.gradient(isDark = isDark, isAmoled = isAmoled))
                                .border(
                                    width = if (selected) 2.5.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onAccentChange(accent.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, accent.label, tint = Color.White, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Typography", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotesFontStyle.entries.forEach { style ->
                        FilterChip(
                            selected = uiState.fontStyle == style,
                            onClick = { onFontStyleChange(style) },
                            label = { Text(style.label, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Editor text size", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotesFontSize.entries.forEach { size ->
                        FilterChip(
                            selected = uiState.fontSize == size,
                            onClick = { onFontSizeChange(size) },
                            label = { Text(size.label, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                ToggleRow("Compact note cards", "Show tighter previews in lists & grids", Icons.Rounded.Alarm, uiState.compactCards, onCompactChange)
                ToggleRow("Move completed tasks down", "Auto-sort checked checklist items to bottom", Icons.Rounded.Check, uiState.moveDoneToBottom, onMoveDoneChange)
            }

            // Security & Reminders
            SectionCard(title = "Security & Notifications") {
                val canLock = remember(context) { BiometricHelper.isDeviceLockOrBiometricAvailable(context) }
                ToggleRow(
                    title = "App Lock",
                    subtitle = if (canLock) "Require fingerprint or screen lock when opening" else "Set a device PIN or fingerprint first",
                    icon = Icons.Outlined.Fingerprint,
                    checked = uiState.appLockEnabled,
                    onCheckedChange = { enable ->
                        if (enable && !canLock) {
                            onToast("Configure a screen lock or biometric in Android Settings first.")
                        } else {
                            onAppLockChange(enable)
                        }
                    }
                )
                ToggleRow(
                    title = "Note reminders",
                    subtitle = if (NotificationHelper.hasNotificationPermission(context)) {
                        "${uiState.upcomingRemindersCount} active reminder(s)"
                    } else {
                        "Notifications are disabled in Android Settings"
                    },
                    icon = Icons.Outlined.Notifications,
                    checked = uiState.remindersEnabled,
                    onCheckedChange = onRemindersChange
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !NoteReminderScheduler.canScheduleExactAlarms(context)) {
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }
                        }
                    ) {
                        Text("Allow exact alarm timing (optional)")
                    }
                }
                ToggleRow(
                    title = "Haptic feedback",
                    subtitle = "Subtle taps on swipes and toggles",
                    icon = Icons.Outlined.Vibration,
                    checked = uiState.hapticsEnabled,
                    onCheckedChange = onHapticsChange
                )
            }

            // Local Backup
            SectionCard(title = "Backup & Restore") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { exportLauncher.launch("notes-backup.json") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.CloudUpload, null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.CloudDownload, null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Exports verified JSON backups that you can save anywhere or import safely without duplicating notes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // About & Privacy
            SectionCard(title = "About") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showPrivacyDialog = true }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.PrivacyTip, null, tint = MaterialTheme.colorScheme.primaryText)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Privacy Policy", style = MaterialTheme.typography.titleSmall)
                        Text("Notes v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showDeleteAccountConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountConfirm = false },
            title = { Text("Delete account & cloud data?") },
            text = {
                Text(
                    "This permanently deletes your Google-linked cloud notes and account profile from Firebase. " +
                        "Local notes on this device stay until you uninstall or clear app data."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { showDeleteAccountConfirm = false; onDeleteAccount() }
                ) { Text("Delete permanently") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "• Local first: Your notes, checklists, tags, and reminders are stored directly on your device.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Optional Google Sign-In: If you sign in, Firebase Authentication verifies your identity and Cloud Firestore syncs your notes exclusively under your private user ID.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• No ads, no trackers, no selling data: We do not share your notes or personal information with third parties.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Full control: Export JSON/Markdown backups or permanently delete your account and cloud data anytime right from Settings.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primaryText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
