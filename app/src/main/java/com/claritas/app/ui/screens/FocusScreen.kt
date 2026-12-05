package com.claritas.app.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claritas.app.ui.theme.Accent
import com.claritas.app.ui.theme.Background
import com.claritas.app.ui.theme.Border
import com.claritas.app.ui.theme.Elevated
import com.claritas.app.ui.theme.PrimaryText
import com.claritas.app.ui.theme.SecondaryText
import com.claritas.app.ui.theme.Surface
import com.claritas.app.ui.viewmodel.FocusViewModel
import com.claritas.app.ui.viewmodel.TimerState

@Composable
fun FocusScreen(viewModel: FocusViewModel) {
    val remaining by viewModel.remainingSeconds.collectAsState()
    val total by viewModel.totalSeconds.collectAsState()
    val state by viewModel.timerState.collectAsState()
    val sessions by viewModel.sessionsThisWeek.collectAsState()

    val progress = if (total > 0) 1f - (remaining.toFloat() / total) else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Focus",
            style = MaterialTheme.typography.headlineMedium,
            color = PrimaryText,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Circular timer
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
            Canvas(modifier = Modifier.size(240.dp)) {
                val stroke = 10.dp.toPx()
                drawArc(
                    color = Border,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    size = Size(size.width - stroke, size.height - stroke),
                    topLeft = Offset(stroke / 2, stroke / 2)
                )
                drawArc(
                    color = Accent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    size = Size(size.width - stroke, size.height - stroke),
                    topLeft = Offset(stroke / 2, stroke / 2)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = viewModel.formatTime(remaining),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Light,
                        fontSize = 48.sp
                    ),
                    color = PrimaryText
                )
                Text(
                    text = "Focus",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Play / Pause button
        Button(
            onClick = {
                when (state) {
                    TimerState.Running -> viewModel.pause()
                    else -> viewModel.start()
                }
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            modifier = Modifier.size(72.dp)
        ) {
            Icon(
                imageVector = if (state == TimerState.Running) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = Color.White
            )
        }

        if (state != TimerState.Idle) {
            Spacer(modifier = Modifier.height(12.dp))
            IconButton(onClick = { viewModel.reset() }) {
                Icon(Icons.Default.Stop, contentDescription = "Reset", tint = SecondaryText)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Duration chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(25, 15, 45).forEach { min ->
                val selected = total == min * 60
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.setDuration(min) },
                    label = { Text("$min min") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Accent,
                        selectedLabelColor = Color.White,
                        containerColor = Elevated,
                        labelColor = SecondaryText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = Border,
                        selectedBorderColor = Accent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Sessions this week
        Surface(
            color = Elevated,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.BarChart,
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Focus sessions",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText
                    )
                    Text(
                        text = "$sessions this week",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
