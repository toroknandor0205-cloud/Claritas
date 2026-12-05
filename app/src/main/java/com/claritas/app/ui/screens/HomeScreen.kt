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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.claritas.app.data.Task
import com.claritas.app.ui.theme.Accent
import com.claritas.app.ui.theme.Background
import com.claritas.app.ui.theme.Elevated
import com.claritas.app.ui.theme.PrimaryText
import com.claritas.app.ui.theme.SecondaryText
import com.claritas.app.ui.theme.Surface
import com.claritas.app.ui.viewmodel.HomeViewModel
import com.claritas.app.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    taskViewModel: TaskViewModel,
    onNavigateToFocus: () -> Unit,
    onNavigateToTasks: () -> Unit
) {
    val tasks by viewModel.todayTasks.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val events by viewModel.upcomingEvents.collectAsState()

    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }
    val now = remember { Date() }

    Box(modifier = Modifier.fillMaxSize().background(Background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Greeting
            Text(
                text = "Hello,",
                style = MaterialTheme.typography.bodyLarge,
                color = SecondaryText
            )
            Text(
                text = "Liam.",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Medium),
                color = PrimaryText
            )

            Spacer(Modifier = Modifier.height(24.dp))

            // Large time
            Text(
                text = timeFormat.format(now),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1).sp
                ),
                color = PrimaryText
            )
            Text(
                text = dateFormat.format(now),
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Daily progress card
            Surface(
                color = Elevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Circular progress
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                        Canvas(modifier = Modifier.size(52.dp)) {
                            val stroke = 5.dp.toPx()
                            drawArc(
                                color = Color(0xFF2A303A),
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
                                sweepAngle = 360f * (progress.percent / 100f),
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                                size = Size(size.width - stroke, size.height - stroke),
                                topLeft = Offset(stroke / 2, stroke / 2)
                            )
                        }
                        Text(
                            text = "${progress.percent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryText,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily progress",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText
                        )
                        Text(
                            text = "${progress.completed} of ${progress.total} tasks done",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Today section
            Text(
                text = "Today",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText
            )
            Spacer(modifier = Modifier.height(12.dp))

            tasks.take(5).forEach { task ->
                TaskRow(
                    task = task,
                    onToggle = { taskViewModel.toggleTask(task) }
                )
            }

            if (tasks.isEmpty()) {
                Text(
                    text = "No tasks for today",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Next event
            if (events.isNotEmpty()) {
                val event = events.first()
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
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = Accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Next event",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                            Text(
                                text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(event.startTime)) +
                                        " – ${event.title}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = PrimaryText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        // FAB
        FloatingActionButton(
            onClick = onNavigateToTasks,
            containerColor = Accent,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }
    }
}

@Composable
private fun TaskRow(task: Task, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggle, modifier = Modifier.size(28.dp)) {
            Icon(
                imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (task.isCompleted) Accent else SecondaryText,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = task.title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (task.isCompleted) SecondaryText else PrimaryText
        )
    }
}
