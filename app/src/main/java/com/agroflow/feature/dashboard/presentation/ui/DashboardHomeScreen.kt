package com.agroflow.feature.dashboard.presentation.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agroflow.R
import com.agroflow.core.session.SessionManager
import com.agroflow.core.theme.AgroFlowBackground
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowJade
import com.agroflow.core.theme.AgroFlowMintSoft
import com.agroflow.core.theme.AppleBlue
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleGreen
import com.agroflow.core.theme.AppleOrange
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.LiquidGlassAccentCard
import com.agroflow.core.ui.LiquidGlassAnimatedEntry
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.LiquidGlassUserAvatar
import com.agroflow.core.ui.formatCurrencyCOP
import com.agroflow.core.ui.liquidGlassTextFieldColors
import com.agroflow.core.ui.shimmerEffect
import com.agroflow.feature.dashboard.data.CurrentWeather
import com.agroflow.feature.dashboard.presentation.DashboardViewModel
import com.agroflow.feature.finance.data.BalanceResponse
import com.agroflow.feature.finance.presentation.FinanceViewModel
import com.agroflow.feature.inventory.data.InventoryItem
import com.agroflow.feature.inventory.presentation.InventoryViewModel
import com.agroflow.feature.personnel.presentation.PersonnelViewModel
import com.agroflow.feature.tasks.data.Task
import com.agroflow.feature.tasks.data.TaskStatus
import com.agroflow.feature.tasks.presentation.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardHomeScreen(
    financeViewModel: FinanceViewModel = viewModel(),
    inventoryViewModel: InventoryViewModel = viewModel(),
    personnelViewModel: PersonnelViewModel = viewModel(),
    taskViewModel: TaskViewModel = viewModel(),
    dashboardViewModel: DashboardViewModel = viewModel(),
    onNavigateToTab: (Int) -> Unit = {}
) {
    val userName = SessionManager.userName ?: SessionManager.userEmail ?: "Usuario"
    val selectedFinca = personnelViewModel.selectedFinca
    val isTrabajador = SessionManager.roleId?.equals(SessionManager.ROLE_TRABAJADOR, ignoreCase = true) == true

    LaunchedEffect(selectedFinca) {
        if (!isTrabajador) {
            selectedFinca?.id?.let { fincaId ->
                financeViewModel.loadBalance(fincaId)
                inventoryViewModel.loadInventory(fincaId)
                dashboardViewModel.loadWeather()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (isTrabajador) {
            SessionManager.userId?.let { taskViewModel.loadTasksForWorker(it) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            LiquidGlassAnimatedEntry(index = 0) {
                HeaderRow(userName = userName)
            }
        }

        if (isTrabajador) {
            val misTareas = taskViewModel.tasks
            val pendingCount = misTareas.count { it.estado == TaskStatus.PENDIENTE }

            item(key = "worker_alerts") {
                LiquidGlassAnimatedEntry(index = 1) {
                    TaskAlertsCard(pendingCount)
                }
            }
            item(key = "worker_tasks") {
                LiquidGlassAnimatedEntry(index = 2) {
                    MisTareasCard(misTareas.size, onNavigateToTab)
                }
            }
            item(key = "worker_progress") {
                LiquidGlassAnimatedEntry(index = 3) {
                    WeeklyProgressChartCard(misTareas)
                }
            }
        } else {
            item(key = "fincas") {
                LiquidGlassAnimatedEntry(index = 1) {
                    FincasSelectionCard(personnelViewModel = personnelViewModel)
                }
            }

            item(key = "weather") {
                LiquidGlassAnimatedEntry(index = 2) {
                    val weather by dashboardViewModel.weather.collectAsState()
                    WeatherCard(weather)
                }
            }

            // Apple 2026 Bento 2x2 Quick Actions Grid (Empleados, Tareas, Inventario, Finanzas)
            item(key = "bento_row_1") {
                LiquidGlassAnimatedEntry(index = 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoActionTile(
                            title = "Empleados",
                            subtitle = "Administrar personal",
                            icon = Icons.Rounded.Groups,
                            tint = AgroFlowGreen,
                            onClick = { onNavigateToTab(2) },
                            modifier = Modifier.weight(1f)
                        )
                        BentoActionTile(
                            title = "Tareas",
                            subtitle = "Asignar y seguir",
                            icon = Icons.AutoMirrored.Rounded.Assignment,
                            tint = AgroFlowDeepGreen,
                            onClick = { onNavigateToTab(3) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "bento_row_2") {
                LiquidGlassAnimatedEntry(index = 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoActionTile(
                            title = "Inventario",
                            subtitle = "${inventoryViewModel.items.size} ítems activos",
                            icon = Icons.Rounded.Inventory2,
                            tint = AgroFlowGreen,
                            onClick = { onNavigateToTab(1) },
                            modifier = Modifier.weight(1f)
                        )
                        BentoActionTile(
                            title = "Finanzas",
                            subtitle = "Flujo y balance",
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            tint = AgroFlowDeepGreen,
                            onClick = { onNavigateToTab(6) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "finance_chart") {
                LiquidGlassAnimatedEntry(index = 5) {
                    FinanceChartCard(balance = financeViewModel.balance)
                }
            }

            item(key = "inventory_chart") {
                LiquidGlassAnimatedEntry(index = 6) {
                    InventoryChartCard(items = inventoryViewModel.items)
                }
            }
        }
    }
}

@Composable
private fun BentoActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 24.dp,
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            LiquidGlassIconBadge(
                icon = icon,
                contentDescription = title,
                tint = tint,
                size = 44.dp,
                iconSize = 22.dp,
                shape = RoundedCornerShape(14.dp)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = AppleTextSecondary.copy(alpha = 0.7f),
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(13.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AppleDarkGrey
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = AppleTextSecondary
        )
    }
}

@Composable
fun HeaderRow(userName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Hola, $userName",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = AppleDarkGrey
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Bienvenido a tu panel de control",
                style = MaterialTheme.typography.bodyMedium,
                color = AppleTextSecondary
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        val userPhoto = SessionManager.userPhotoUri
        if (!userPhoto.isNullOrBlank()) {
            LiquidGlassUserAvatar(
                photoUrl = userPhoto,
                displayName = userName,
                size = 54.dp,
                showOnlineDot = true,
                darkSurface = false
            )
        } else {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(10.dp, CircleShape, ambientColor = AgroFlowDeepGreen.copy(alpha = 0.24f))
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.90f))
                    .border(1.5.dp, Color.White, CircleShape)
                    .padding(3.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_logo),
                    contentDescription = "Perfil",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }
    } 
}

@Composable
fun TaskAlertsCard(pendingCount: Int) {
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiquidGlassIconBadge(
                icon = Icons.Rounded.NotificationsActive,
                contentDescription = "Alerta",
                tint = AppleOrange,
                size = 48.dp,
                iconSize = 24.dp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Alertas de Tareas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppleDarkGrey
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (pendingCount > 0) "Tienes $pendingCount tareas pendientes." else "No hay tareas urgentes.",
                    color = AppleTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun MisTareasCard(totalCount: Int, onNavigateToTab: (Int) -> Unit) {
    LiquidGlassAccentCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = AgroFlowGreen,
        secondaryColor = AgroFlowDeepGreen,
        shimmerSweep = true,
        onClick = { onNavigateToTab(3) }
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
                        text = "$totalCount asignadas en total",
                        color = Color.White.copy(alpha = 0.84f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = "Ir",
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun WeeklyProgressChartCard(tasks: List<Task>) {
    val completedTasksData = remember(tasks) {
        if (tasks.isEmpty()) {
            listOf(0, 0, 0, 0, 0, 0, 0)
        } else {
            val completedCount = tasks.count { it.estado == TaskStatus.COMPLETADA }
            val inProgressCount = tasks.count { it.estado == TaskStatus.EN_PROGRESO }
            val pendingCount = tasks.count { it.estado == TaskStatus.PENDIENTE }
            listOf(pendingCount, inProgressCount, completedCount, 0, 0, 0, 0)
        }
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiquidGlassIconBadge(
                icon = Icons.Rounded.BarChart,
                contentDescription = null,
                tint = AgroFlowGreen,
                size = 36.dp,
                iconSize = 19.dp,
                shape = RoundedCornerShape(11.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Progreso Semanal",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppleDarkGrey
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        WeeklyProgressCanvasChart(data = completedTasksData)
    }
}

private val WEEK_DAYS = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

@Composable
fun WeeklyProgressCanvasChart(data: List<Int>) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
    }

    val density = LocalDensity.current
    val paintLabels = remember(density) {
        android.graphics.Paint().apply {
            color = AppleDarkGrey.toArgb()
            textSize = with(density) { 12.sp.toPx() }
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(vertical = 8.dp)
    ) {
        val anim = progress.value
        val width = size.width
        val height = size.height
        val maxData = data.maxOrNull()?.coerceAtLeast(1) ?: 1
        val barWidth = width * 0.08f
        val spacing = (width - (barWidth * data.size)) / (data.size + 1)
        val baselineY = height * 0.8f

        data.forEachIndexed { index, value ->
            val factor = (value.toFloat() / maxData.toFloat()) * anim
            val barHeight = (height * 0.7f) * factor
            val x = spacing + (index * (barWidth + spacing))
            val y = baselineY - barHeight

            if (barHeight > 0f) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(AppleGreen, AgroFlowGreen),
                        startY = y,
                        endY = baselineY
                    ),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(7.dp.toPx())
                )
            }

            drawContext.canvas.nativeCanvas.drawText(
                WEEK_DAYS[index],
                x + barWidth / 2,
                height * 0.95f,
                paintLabels
            )
        }

        drawLine(
            color = AgroFlowGreen.copy(alpha = 0.22f),
            start = Offset(0f, baselineY),
            end = Offset(width, baselineY),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FincasSelectionCard(personnelViewModel: PersonnelViewModel) {
    val fincas = personnelViewModel.fincas
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(fincas) {
        if (personnelViewModel.selectedFinca == null && fincas.isNotEmpty()) {
            personnelViewModel.selectedFinca = fincas.first()
        }
    }

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiquidGlassIconBadge(
                icon = Icons.Rounded.Agriculture,
                contentDescription = null,
                tint = AgroFlowGreen,
                size = 38.dp,
                iconSize = 20.dp,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Finca Activa",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppleDarkGrey
                )
                Text(
                    text = "Selecciona el predio en operación",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppleTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            TextField(
                value = personnelViewModel.selectedFinca?.nombre ?: "Seleccione una finca",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .border(1.dp, AgroFlowGreen.copy(alpha = 0.20f), RoundedCornerShape(16.dp)),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = liquidGlassTextFieldColors(
                    containerColor = Color.White.copy(alpha = 0.66f),
                    focusedTextColor = AgroFlowDeepGreen,
                    unfocusedTextColor = AppleDarkGrey
                ),
                shape = RoundedCornerShape(16.dp)
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = Color.White.copy(alpha = 0.96f),
                shape = RoundedCornerShape(18.dp)
            ) {
                if (fincas.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No hay fincas disponibles", color = AppleTextSecondary) },
                        onClick = { expanded = false }
                    )
                } else {
                    fincas.forEach { finca ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    finca.nombre,
                                    fontWeight = if (personnelViewModel.selectedFinca?.id == finca.id) FontWeight.Bold else FontWeight.Normal,
                                    color = AgroFlowDeepGreen
                                )
                            },
                            onClick = {
                                personnelViewModel.selectedFinca = finca
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeesCard(onNavigateToTab: (Int) -> Unit) {
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onNavigateToTab(2) },
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                LiquidGlassIconBadge(
                    icon = Icons.Rounded.Groups,
                    contentDescription = "Empleados",
                    tint = AgroFlowGreen,
                    size = 48.dp,
                    iconSize = 24.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Gestión de Empleados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AppleDarkGrey
                    )
                    Text(
                        text = "Ver y administrar personal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = "Ir a empleados",
                tint = AppleTextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun TaskManagementCard(onNavigateToTab: (Int) -> Unit) {
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onNavigateToTab(3) },
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                LiquidGlassIconBadge(
                    icon = Icons.AutoMirrored.Rounded.Assignment,
                    contentDescription = "Tareas",
                    tint = AgroFlowGreen,
                    size = 48.dp,
                    iconSize = 24.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Gestión de Tareas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AppleDarkGrey
                    )
                    Text(
                        text = "Ver y asignar tareas al personal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = "Ir a tareas",
                tint = AppleTextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun FinanceChartCard(balance: BalanceResponse?) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiquidGlassIconBadge(
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                contentDescription = null,
                tint = AgroFlowGreen,
                size = 38.dp,
                iconSize = 20.dp,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Resumen Financiero",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppleDarkGrey
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (balance == null) {
            Text(
                text = "No hay datos financieros para mostrar.",
                color = AppleTextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = AgroFlowMintSoft.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, AgroFlowGreen.copy(alpha = 0.22f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = AgroFlowDeepGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Ingresos",
                                color = AppleDarkGrey,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCurrencyCOP(balance.totalIngresos),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = AgroFlowDeepGreen
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = AppleRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, AppleRed.copy(alpha = 0.22f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.TrendingDown,
                                contentDescription = null,
                                tint = AppleRed,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Egresos",
                                color = AppleDarkGrey,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCurrencyCOP(balance.totalEgresos),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = AppleRed
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            FinanceCanvasChart(ingresos = balance.totalIngresos, egresos = balance.totalEgresos)
        }
    }
}

@Composable
fun FinanceCanvasChart(ingresos: Double, egresos: Double) {
    val total = ingresos + egresos
    val ingresosPct = if (total > 0) (ingresos / total).toFloat() else 0.5f
    val egresosPct = if (total > 0) (egresos / total).toFloat() else 0.5f

    val anim = remember { Animatable(0f) }
    LaunchedEffect(ingresos, egresos) {
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
    }

    val density = LocalDensity.current
    val paintLabels = remember(density) {
        android.graphics.Paint().apply {
            color = AppleDarkGrey.toArgb()
            textSize = with(density) { 12.sp.toPx() }
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .padding(vertical = 8.dp)
    ) {
        val p = anim.value
        val width = size.width
        val height = size.height
        val barWidth = width * 0.24f
        val baselineY = height * 0.8f
        val maxBarHeight = height * 0.76f
        val radius = CornerRadius(12.dp.toPx())

        val ingresosHeight = (if (total > 0) maxBarHeight * ingresosPct else maxBarHeight * 0.1f) * p
        val xIngresos = width * 0.25f - barWidth / 2
        val yIngresos = baselineY - ingresosHeight
        if (ingresosHeight > 1f) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(AppleGreen, AgroFlowGreen),
                    startY = yIngresos,
                    endY = baselineY
                ),
                topLeft = Offset(xIngresos, yIngresos),
                size = Size(barWidth, ingresosHeight),
                cornerRadius = radius
            )
            // Specular highlight bar gloss
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                    startY = yIngresos,
                    endY = yIngresos + ingresosHeight * 0.4f
                ),
                topLeft = Offset(xIngresos, yIngresos),
                size = Size(barWidth, ingresosHeight * 0.4f),
                cornerRadius = radius
            )
        }
        drawContext.canvas.nativeCanvas.drawText("Ingresos", width * 0.25f, height, paintLabels)

        val egresosHeight = (if (total > 0) maxBarHeight * egresosPct else maxBarHeight * 0.1f) * p
        val xEgresos = width * 0.75f - barWidth / 2
        val yEgresos = baselineY - egresosHeight
        if (egresosHeight > 1f) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(AppleRed.copy(alpha = 0.85f), AppleRed),
                    startY = yEgresos,
                    endY = baselineY
                ),
                topLeft = Offset(xEgresos, yEgresos),
                size = Size(barWidth, egresosHeight),
                cornerRadius = radius
            )
        }
        drawContext.canvas.nativeCanvas.drawText("Egresos", width * 0.75f, height, paintLabels)

        drawLine(
            color = AgroFlowGreen.copy(alpha = 0.22f),
            start = Offset(0f, baselineY),
            end = Offset(width, baselineY),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

@Composable
fun InventoryChartCard(items: List<InventoryItem>) {
    val top5 = remember(items) { items.sortedByDescending { it.cantidad }.take(5) }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiquidGlassIconBadge(
                icon = Icons.Rounded.Inventory2,
                contentDescription = null,
                tint = AgroFlowGreen,
                size = 38.dp,
                iconSize = 20.dp,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Top 5 Productos en Inventario",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppleDarkGrey
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (top5.isEmpty()) {
            Text(
                text = "No hay productos en el inventario.",
                color = AppleTextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            InventoryCanvasChart(top5 = top5)
        }
    }
}

@Composable
fun InventoryCanvasChart(top5: List<InventoryItem>) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(top5) {
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
    }

    val density = LocalDensity.current
    val paintLabels = remember(density) {
        android.graphics.Paint().apply {
            color = AppleDarkGrey.toArgb()
            textSize = with(density) { 11.sp.toPx() }
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
    }
    val paintValues = remember(density) {
        android.graphics.Paint().apply {
            color = AppleTextSecondary.toArgb()
            textSize = with(density) { 10.sp.toPx() }
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(vertical = 8.dp)
    ) {
        val p = anim.value
        val width = size.width
        val height = size.height

        val maxCantidad = top5.maxOfOrNull { it.cantidad } ?: 1.0
        val safeMaxCantidad = if (maxCantidad > 0) maxCantidad else 1.0

        val barWidth = (width * 0.6f) / top5.size
        val spacing = (width * 0.4f) / (top5.size + 1)
        val baselineY = height * 0.75f
        val radius = CornerRadius(9.dp.toPx())

        top5.forEachIndexed { index, item ->
            val factor = (item.cantidad / safeMaxCantidad).toFloat() * p
            val barHeight = (height * 0.68f) * factor
            val x = spacing + (index * (barWidth + spacing))
            val y = baselineY - barHeight

            if (barHeight > 1f) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(AgroFlowJade, AgroFlowGreen),
                        startY = y,
                        endY = baselineY
                    ),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = radius
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                        startY = y,
                        endY = y + barHeight * 0.4f
                    ),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight * 0.4f),
                    cornerRadius = radius
                )
            }

            val displayName = if (item.nombreItem.length > 8) {
                item.nombreItem.substring(0, 6) + ".."
            } else {
                item.nombreItem
            }
            drawContext.canvas.nativeCanvas.drawText(
                displayName,
                x + barWidth / 2,
                height * 0.92f,
                paintLabels
            )
            drawContext.canvas.nativeCanvas.drawText(
                "${item.cantidad.toInt()} ${item.unidadMedida}",
                x + barWidth / 2,
                y - 6.dp.toPx(),
                paintValues
            )
        }

        drawLine(
            color = AgroFlowGreen.copy(alpha = 0.22f),
            start = Offset(0f, baselineY),
            end = Offset(width, baselineY),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

@Composable
fun WeatherCard(weather: CurrentWeather?) {
    // Gentle draw-phase breathing scale on the weather icon
    val pulseTransition = rememberInfiniteTransition(label = "weather_pulse")
    val iconPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "weather_icon_scale"
    )

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Text(
            text = "Clima Actual",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = AppleDarkGrey
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (weather == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .shimmerEffect(cornerRadius = 16.dp)
            )
        } else {
            val isIdeal = weather.weathercode in listOf(0, 1, 2)
            val weatherIcon = when (weather.weathercode) {
                0, 1 -> Icons.Rounded.WbSunny
                2, 3 -> Icons.Rounded.Cloud
                else -> Icons.Rounded.WaterDrop
            }
            val iconTint = when (weather.weathercode) {
                0, 1 -> AppleOrange
                2, 3 -> AppleTextSecondary
                else -> AppleBlue
            }
            val recommendation = if (isIdeal) "Ideal para labores" else "Posible lluvia"

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassIconBadge(
                        icon = weatherIcon,
                        contentDescription = "Estado del clima",
                        tint = iconTint,
                        size = 54.dp,
                        iconSize = 28.dp,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconPulse
                            scaleY = iconPulse
                        }
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "${weather.temperature}°C",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppleDarkGrey
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = null,
                                tint = AppleTextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Viento: ${weather.windspeed} km/h",
                                style = MaterialTheme.typography.bodySmall,
                                color = AppleTextSecondary
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = if (isIdeal) AppleGreen.copy(alpha = 0.14f) else AppleRed.copy(alpha = 0.12f),
                    border = BorderStroke(
                        1.dp,
                        if (isIdeal) AppleGreen.copy(alpha = 0.34f) else AppleRed.copy(alpha = 0.30f)
                    )
                ) {
                    Text(
                        text = recommendation,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isIdeal) AgroFlowDeepGreen else AppleRed,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
