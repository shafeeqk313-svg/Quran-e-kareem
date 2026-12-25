package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserPreferences
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AppColorTheme
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.QuranTheme
import com.example.ui.theme.paletteFor
import com.example.util.formatTimeUrdu

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionSheet(
    selectedTheme: AppColorTheme,
    onSelectTheme: (AppColorTheme) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = QuranTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.theme_sheet_title),
                    fontFamily = NotoNaskhFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = palette.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.theme_sheet_subtitle),
                fontFamily = NotoNaskhFontFamily,
                fontSize = 13.sp,
                color = palette.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(18.dp))

            val themeOptions = listOf(
                Triple(AppColorTheme.EMERALD, R.string.theme_emerald, R.string.theme_emerald_desc),
                Triple(AppColorTheme.PARCHMENT, R.string.theme_parchment, R.string.theme_parchment_desc),
                Triple(AppColorTheme.NIGHT, R.string.theme_night, R.string.theme_night_desc),
                Triple(AppColorTheme.SAPPHIRE, R.string.theme_sapphire, R.string.theme_sapphire_desc),
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                themeOptions.forEach { (theme, titleRes, descRes) ->
                    val swatchPalette = paletteFor(theme)
                    val isSelected = theme == selectedTheme

                    Surface(
                        color = if (isSelected) palette.primaryContainer.copy(alpha = 0.55f) else palette.cardElevated,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) palette.primary else palette.outline.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_option_${theme.id}")
                            .clickable { onSelectTheme(theme) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Live Mini-Mushaf Swatch Preview
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(width = 64.dp, height = 50.dp)
                                    .background(swatchPalette.pageBackground, RoundedCornerShape(10.dp))
                                    .border(2.dp, swatchPalette.primary, RoundedCornerShape(10.dp)),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .width(38.dp)
                                            .height(6.dp)
                                            .background(swatchPalette.primary, RoundedCornerShape(3.dp)),
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "القرآن",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = swatchPalette.onBackground,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .size(8.dp)
                                        .background(swatchPalette.secondary, CircleShape),
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(titleRes),
                                    fontFamily = NotoNaskhFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = palette.onSurface,
                                )
                                Text(
                                    text = stringResource(descRes),
                                    fontFamily = NotoNaskhFontFamily,
                                    fontSize = 12.sp,
                                    color = palette.onSurfaceVariant,
                                )
                            }

                            if (isSelected) {
                                Surface(
                                    color = palette.primary,
                                    shape = CircleShape,
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = palette.onPrimary,
                                            modifier = Modifier.size(16.dp),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSheet(
    preferences: UserPreferences,
    onUpdateReminder: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = QuranTheme.palette
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showTimePicker by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var pendingActionAfterPermission by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionDeniedText = stringResource(R.string.reminder_permission_denied)
    val reminderSavedText = stringResource(R.string.reminder_saved)
    val reminderDisabledText = stringResource(R.string.reminder_disabled)
    val testSentText = stringResource(R.string.reminder_test_sent)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            pendingActionAfterPermission?.invoke()
        } else {
            statusMessage = permissionDeniedText
        }
        pendingActionAfterPermission = null
    }

    fun ensurePermissionThen(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderScheduler.hasNotificationPermission(context)
        ) {
            pendingActionAfterPermission = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (preferences.reminderEnabled) {
                        Icons.Default.NotificationsActive
                    } else {
                        Icons.Outlined.Notifications
                    },
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.reminder_title),
                    fontFamily = NotoNaskhFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = palette.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.reminder_subtitle),
                fontFamily = NotoNaskhFontFamily,
                fontSize = 13.sp,
                color = palette.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Enable/Disable Toggle Card
            Surface(
                color = palette.cardElevated,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.reminder_enable_title),
                            fontFamily = NotoNaskhFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = palette.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.reminder_enable_desc),
                            fontFamily = NotoNaskhFontFamily,
                            fontSize = 12.sp,
                            color = palette.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = preferences.reminderEnabled,
                        onCheckedChange = { turnOn ->
                            if (turnOn) {
                                ensurePermissionThen {
                                    onUpdateReminder(true, preferences.reminderHour, preferences.reminderMinute)
                                    statusMessage = reminderSavedText
                                }
                            } else {
                                onUpdateReminder(false, preferences.reminderHour, preferences.reminderMinute)
                                statusMessage = reminderDisabledText
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onPrimary,
                            checkedTrackColor = palette.primary,
                        ),
                        modifier = Modifier.testTag("reminder_enable_switch"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Time Selector Card
            Surface(
                color = palette.cardElevated,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showTimePicker = true }
                    .testTag("reminder_time_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = palette.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = palette.onSecondaryContainer,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.reminder_time_label),
                                fontFamily = NotoNaskhFontFamily,
                                fontSize = 12.sp,
                                color = palette.onSurfaceVariant,
                            )
                            Text(
                                text = formatTimeUrdu(preferences.reminderHour, preferences.reminderMinute),
                                fontFamily = NotoNaskhFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = palette.primary,
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.reminder_change_time),
                        fontFamily = NotoNaskhFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = palette.secondary,
                    )
                }
            }

            if (statusMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = palette.primaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = statusMessage.orEmpty(),
                        fontFamily = NotoNaskhFontFamily,
                        fontSize = 13.sp,
                        color = palette.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Test Notification Button
            OutlinedButton(
                onClick = {
                    ensurePermissionThen {
                        onSendTestNotification()
                        statusMessage = testSentText
                    }
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, palette.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reminder_test_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.reminder_test_btn),
                    fontFamily = NotoNaskhFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.primary,
                )
            }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = preferences.reminderHour,
            initialMinute = preferences.reminderMinute,
            is24Hour = false,
        )

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = stringResource(R.string.reminder_time_label),
                    fontFamily = NotoNaskhFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.onSurface,
                )
            },
            text = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialSelectedContentColor = palette.onPrimary,
                            selectorColor = palette.primary,
                            periodSelectorSelectedContainerColor = palette.primaryContainer,
                            timeSelectorSelectedContainerColor = palette.primaryContainer,
                        ),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTimePicker = false
                        val newHour = timePickerState.hour
                        val newMinute = timePickerState.minute
                        ensurePermissionThen {
                            onUpdateReminder(true, newHour, newMinute)
                            statusMessage = reminderSavedText
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary,
                    ),
                    modifier = Modifier.testTag("reminder_time_confirm"),
                ) {
                    Text(
                        text = stringResource(R.string.action_save),
                        fontFamily = NotoNaskhFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        fontFamily = NotoNaskhFontFamily,
                        color = palette.onSurfaceVariant,
                    )
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    preferences: UserPreferences,
    onVolumeNavToggle: (Boolean) -> Unit,
    onVolumeInvertToggle: (Boolean) -> Unit,
    onKeepScreenOnToggle: (Boolean) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenReminder: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = QuranTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                fontFamily = NotoNaskhFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = palette.onSurface,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Volume Key Navigation Switch
            SettingToggleRow(
                icon = Icons.Default.VolumeUp,
                title = stringResource(R.string.volume_nav_title),
                description = stringResource(R.string.volume_nav_desc),
                checked = preferences.volumeNavEnabled,
                onCheckedChange = onVolumeNavToggle,
                testTag = "settings_volume_nav_switch",
            )

            if (preferences.volumeNavEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                SettingToggleRow(
                    icon = Icons.Default.SwapVert,
                    title = stringResource(R.string.volume_invert_title),
                    description = if (preferences.volumeNavInverted) {
                        stringResource(R.string.volume_invert_desc_inverted)
                    } else {
                        stringResource(R.string.volume_invert_desc_normal)
                    },
                    checked = preferences.volumeNavInverted,
                    onCheckedChange = onVolumeInvertToggle,
                    testTag = "settings_volume_invert_switch",
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Keep Screen On Switch
            SettingToggleRow(
                icon = Icons.Default.BrightnessHigh,
                title = stringResource(R.string.keep_screen_on_title),
                description = stringResource(R.string.keep_screen_on_desc),
                checked = preferences.keepScreenOn,
                onCheckedChange = onKeepScreenOnToggle,
                testTag = "settings_keep_screen_on_switch",
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Embedded Offline 15-Line PDF Status Card
            Surface(
                color = palette.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = palette.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.OfflinePin,
                                contentDescription = null,
                                tint = palette.onSecondaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.mushaf_mode_title),
                            fontFamily = NotoNaskhFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = palette.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.mushaf_mode_desc),
                            fontFamily = NotoNaskhFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = palette.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.pdf_zoom_hint),
                            fontFamily = NotoNaskhFontFamily,
                            fontSize = 11.sp,
                            color = palette.primary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = palette.outline.copy(alpha = 0.35f))
            Spacer(modifier = Modifier.height(14.dp))

            // Quick Actions for Themes & Daily Reminder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenThemes()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("settings_open_themes"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_themes),
                        fontFamily = NotoNaskhFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary,
                        maxLines = 1,
                    )
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenReminder()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.secondary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("settings_open_reminder"),
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_reminder),
                        fontFamily = NotoNaskhFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val palette = QuranTheme.palette
    Surface(
        color = palette.cardElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = if (checked) palette.primaryContainer else palette.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (checked) palette.onPrimaryContainer else palette.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = NotoNaskhFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = palette.onSurface,
                )
                Text(
                    text = description,
                    fontFamily = NotoNaskhFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = palette.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = palette.onPrimary,
                    checkedTrackColor = palette.primary,
                ),
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}
