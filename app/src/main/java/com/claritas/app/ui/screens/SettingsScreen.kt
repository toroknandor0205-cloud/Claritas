package com.claritas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.claritas.app.ui.theme.Accent
import com.claritas.app.ui.theme.Background
import com.claritas.app.ui.theme.Elevated
import com.claritas.app.ui.theme.PrimaryText
import com.claritas.app.ui.theme.SecondaryText
import com.claritas.app.ui.theme.Surface

@Composable
fun SettingsScreen() {
    var darkTheme by remember { mutableStateOf(true) }
    var notifications by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = PrimaryText
        )

        Spacer(modifier = Modifier.height(24.dp))

        SettingsItem(
            icon = Icons.Outlined.DarkMode,
            title = "Appearance",
            subtitle = "Dark theme",
            trailing = {
                Switch(
                    checked = darkTheme,
                    onCheckedChange = { darkTheme = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PrimaryText,
                        checkedTrackColor = Accent,
                        uncheckedThumbColor = SecondaryText,
                        uncheckedTrackColor = Elevated
                    )
                )
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Palette,
            title = "Accent colour",
            subtitle = "Blue",
            trailing = {
                Surface(
                    color = Accent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.size(24.dp)
                ) {}
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Notifications,
            title = "Notifications",
            subtitle = null,
            trailing = {
                Switch(
                    checked = notifications,
                    onCheckedChange = { notifications = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PrimaryText,
                        checkedTrackColor = Accent,
                        uncheckedThumbColor = SecondaryText,
                        uncheckedTrackColor = Elevated
                    )
                )
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Timer,
            title = "Focus timer",
            subtitle = "Default 25 min",
            trailing = null
        )

        SettingsItem(
            icon = Icons.Outlined.Info,
            title = "About Claritas",
            subtitle = null,
            trailing = null
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "App version  1.0.0",
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    trailing: @Composable (() -> Unit)?
) {
    Surface(
        color = Surface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }
            trailing?.invoke()
        }
    }
}
