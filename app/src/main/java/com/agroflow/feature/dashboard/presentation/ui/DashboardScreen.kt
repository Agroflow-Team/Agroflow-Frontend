package com.agroflow.feature.dashboard.presentation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.agroflow.core.theme.AgroFlowMintSoft
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassCircleIconButton
import com.agroflow.core.ui.LiquidGlassEmptyState
import com.agroflow.core.ui.LiquidGlassFloatingTopBar
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.LiquidGlassUserAvatar
import com.agroflow.feature.personnel.presentation.PersonnelViewModel
import com.agroflow.feature.personnel.presentation.ui.FincaManagementScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class DrawerMenuItem(
    val title: String,
    val icon: ImageVector,
    val tabIndex: Int
)

private val PRODUCER_MENU_ITEMS = listOf(
    DrawerMenuItem("Dashboard", Icons.Rounded.Dashboard, 0),
    DrawerMenuItem("Inventario", Icons.Rounded.Inventory2, 1),
    DrawerMenuItem("Empleados", Icons.Rounded.Groups, 2),
    DrawerMenuItem("Tareas", Icons.Rounded.TaskAlt, 3),
    DrawerMenuItem("Catálogo", Icons.Rounded.Storefront, 4),
    DrawerMenuItem("Ventas", Icons.Rounded.PointOfSale, 5),
    DrawerMenuItem("Finanzas", Icons.AutoMirrored.Rounded.TrendingUp, 6),
    DrawerMenuItem("Fincas", Icons.Rounded.Agriculture, 8)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(onLogout: () -> Unit) {
    val personnelViewModel: PersonnelViewModel = viewModel()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNotifications by remember { mutableStateOf(false) }

    // Ensure profile photo and name are synced even on restored sessions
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

    val displayName = SessionManager.userName?.takeIf { it.isNotBlank() }
        ?: SessionManager.userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
        ?: "Agricultor"
    val userEmail = SessionManager.userEmail ?: "correo@ejemplo.com"
    val userPhoto = SessionManager.userPhotoUri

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
                            // Subtle emerald atmospheric light orb behind glass profile card
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(AgroFlowJade.copy(alpha = 0.22f), Color.Transparent),
                                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                                    radius = size.width * 0.9f
                                )
                            )
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(AgroFlowGreen.copy(alpha = 0.28f), Color.Transparent),
                                    center = Offset(size.width * 0.15f, size.height * 0.82f),
                                    radius = size.width * 0.85f
                                )
                            )
                        }
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.34f),
                                    AgroFlowMintGlow.copy(alpha = 0.14f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            ),
                            shape = RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        // Liquid Glass Profile Card with real profile photo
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
                                            AgroFlowMintGlow.copy(alpha = 0.22f)
                                        )
                                    ),
                                    RoundedCornerShape(24.dp)
                                )
                                .clickable {
                                    selectedTab = 7
                                    scope.launch { drawerState.close() }
                                }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LiquidGlassUserAvatar(
                                    photoUrl = userPhoto,
                                    displayName = displayName,
                                    size = 64.dp,
                                    showOnlineDot = true,
                                    darkSurface = true,
                                    fallbackIcon = Icons.Rounded.Agriculture
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = AgroFlowMintGlow.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, AgroFlowMintGlow.copy(alpha = 0.36f))
                                    ) {
                                        Text(
                                            text = "Agricultor",
                                            color = AgroFlowMintGlow,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = displayName,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = userEmail,
                                        color = Color.White.copy(alpha = 0.72f),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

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
                                        text = "Ver y editar perfil",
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
                            text = "NAVEGACIÓN",
                            color = Color.White.copy(alpha = 0.54f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        PRODUCER_MENU_ITEMS.forEach { item ->
                            val isSelected = selectedTab == item.tabIndex
                            SidebarGlassNavRow(
                                title = item.title,
                                icon = item.icon,
                                selected = isSelected,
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
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            delay(2000)
            snackbarHostState.showSnackbar(
                message = "Nueva notificación: Se regó el cultivo de tomate",
                duration = SnackbarDuration.Long
            )
        }

        val currentItem = remember(selectedTab) {
            PRODUCER_MENU_ITEMS.find { it.tabIndex == selectedTab }
        }
        val currentTitle = currentItem?.title ?: if (selectedTab == 7) "Mi Perfil" else "AgroFlow"
        val currentIcon = currentItem?.icon ?: if (selectedTab == 7) Icons.Rounded.Person else Icons.Rounded.Dashboard

        LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .fillMaxWidth()
                                .border(1.dp, AgroFlowMintGlow.copy(alpha = 0.42f), RoundedCornerShape(22.dp)),
                            shape = RoundedCornerShape(22.dp),
                            color = AgroFlowDeepGreen.copy(alpha = 0.94f),
                            shadowElevation = 12.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = AgroFlowMintGlow,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = data.visuals.message,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                },
                topBar = {
                    LiquidGlassFloatingTopBar(
                        title = currentTitle,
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
                                    badgeColor = AppleRed,
                                    onClick = { showNotifications = true }
                                )
                                DropdownMenu(
                                    expanded = showNotifications,
                                    onDismissRequest = { showNotifications = false },
                                    shape = RoundedCornerShape(24.dp),
                                    containerColor = Color.White.copy(alpha = 0.96f),
                                    modifier = Modifier
                                        .width(316.dp)
                                        .border(1.dp, AgroFlowGreen.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                    ) {
                                        LiquidGlassIconBadge(
                                            icon = Icons.Rounded.NotificationsActive,
                                            contentDescription = null,
                                            tint = AgroFlowGreen,
                                            size = 32.dp,
                                            iconSize = 17.dp,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Notificaciones",
                                            color = AppleDarkGrey,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    val notifications = remember {
                                        listOf(
                                            "Se regó el cultivo de tomate" to false,
                                            "Nueva tarea completada: Revisar cercas" to false,
                                            "Insumo Urea bajo en stock" to true
                                        )
                                    }

                                    notifications.forEach { (text, isAlert) ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            color = if (isAlert) AppleRed.copy(alpha = 0.08f) else AgroFlowMintSoft,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isAlert) AppleRed.copy(alpha = 0.22f) else AgroFlowGreen.copy(alpha = 0.14f)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isAlert) Icons.Rounded.WarningAmber else Icons.Rounded.NotificationsActive,
                                                    contentDescription = null,
                                                    tint = if (isAlert) AppleRed else AgroFlowGreen,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = text,
                                                    color = AppleDarkGrey,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }
                                    }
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
                    label = "dashboard_tab_transition"
                ) { tab ->
                    when (tab) {
                        0 -> DashboardHomeScreen(
                            personnelViewModel = personnelViewModel,
                            onNavigateToTab = { tabIndex ->
                                selectedTab = tabIndex
                            }
                        )
                        1 -> com.agroflow.feature.inventory.presentation.ui.InventoryScreen(personnelViewModel)
                        2 -> com.agroflow.feature.personnel.presentation.ui.PersonnelScreen(personnelViewModel)
                        3 -> com.agroflow.feature.tasks.presentation.ui.TasksScreen(personnelViewModel)
                        4 -> com.agroflow.feature.vitrina.presentation.ui.MisPublicacionesScreen(personnelViewModel)
                        5 -> com.agroflow.feature.sales.presentation.ui.SalesScreen(personnelViewModel)
                        6 -> com.agroflow.feature.finance.presentation.ui.FinanceScreen(personnelViewModel)
                        7 -> com.agroflow.feature.profile.presentation.ui.ProfileEditScreen(onLogout)
                        8 -> FincaManagementScreen(personnelViewModel)
                        9 -> PlaceholderScreen(
                            "Mis Lotes / Cultivos",
                            "Aquí podrás gestionar los lotes, ver qué cultivos tienes sembrados en cada uno y su ciclo de crecimiento."
                        )
                        10 -> PlaceholderScreen(
                            "Sensores e IoT",
                            "Aquí podrás monitorear la humedad, clima y activar sistemas de riego de forma remota."
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SidebarGlassNavRow(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent,
        label = "drawer_item_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) AgroFlowMintGlow else Color.White.copy(alpha = 0.72f),
        label = "drawer_item_icon"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.84f),
        label = "drawer_item_text"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .then(
                if (selected) {
                    Modifier.border(1.dp, AgroFlowMintGlow.copy(alpha = 0.36f), RoundedCornerShape(16.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .height(20.dp)
                .clip(CircleShape)
                .background(if (selected) AgroFlowMintGlow else Color.Transparent)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            color = textColor,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PlaceholderScreen(title: String, description: String) {
    LiquidGlassEmptyState(
        icon = Icons.Rounded.Construction,
        title = title,
        subtitle = description
    )
}
