package com.agroflow.feature.empleado.presentation.ui

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agroflow.core.theme.AgroFlowBackground
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowMintSurface
import com.agroflow.core.theme.AppleBlue
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleGreen
import com.agroflow.core.theme.AppleOrange
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassCircleIconButton
import com.agroflow.core.ui.LiquidGlassEmptyState
import com.agroflow.core.ui.LiquidGlassSectionHeader
import com.agroflow.core.ui.LiquidGlassSegmentedControl
import com.agroflow.core.ui.LiquidSegmentItem
import com.agroflow.core.ui.liquidGlassOutlinedFieldColors
import com.agroflow.feature.empleado.presentation.EmpleadoViewModel
import com.agroflow.feature.tasks.data.Task
import com.agroflow.feature.tasks.data.TaskStatus
import com.agroflow.feature.tasks.presentation.ui.StatusBadge
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun WorkerTasksScreen(viewModel: EmpleadoViewModel) {
    val tasks = viewModel.tasks
    val pendingTasks = tasks.filter { safeWorkerStatus(it) == TaskStatus.PENDIENTE }
    val inProgressTasks = tasks.filter { safeWorkerStatus(it) == TaskStatus.EN_PROGRESO }
    val completedTasks = tasks.filter { safeWorkerStatus(it) == TaskStatus.COMPLETADA }

    val orderedAllTasks = remember(tasks) {
        tasks.sortedBy { task ->
            when (safeWorkerStatus(task)) {
                TaskStatus.PENDIENTE -> 0
                TaskStatus.EN_PROGRESO -> 1
                TaskStatus.COMPLETADA -> 2
                TaskStatus.CANCELADA -> 3
            }
        }
    }

    val totalTasks = tasks.size
    val completionRatio = if (totalTasks > 0) completedTasks.size.toFloat() / totalTasks.toFloat() else 0f
    val animatedCompletion by animateFloatAsState(
        targetValue = completionRatio,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "worker_tasks_progress"
    )

    // 0: Todas (muestra todo de inmediato), 1: Pend., 2: Proceso, 3: Hechas
    var selectedStatusTab by remember { mutableIntStateOf(0) }
    var targetStatus by remember { mutableStateOf<TaskStatus?>(null) }
    var selectedTask by remember { mutableStateOf<Task?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val displayedTasks = when (selectedStatusTab) {
        0 -> orderedAllTasks
        1 -> pendingTasks
        2 -> inProgressTasks
        else -> completedTasks
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        LiquidGlassSectionHeader(
            title = "Mis Tareas",
            subtitle = "$totalTasks tareas asignadas",
            trailing = {
                LiquidGlassCircleIconButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Recargar tareas",
                    tint = AgroFlowGreen,
                    size = 42.dp,
                    onClick = { viewModel.loadTasks() }
                )
            }
        )

        Spacer(Modifier.height(12.dp))

        // Compact mobile progress card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            elevation = 6.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tu avance",
                    style = MaterialTheme.typography.labelLarge,
                    color = AppleDarkGrey
                )
                Text(
                    text = "${completedTasks.size} de $totalTasks completadas (${(completionRatio * 100).roundToInt()}%)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AgroFlowGreen
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(AgroFlowGreen.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedCompletion.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(colors = listOf(AgroFlowGreen, AppleGreen)))
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Mobile iOS 26 Sliding Liquid Glass Segmented Tab Control
        val segments = listOf(
            LiquidSegmentItem("Todas", totalTasks, Icons.Rounded.ViewAgenda, AgroFlowGreen),
            LiquidSegmentItem("Pend.", pendingTasks.size, Icons.Rounded.PendingActions, AppleOrange),
            LiquidSegmentItem("Proceso", inProgressTasks.size, Icons.Rounded.Autorenew, AppleBlue),
            LiquidSegmentItem("Hechas", completedTasks.size, Icons.Rounded.CheckCircle, AppleGreen)
        )

        LiquidGlassSegmentedControl(
            items = segments,
            selectedIndex = selectedStatusTab,
            onSelect = { selectedStatusTab = it }
        )

        Spacer(Modifier.height(12.dp))

        // Reactive Full-width Mobile Task List (always live, never frozen by AnimatedContent)
        if (displayedTasks.isEmpty()) {
            val (emptyIcon, emptyTitle, emptySubtitle) = when (selectedStatusTab) {
                0 -> Triple(
                    Icons.Rounded.TaskAlt,
                    "Sin tareas asignadas",
                    "Cuando te asignen labores en la finca aparecerán aquí."
                )
                1 -> Triple(
                    Icons.Rounded.PendingActions,
                    "Sin tareas pendientes",
                    "Excelente trabajo, no tienes tareas por iniciar."
                )
                2 -> Triple(
                    Icons.Rounded.Autorenew,
                    "Sin tareas en proceso",
                    "Inicia una tarea desde Pendiente para verla aquí."
                )
                else -> Triple(
                    Icons.Rounded.CheckCircle,
                    "Sin tareas terminadas",
                    "Tus tareas completadas aparecerán aquí con sus horas y notas."
                )
            }

            LiquidGlassEmptyState(
                icon = emptyIcon,
                title = emptyTitle,
                subtitle = emptySubtitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 2.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(
                    items = displayedTasks,
                    key = { idx, task -> task.id?.takeIf { it.isNotBlank() } ?: "wtask_${task.titulo}_$idx" }
                ) { _, task ->
                    val status = safeWorkerStatus(task)
                    val accentColor = when (status) {
                        TaskStatus.PENDIENTE -> AppleOrange
                        TaskStatus.EN_PROGRESO -> AppleBlue
                        TaskStatus.COMPLETADA -> AppleGreen
                        TaskStatus.CANCELADA -> AppleRed
                    }
                    TaskCardWorker(
                        task = task,
                        accentColor = accentColor,
                        onMoveStatus = { newStatus ->
                            selectedTask = task
                            targetStatus = newStatus
                            showDialog = true
                        },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (showDialog && selectedTask != null && targetStatus != null) {
        var horasText by remember { mutableStateOf("") }
        var novedadesText by remember { mutableStateOf("") }
        val currentDate = remember {
            LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }
        val context = LocalContext.current
        val fieldColors = liquidGlassOutlinedFieldColors()

        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    text = if (targetStatus == TaskStatus.COMPLETADA) "Completar Tarea" else "Mover Tarea",
                    fontWeight = FontWeight.Bold,
                    color = AgroFlowDeepGreen
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Mover '${selectedTask?.titulo}' a ${targetStatus?.name}",
                        color = AppleDarkGrey,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (targetStatus == TaskStatus.COMPLETADA) {
                        OutlinedTextField(
                            value = horasText,
                            onValueChange = { horasText = it },
                            label = { Text("Horas Trabajadas") },
                            leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = novedadesText,
                        onValueChange = { novedadesText = it },
                        label = { Text("Novedades / Comentarios") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Notes, contentDescription = null) },
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Fecha de registro: $currentDate", color = AppleTextSecondary, fontSize = 12.sp)
                }
            },
            confirmButton = {
                LiquidGlassButton(
                    text = if (targetStatus == TaskStatus.COMPLETADA) "Completar" else "Mover",
                    onClick = {
                        val hours = horasText.toDoubleOrNull() ?: 0.0
                        val finalNovedades = "[$currentDate] $novedadesText"
                        val taskId = selectedTask?.id
                        if (!taskId.isNullOrBlank()) {
                            viewModel.updateTaskProgress(taskId, hours, finalNovedades, null, targetStatus!!) {
                                viewModel.loadTasks()
                                Toast.makeText(context, "Estado actualizado con éxito", Toast.LENGTH_SHORT).show()
                            }
                        }
                        showDialog = false
                    },
                    containerColor = AgroFlowGreen,
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar", color = AppleTextSecondary, fontWeight = FontWeight.Medium)
                }
            }
        )
    }
}

private fun safeWorkerStatus(task: Task): TaskStatus {
    @Suppress("USELESS_ELVIS")
    return task.estado ?: TaskStatus.PENDIENTE
}

@Composable
fun TaskCardWorker(
    task: Task,
    accentColor: Color = AgroFlowGreen,
    onMoveStatus: (TaskStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentStatus = safeWorkerStatus(task)
    val targetStatusLeft = when (currentStatus) {
        TaskStatus.EN_PROGRESO -> TaskStatus.PENDIENTE
        TaskStatus.COMPLETADA -> TaskStatus.EN_PROGRESO
        else -> null
    }
    val targetStatusRight = when (currentStatus) {
        TaskStatus.PENDIENTE -> TaskStatus.EN_PROGRESO
        TaskStatus.EN_PROGRESO -> TaskStatus.COMPLETADA
        else -> null
    }

    var rawOffsetX by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val dragThreshold = 110f

    val animatedOffsetX by animateFloatAsState(
        targetValue = rawOffsetX,
        animationSpec = if (isDragging) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
        },
        label = "worker_task_swipe"
    )

    val containerTint = when {
        rawOffsetX > dragThreshold && targetStatusRight != null -> AgroFlowMintSurface
        rawOffsetX < -dragThreshold && targetStatusLeft != null -> Color(0xFFFFF3E0)
        else -> Color.Transparent
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(animatedOffsetX.roundToInt(), 0) }
            .pointerInput(currentStatus) {
                detectHorizontalDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        if (rawOffsetX > dragThreshold && targetStatusRight != null) {
                            onMoveStatus(targetStatusRight)
                        } else if (rawOffsetX < -dragThreshold && targetStatusLeft != null) {
                            onMoveStatus(targetStatusLeft)
                        }
                        rawOffsetX = 0f
                    },
                    onDragCancel = {
                        isDragging = false
                        rawOffsetX = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val minX = if (targetStatusLeft != null) -160f else -24f
                    val maxX = if (targetStatusRight != null) 160f else 24f
                    rawOffsetX = (rawOffsetX + dragAmount).coerceIn(minX, maxX)
                }
            },
        cornerRadius = 24.dp,
        containerTint = containerTint,
        borderColor = accentColor.copy(alpha = 0.28f),
        elevation = if (isDragging) 14.dp else 8.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        if (isDragging) {
            val (hintIcon, hintText) = when {
                rawOffsetX > 20f && targetStatusRight != null ->
                    Icons.AutoMirrored.Rounded.ArrowForward to "Soltar para continuar"
                rawOffsetX < -20f && targetStatusLeft != null ->
                    Icons.AutoMirrored.Rounded.ArrowBack to "Soltar para regresar"
                else ->
                    Icons.Rounded.SwapHoriz to "Desliza para cambiar estado"
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(hintIcon, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(hintText, style = MaterialTheme.typography.labelSmall, color = accentColor, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = task.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppleDarkGrey,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(status = currentStatus)
        }

        if (!task.descripcion.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = task.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = AppleDarkGrey.copy(alpha = 0.78f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (currentStatus == TaskStatus.COMPLETADA || !task.novedades.isNullOrBlank()) {
            if (task.horasEfectivas > 0) {
                Spacer(Modifier.height(10.dp))
                val hours = task.horasEfectivas.toInt()
                val minutes = ((task.horasEfectivas - hours) * 60).toInt()
                Surface(
                    shape = CircleShape,
                    color = AgroFlowGreen.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, AgroFlowGreen.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = AgroFlowGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Demoró: ${hours}h ${minutes}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = AgroFlowDeepGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (!task.novedades.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AgroFlowBackground.copy(alpha = 0.72f))
                        .border(1.dp, AgroFlowGreen.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Notes,
                        contentDescription = null,
                        tint = AgroFlowGreen,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = task.novedades,
                        style = MaterialTheme.typography.bodySmall,
                        color = AppleDarkGrey.copy(alpha = 0.85f),
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }

        if (targetStatusLeft != null || targetStatusRight != null) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = AgroFlowGreen.copy(alpha = 0.12f))
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (targetStatusLeft != null) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, AgroFlowGreen.copy(alpha = 0.24f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { onMoveStatus(targetStatusLeft) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = AgroFlowDeepGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (targetStatusLeft == TaskStatus.PENDIENTE) "Pendiente" else "En Proceso",
                                style = MaterialTheme.typography.labelLarge,
                                color = AgroFlowDeepGreen,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (targetStatusRight != null) {
                    val isStarting = targetStatusRight == TaskStatus.EN_PROGRESO
                    val btnColor = if (isStarting) AppleBlue else AgroFlowGreen
                    Surface(
                        shape = CircleShape,
                        color = btnColor,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { onMoveStatus(targetStatusRight) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isStarting) "Iniciar" else "Completar",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (isStarting) Icons.Rounded.PlayArrow else Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
