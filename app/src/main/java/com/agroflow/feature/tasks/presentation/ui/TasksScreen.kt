package com.agroflow.feature.tasks.presentation.ui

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agroflow.core.session.SessionManager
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
import com.agroflow.core.ui.liquidGlassTextFieldColors
import com.agroflow.feature.personnel.data.Trabajador
import com.agroflow.feature.personnel.presentation.PersonnelViewModel
import com.agroflow.feature.tasks.data.CreateTaskRequest
import com.agroflow.feature.tasks.data.Task
import com.agroflow.feature.tasks.data.TaskStatus
import com.agroflow.feature.tasks.data.UpdateProgressRequest
import com.agroflow.feature.tasks.presentation.TaskUiState
import com.agroflow.feature.tasks.presentation.TaskViewModel
import kotlin.math.roundToInt

@Composable
fun StatusBadge(status: TaskStatus) {
    val (bgColor, textColor, label) = when (status) {
        TaskStatus.PENDIENTE -> Triple(Color(0xFFFFF2E6), AppleOrange, "Pendiente")
        TaskStatus.COMPLETADA -> Triple(Color(0xFFE6F9F1), AppleGreen, "Completada")
        TaskStatus.CANCELADA -> Triple(Color(0xFFFFEBEB), AppleRed, "Cancelada")
        else -> Triple(Color(0xFFE6F2FF), AppleBlue, "En Progreso")
    }

    Surface(
        color = bgColor,
        shape = CircleShape,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.28f))
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SeverityBadge(severity: String) {
    val (bgColor, textColor, label) = when (severity.uppercase()) {
        "BAJO" -> Triple(Color(0xFFE6F9F1), AppleGreen, "Bajo")
        "MEDIO" -> Triple(Color(0xFFFFF2E6), AppleOrange, "Medio")
        "ALTO" -> Triple(Color(0xFFFFEBEB), AppleRed, "Alto")
        else -> Triple(Color(0xFFF3F6F4), AppleTextSecondary, severity)
    }

    Surface(
        color = bgColor,
        shape = CircleShape,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.25f)),
        modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    personnelViewModel: PersonnelViewModel,
    taskViewModel: TaskViewModel = viewModel()
) {
    val finca = personnelViewModel.selectedFinca ?: personnelViewModel.fincas.firstOrNull()
    val isTrabajador = SessionManager.roleId?.equals(SessionManager.ROLE_TRABAJADOR, ignoreCase = true) == true

    LaunchedEffect(Unit) {
        if (personnelViewModel.fincas.isEmpty()) {
            personnelViewModel.loadFincas()
        }
    }

    LaunchedEffect(personnelViewModel.fincas) {
        if (personnelViewModel.selectedFinca == null && personnelViewModel.fincas.isNotEmpty()) {
            personnelViewModel.selectedFinca = personnelViewModel.fincas.first()
        }
    }

    LaunchedEffect(finca?.id) {
        val currentFinca = finca
        if (currentFinca != null) {
            taskViewModel.loadTasksByFinca(currentFinca.id)
            personnelViewModel.loadTrabajadores(currentFinca.id)
        } else {
            personnelViewModel.loadTrabajadores()
        }
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    // 0: Todas (muestra todo de inmediato), 1: Pendiente, 2: En Proceso, 3: Terminado
    var selectedStatusTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (finca == null) {
            LiquidGlassEmptyState(
                icon = Icons.Rounded.Agriculture,
                title = "Selecciona una finca",
                subtitle = "Por favor, selecciona una finca para ver sus tareas.",
                actionLabel = if (!isTrabajador) "Cargar Fincas" else null,
                onAction = if (!isTrabajador) { { personnelViewModel.loadFincas() } } else null
            )
            return@Column
        }

        val allTasks = taskViewModel.tasks
        val pendingTasks = allTasks.filter { safeTaskStatus(it) == TaskStatus.PENDIENTE }
        val inProgressTasks = allTasks.filter { safeTaskStatus(it) == TaskStatus.EN_PROGRESO }
        val completedTasks = allTasks.filter { safeTaskStatus(it) == TaskStatus.COMPLETADA }

        val orderedAllTasks = remember(allTasks) {
            allTasks.sortedBy { task ->
                when (safeTaskStatus(task)) {
                    TaskStatus.PENDIENTE -> 0
                    TaskStatus.EN_PROGRESO -> 1
                    TaskStatus.COMPLETADA -> 2
                    TaskStatus.CANCELADA -> 3
                }
            }
        }

        val displayedTasks = when (selectedStatusTab) {
            0 -> orderedAllTasks
            1 -> pendingTasks
            2 -> inProgressTasks
            else -> completedTasks
        }

        val totalTasks = allTasks.size
        val completionRatio = if (totalTasks > 0) completedTasks.size.toFloat() / totalTasks.toFloat() else 0f
        val animatedCompletion by animateFloatAsState(
            targetValue = completionRatio,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            label = "tasks_completion_progress"
        )

        val workerNameMap = remember(personnelViewModel.trabajadores) {
            buildMap {
                personnelViewModel.trabajadores.forEach { t ->
                    put(t.id, t.nombreCompleto)
                    t.usuarioId?.let { uid -> put(uid, t.nombreCompleto) }
                }
            }
        }

        val onStatusChangeHandler: (Task, TaskStatus) -> Unit = remember(finca.id) {
            { task, newStatus ->
                val taskId = task.id
                if (!taskId.isNullOrBlank()) {
                    taskViewModel.updateProgress(
                        taskId,
                        UpdateProgressRequest(
                            task.trabajadorId,
                            task.horasReales ?: 0.0,
                            task.novedades ?: "",
                            task.severidadNovedad,
                            newStatus
                        )
                    ) {
                        taskViewModel.loadTasksByFinca(finca.id)
                    }
                }
            }
        }

        // 1. Header + Refresh + New Task Action
        LiquidGlassSectionHeader(
            title = "Gestión de Tareas",
            subtitle = "Finca: ${finca.nombre}",
            trailing = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassCircleIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Recargar tareas",
                        tint = AgroFlowGreen,
                        size = 42.dp,
                        onClick = { taskViewModel.loadTasksByFinca(finca.id) }
                    )
                    if (!isTrabajador) {
                        LiquidGlassButton(
                            text = "Nueva",
                            icon = Icons.Rounded.Add,
                            onClick = {
                                personnelViewModel.loadTrabajadores(finca.id)
                                showCreateDialog = true
                            },
                            height = 42.dp
                        )
                    }
                }
            }
        )

        Spacer(Modifier.height(12.dp))

        // 2. Compact Mobile Progress Overview Card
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
                    text = "Progreso de la finca",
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

        if (taskViewModel.uiState is TaskUiState.Loading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape),
                color = AgroFlowGreen
            )
            Spacer(Modifier.height(10.dp))
        }

        if (taskViewModel.uiState is TaskUiState.Error) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = (taskViewModel.uiState as TaskUiState.Error).message,
                    color = AppleRed,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))
                LiquidGlassButton(
                    text = "Reintentar",
                    onClick = { taskViewModel.loadTasksByFinca(finca.id) },
                    height = 40.dp
                )
            }
        }

        // 3. Mobile-first Sliding Liquid Glass Segmented Tab Control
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

        // 4. Reactive Full-width Mobile Task List (NO stale AnimatedContent cache!)
        if (displayedTasks.isEmpty()) {
            val (emptyIcon, emptyTitle, emptySubtitle) = when (selectedStatusTab) {
                0 -> Triple(
                    Icons.Rounded.TaskAlt,
                    "Sin tareas registradas",
                    "Crea la primera tarea con el botón Nueva para asignarla a tu equipo."
                )
                1 -> Triple(
                    Icons.Rounded.PendingActions,
                    "Sin tareas pendientes",
                    "Todas las tareas asignadas están en marcha o terminadas."
                )
                2 -> Triple(
                    Icons.Rounded.Autorenew,
                    "Nada en proceso ahora",
                    "Inicia una tarea pendiente o deslízala a la derecha para comenzar."
                )
                else -> Triple(
                    Icons.Rounded.CheckCircle,
                    "Aún sin tareas terminadas",
                    "Cuando se completen las labores aparecerán aquí con su registro."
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
                    key = { idx, t -> t.id?.takeIf { it.isNotBlank() } ?: "task_${t.titulo}_$idx" }
                ) { _, task ->
                    val status = safeTaskStatus(task)
                    val accentColor = statusAccentColor(status)
                    val workerName = workerNameMap[task.trabajadorId] ?: "Trabajador"
                    MobileTaskCard(
                        task = task,
                        workerName = workerName,
                        currentStatus = status,
                        accentColor = accentColor,
                        onMoveStatus = { newStatus -> onStatusChangeHandler(task, newStatus) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        var titulo by remember { mutableStateOf("") }
        var descripcion by remember { mutableStateOf("") }
        var expanded by remember { mutableStateOf(false) }
        var trabajador by remember { mutableStateOf<Trabajador?>(null) }
        val listaTrabajadores = personnelViewModel.trabajadores
        val fieldColors = liquidGlassTextFieldColors(containerColor = AgroFlowBackground.copy(alpha = 0.85f))

        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    text = "Asignar Nueva Tarea",
                    color = AgroFlowDeepGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Selecciona el trabajador y completa los detalles de la labor:",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppleTextSecondary
                    )
                    Spacer(Modifier.height(12.dp))

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        TextField(
                            value = trabajador?.nombreCompleto
                                ?: if (listaTrabajadores.isEmpty()) "Sin trabajadores registrados" else "Seleccionar Trabajador",
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            colors = fieldColors,
                            shape = RoundedCornerShape(16.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            containerColor = Color.White.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            if (listaTrabajadores.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No hay trabajadores. Pulsa para recargar", color = AppleRed) },
                                    onClick = { personnelViewModel.loadTrabajadores(finca?.id) }
                                )
                            } else {
                                listaTrabajadores.forEach { t ->
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = AgroFlowGreen) },
                                        text = {
                                            Column {
                                                Text(t.nombreCompleto, fontWeight = FontWeight.Bold, color = AppleDarkGrey)
                                                Text(
                                                    "Doc: ${t.documento} • Tarifa: \$${t.tarifaHora}/h",
                                                    fontSize = 12.sp,
                                                    color = AppleTextSecondary
                                                )
                                            }
                                        },
                                        onClick = {
                                            trabajador = t
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    TextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        placeholder = { Text("Título de la tarea (Ej: Podar lote 2)") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        placeholder = { Text("Descripción de la labor a realizar...") },
                        maxLines = 3,
                        colors = fieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Asignar y Notificar",
                    enabled = trabajador != null && titulo.isNotBlank(),
                    onClick = {
                        val t = trabajador
                        val fincaId = finca?.id ?: t?.fincaId
                        if (t != null && titulo.isNotBlank() && fincaId != null) {
                            val request = CreateTaskRequest(
                                fincaId = fincaId,
                                trabajadorId = t.id,
                                loteId = null,
                                titulo = titulo,
                                descripcion = descripcion,
                                estado = TaskStatus.PENDIENTE
                            )
                            taskViewModel.createTask(request) {
                                taskViewModel.loadTasksByFinca(fincaId)
                                showCreateDialog = false
                            }
                        }
                    },
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            }
        )
    }
}

private fun safeTaskStatus(task: Task): TaskStatus {
    // Gson can inject null into non-null Kotlin enum fields if backend sends unknown/null value
    @Suppress("USELESS_ELVIS")
    return task.estado ?: TaskStatus.PENDIENTE
}

private fun statusAccentColor(status: TaskStatus): Color = when (status) {
    TaskStatus.PENDIENTE -> AppleOrange
    TaskStatus.EN_PROGRESO -> AppleBlue
    TaskStatus.COMPLETADA -> AppleGreen
    TaskStatus.CANCELADA -> AppleRed
}

/**
 * Full-width mobile Liquid Glass task card with clear visual hierarchy,
 * one-hand thumb action pills, and smooth conflict-free horizontal swipe.
 */
@Composable
private fun MobileTaskCard(
    task: Task,
    workerName: String,
    currentStatus: TaskStatus,
    accentColor: Color,
    onMoveStatus: (TaskStatus) -> Unit,
    modifier: Modifier = Modifier
) {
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
        label = "mobile_task_swipe"
    )

    val targetStatusRight = when (currentStatus) {
        TaskStatus.PENDIENTE -> TaskStatus.EN_PROGRESO
        TaskStatus.EN_PROGRESO -> TaskStatus.COMPLETADA
        else -> null
    }

    val targetStatusLeft = when (currentStatus) {
        TaskStatus.COMPLETADA -> TaskStatus.EN_PROGRESO
        TaskStatus.EN_PROGRESO -> TaskStatus.PENDIENTE
        else -> null
    }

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
                    Icons.AutoMirrored.Rounded.ArrowForward to "Soltar para mover a ${statusDisplayName(targetStatusRight)}"
                rawOffsetX < -20f && targetStatusLeft != null ->
                    Icons.AutoMirrored.Rounded.ArrowBack to "Soltar para regresar a ${statusDisplayName(targetStatusLeft)}"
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
                Icon(
                    imageVector = hintIcon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = hintText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Top Row: Accent bar + Title + Status Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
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
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = task.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = AppleDarkGrey.copy(alpha = 0.78f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Metadata Pills Row (Worker + Hours)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = AgroFlowGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = workerName,
                        style = MaterialTheme.typography.labelMedium,
                        color = AgroFlowDeepGreen,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (task.horasEfectivas > 0.0) {
                val hours = task.horasEfectivas.toInt()
                val minutes = ((task.horasEfectivas - hours) * 60).toInt()
                val timeLabel = if (minutes > 0) "${hours}h ${minutes}m" else "${task.horasEfectivas}h"
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.70f),
                    border = BorderStroke(1.dp, AgroFlowGreen.copy(alpha = 0.16f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (currentStatus == TaskStatus.COMPLETADA) Icons.Rounded.Schedule else Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = AppleTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = AppleDarkGrey,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (!task.novedades.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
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

        if (targetStatusLeft != null || targetStatusRight != null) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = AgroFlowGreen.copy(alpha = 0.12f))
            Spacer(modifier = Modifier.height(10.dp))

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
                                imageVector = if (isStarting) Icons.Rounded.PlayArrow else Icons.Rounded.CheckCircle,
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

private fun statusDisplayName(status: TaskStatus): String = when (status) {
    TaskStatus.PENDIENTE -> "Pendiente"
    TaskStatus.EN_PROGRESO -> "En Proceso"
    TaskStatus.COMPLETADA -> "Terminado"
    TaskStatus.CANCELADA -> "Cancelada"
}
