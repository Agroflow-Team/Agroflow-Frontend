package com.agroflow.feature.empleado.presentation.ui

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agroflow.core.session.SessionManager
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowMintSurface
import com.agroflow.core.theme.AppleBlue
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleGreen
import com.agroflow.core.theme.AppleOrange
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.LiquidGlassAccentCard
import com.agroflow.core.ui.LiquidGlassAnimatedEntry
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassCircleIconButton
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.LiquidGlassUserAvatar
import com.agroflow.feature.empleado.presentation.EmpleadoViewModel
import com.agroflow.feature.tasks.data.TaskStatus

@Composable
fun WorkerHomeScreen(viewModel: EmpleadoViewModel, onNavigateToTasks: () -> Unit = {}) {
    val userName = viewModel.nombreTrabajador ?: SessionManager.userEmail ?: "Trabajador"
    val misTareas = viewModel.tasks
    val totalHoras = viewModel.totalHorasTrabajadas

    val taskCounts = remember(misTareas) {
        Triple(
            misTareas.count { it.estado == TaskStatus.PENDIENTE },
            misTareas.count { it.estado == TaskStatus.EN_PROGRESO },
            misTareas.count { it.estado == TaskStatus.COMPLETADA }
        )
    }
    val pendingCount = taskCounts.first
    val inProgressCount = taskCounts.second
    val completedCount = taskCounts.third

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            LiquidGlassAnimatedEntry(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        LiquidGlassUserAvatar(
                            photoUrl = SessionManager.userPhotoUri,
                            displayName = userName,
                            size = 52.dp,
                            showOnlineDot = true,
                            darkSurface = false
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "¡Hola, $userName!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = AppleDarkGrey
                            )
                            Text(
                                text = "Bienvenido a tu panel de control.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AppleTextSecondary
                            )
                            viewModel.lastError?.let { errorMsg ->
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(errorMsg, fontSize = 12.sp, color = AppleRed)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    LiquidGlassCircleIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Refrescar",
                        tint = AgroFlowGreen,
                        onClick = { viewModel.loadTasks() }
                    )
                }
            }
        }

        item(key = "clock_in") {
            LiquidGlassAnimatedEntry(index = 1) {
                var isClockedIn by remember { mutableStateOf(false) }
                val context = LocalContext.current

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerTint = if (isClockedIn) AgroFlowMintSurface else Color.Transparent,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            LiquidGlassIconBadge(
                                icon = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = if (isClockedIn) AgroFlowGreen else AppleTextSecondary,
                                size = 46.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Fichaje",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AppleDarkGrey
                                )
                                Text(
                                    text = if (isClockedIn) "Jornada Activa" else "Jornada Finalizada",
                                    color = if (isClockedIn) AgroFlowGreen else AppleTextSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        LiquidGlassButton(
                            text = if (isClockedIn) "Terminar" else "Iniciar",
                            icon = if (isClockedIn) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            onClick = {
                                isClockedIn = !isClockedIn
                                Toast.makeText(
                                    context,
                                    if (isClockedIn) "Jornada Iniciada" else "Jornada Finalizada",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            containerColor = if (isClockedIn) AppleRed else AgroFlowGreen,
                            height = 44.dp
                        )
                    }
                }
            }
        }

        // Bento 2-col KPI strip: Alertas + Horas
        item(key = "kpi_row") {
            LiquidGlassAnimatedEntry(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.NotificationsActive,
                            contentDescription = "Alerta",
                            tint = AppleOrange,
                            size = 42.dp,
                            iconSize = 21.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "$pendingCount",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppleDarkGrey
                        )
                        Text(
                            text = if (pendingCount > 0) "Pendientes" else "Sin urgentes",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppleTextSecondary
                        )
                    }

                    LiquidGlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.Schedule,
                            contentDescription = "Horas",
                            tint = AgroFlowGreen,
                            size = 42.dp,
                            iconSize = 21.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${totalHoras}h",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgroFlowGreen
                        )
                        Text(
                            text = "Horas reportadas",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppleTextSecondary
                        )
                    }
                }
            }
        }

        item(key = "mis_tareas") {
            LiquidGlassAnimatedEntry(index = 3) {
                LiquidGlassAccentCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = AgroFlowGreen,
                    secondaryColor = AgroFlowDeepGreen,
                    shimmerSweep = true,
                    onClick = onNavigateToTasks
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.20f))
                                    .border(1.dp, Color.White.copy(alpha = 0.38f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TaskAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Mis Tareas",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${misTareas.size} asignadas en total",
                                    color = Color.White.copy(alpha = 0.84f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = "Ir",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        item(key = "weekly_chart") {
            LiquidGlassAnimatedEntry(index = 4) {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.PieChart,
                            contentDescription = null,
                            tint = AgroFlowGreen,
                            size = 38.dp,
                            iconSize = 20.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Progreso Semanal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AppleDarkGrey
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    TaskPieChart(
                        completed = completedCount,
                        inProgress = inProgressCount,
                        pending = pendingCount
                    )
                }
            }
        }
    }
}

@Composable
fun TaskPieChart(completed: Int, inProgress: Int, pending: Int) {
    val total = completed + inProgress + pending
    if (total == 0) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No hay tareas asignadas", color = AppleTextSecondary)
        }
        return
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(total) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
    }

    val completedColor = AppleGreen
    val inProgressColor = AppleBlue
    val pendingColor = AppleOrange

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(128.dp)) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val p = progress.value
                val completedAngle = (completed.toFloat() / total) * 360f * p
                val inProgressAngle = (inProgress.toFloat() / total) * 360f * p
                val pendingAngle = (pending.toFloat() / total) * 360f * p
                val stroke = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Butt)

                var startAngle = -90f
                if (completed > 0) {
                    drawArc(
                        color = completedColor,
                        startAngle = startAngle,
                        sweepAngle = completedAngle,
                        useCenter = false,
                        style = stroke
                    )
                    startAngle += completedAngle
                }
                if (inProgress > 0) {
                    drawArc(
                        color = inProgressColor,
                        startAngle = startAngle,
                        sweepAngle = inProgressAngle,
                        useCenter = false,
                        style = stroke
                    )
                    startAngle += inProgressAngle
                }
                if (pending > 0) {
                    drawArc(
                        color = pendingColor,
                        startAngle = startAngle,
                        sweepAngle = pendingAngle,
                        useCenter = false,
                        style = stroke
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$total",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = AppleDarkGrey
                )
                Text(
                    text = "tareas",
                    fontSize = 11.sp,
                    color = AppleTextSecondary
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LegendItem(color = completedColor, text = "Completadas ($completed)")
            LegendItem(color = inProgressColor, text = "En Proceso ($inProgress)")
            LegendItem(color = pendingColor, text = "Pendientes ($pending)")
        }
    }
}

@Composable
fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = AppleDarkGrey, fontWeight = FontWeight.Medium)
    }
}
