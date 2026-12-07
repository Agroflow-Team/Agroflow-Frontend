package com.agroflow.feature.empleado.presentation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agroflow.core.RetrofitClient
import com.agroflow.core.session.SessionManager
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowJade
import com.agroflow.core.theme.AgroFlowMintGlow
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassCircleIconButton
import com.agroflow.core.ui.LiquidGlassFloatingTopBar
import com.agroflow.core.ui.LiquidGlassUserAvatar
import com.agroflow.feature.dashboard.presentation.ui.SidebarGlassNavRow
import com.agroflow.feature.empleado.presentation.EmpleadoViewModel
import com.agroflow.feature.profile.presentation.ui.ProfileEditScreen
import kotlinx.coroutines.launch

private data class WorkerNavItem(
    val title: String,
    val icon: ImageVector,
    val tabIndex: Int
)

private val WORKER_NAV_ITEMS = listOf(
    WorkerNavItem("Dashboard", Icons.Rounded.Dashboard, 0),
    WorkerNavItem("Gestión de Tareas", Icons.Rounded.TaskAlt, 1),
    WorkerNavItem("Inventario", Icons.Rounded.Inventory2, 2),
    WorkerNavItem("Información (Pagos)", Icons.Rounded.Payments, 3)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmpleadoDashboardScreen(
    onLogout: () -> Unit
) {
    val viewModel: EmpleadoViewModel = viewModel()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNotifications by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadTasks()
    }

    // Load worker profile photo from backend if session was restored without photoUri
    LaunchedEffect(SessionManager.userId) {
        val uid = SessionManager.userId ?: return@LaunchedEffect
        if (SessionManager.userPhotoUri.isNullOrBlank() || SessionManager.userName.isNullOrBlank()) {
            runCatching {
                val res = RetrofitClient.userApi.getUserProfile(uid)
                if (res.isSuccessful) {
                    res.body()?.let { p ->
                        if (SessionManager.userName.isNullOrBlank() && !p.nombre.isNullOrBlank()) {
                            SessionManager.userName = p.nombre
                        }
                        if (!p.fotoPerfilUrl.isNullOrBlank()) {
                            SessionManager.userPhotoUri = p.fotoPerfilUrl
                        }
                    }
                }
            }
        }
    }

    val workerDisplayName = viewModel.nombreTrabajador?.takeIf { it.isNotBlank() }
        ?: SessionManager.userName?.takeIf { it.isNotBlank() }
        ?: SessionManager.userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
        ?: "Trabajador"
    val workerEmail = SessionManager.userEmail ?: ""
    val workerPhoto = SessionManager.userPhotoUri
    val fincaText = viewModel.currentFincaNombre
        ?: if (viewModel.currentFincaId != null) "Finca Asignada" else "Sin finca asignada"

    val drawerGradient = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A4230),
                AgroFlowDeepGreen,
                Color(0xFF073123)
            )
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = Color.Transparent,
                drawerShape = RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp))
                        .background(drawerGradient)
                        .drawBehind {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(AgroFlowJade.copy(alpha = 0.24f), Color.Transparent),
                                    center = Offset(size.width * 0.84f, size.height * 0.14f),
                                    radius = size.width * 0.90f
                                )
                            )
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(AgroFlowGreen.copy(alpha = 0.28f), Color.Transparent),
                                    center = Offset(size.width * 0.15f, size.height * 0.84f),
                                    radius = size.width * 0.85f
                                )
                            )
                        }
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.34f),
                                    AgroFlowMintGlow.copy(alpha = 0.16f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            ),
                            RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        // Frosted Liquid Glass Worker Profile Card with REAL profile photo
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.16f),
                                            Color.White.copy(alpha = 0.08f)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.38f),
                                            AgroFlowMintGlow.copy(alpha = 0.24f)
                                        )
                                    ),
                                    RoundedCornerShape(24.dp)
                                )
                                .clickable {
                                    selectedTab = 4
                                    scope.launch { drawerState.close() }
                                }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LiquidGlassUserAvatar(
                                    photoUrl = workerPhoto,
                                    displayName = workerDisplayName,
                                    size = 68.dp,
                                    showOnlineDot = true,
                                    darkSurface = true,
                                    fallbackIcon = Icons.Rounded.Person
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = AgroFlowMintGlow.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, AgroFlowMintGlow.copy(alpha = 0.38f))
                                    ) {
                                        Text(
                                            text = "Trabajador",
                                            color = AgroFlowMintGlow,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = workerDisplayName,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (workerEmail.isNotBlank()) {
                                        Text(
                                            text = workerEmail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Assigned Finca chip inside worker sidebar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.18f))
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Agriculture,
                                    contentDescription = null,
                                    tint = AgroFlowMintGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = fincaText,
                                    color = Color.White.copy(alpha = 0.90f),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = AgroFlowMintGlow,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Mi Perfil",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "MI ESPACIO",
                            color = Color.White.copy(alpha = 0.54f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        WORKER_NAV_ITEMS.forEach { item ->
                            SidebarGlassNavRow(
                                title = item.title,
                                icon = item.icon,
                                selected = selectedTab == item.tabIndex,
                                onClick = {
                                    selectedTab = item.tabIndex
                                    scope.launch { drawerState.close() }
                                }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(
                            onClick = onLogout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(AppleRed.copy(alpha = 0.16f))
                                .border(1.dp, AppleRed.copy(alpha = 0.36f), CircleShape),
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFFB4B4))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cerrar Sesión", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) {
        val currentTitle = when (selectedTab) {
            0 -> "Dashboard"
            1 -> "Gestión de Tareas"
            2 -> "Inventario"
            3 -> "Pagos"
            4 -> "Mi Perfil"
            else -> "AgroFlow Worker"
        }
        val currentIcon = when (selectedTab) {
            0 -> Icons.Rounded.Dashboard
            1 -> Icons.Rounded.TaskAlt
            2 -> Icons.Rounded.Inventory2
            3 -> Icons.Rounded.Payments
            4 -> Icons.Rounded.Person
            else -> Icons.Rounded.Dashboard
        }

        LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    LiquidGlassFloatingTopBar(
                        title = currentTitle,
                        subtitle = fincaText,
                        titleIcon = currentIcon,
                        leadingIcon = Icons.Rounded.Menu,
                        leadingContentDescription = "Menú",
                        onLeadingClick = { scope.launch { drawerState.open() } },
                        accentPill = true,
                        trailingContent = {
                            Box {
                                LiquidGlassCircleIconButton(
                                    icon = Icons.Rounded.Notifications,
                                    contentDescription = "Notificaciones",
                                    tint = AgroFlowDeepGreen,
                                    onClick = { showNotifications = true }
                                )
                                DropdownMenu(
                                    expanded = showNotifications,
                                    onDismissRequest = { showNotifications = false },
                                    shape = RoundedCornerShape(22.dp),
                                    containerColor = Color.White.copy(alpha = 0.96f),
                                    modifier = Modifier
                                        .width(300.dp)
                                        .border(1.dp, AgroFlowGreen.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                                ) {
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                tint = AgroFlowGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        text = { Text("Nuevas tareas asignadas", fontWeight = FontWeight.SemiBold, color = AppleDarkGrey) },
                                        onClick = { showNotifications = false }
                                    )
                                    HorizontalDivider(color = AgroFlowGreen.copy(alpha = 0.12f))
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.TaskAlt,
                                                contentDescription = null,
                                                tint = AgroFlowGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        text = { Text("Se aprobó tu reporte de horas", fontWeight = FontWeight.SemiBold, color = AppleDarkGrey) },
                                        onClick = { showNotifications = false }
                                    )
                                }
                            }
                        }
                    )
                }
            ) { paddingValues ->
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                            slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 28 })
                            .togetherWith(
                                fadeOut(tween(160)) +
                                    slideOutVertically(tween(180)) { -it / 40 }
                            )
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    label = "worker_tab_transition"
                ) { tab ->
                    when (tab) {
                        0 -> WorkerHomeScreen(
                            viewModel,
                            onNavigateToTasks = {
                                selectedTab = 1
                                scope.launch { drawerState.close() }
                            }
                        )
                        1 -> WorkerTasksScreen(viewModel)
                        2 -> WorkerInventoryScreen(viewModel)
                        3 -> WorkerInfoScreen(viewModel)
                        4 -> ProfileEditScreen(onLogout = onLogout)
                    }
                }
            }
        }
    }
}
