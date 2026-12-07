package com.agroflow.feature.admin.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassIconBadge

@Composable
fun AdminDashboardScreen(
    onNavigateToManageUsers: () -> Unit,
    onLogout: () -> Unit
) {
    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LiquidGlassIconBadge(
                        icon = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Administrador",
                        tint = AgroFlowGreen,
                        size = 68.dp,
                        iconSize = 34.dp,
                        shape = RoundedCornerShape(22.dp)
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = "Admin Dashboard",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = AppleDarkGrey,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Administración de usuarios y accesos de AgroFlow",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(28.dp))

                    LiquidGlassButton(
                        text = "Gestionar Usuarios",
                        onClick = onNavigateToManageUsers,
                        icon = Icons.Rounded.ManageAccounts,
                        containerColor = AgroFlowGreen,
                        modifier = Modifier.fillMaxWidth(),
                        height = 52.dp
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = onLogout,
                        shape = CircleShape,
                        border = BorderStroke(1.25.dp, AppleRed.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AppleRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Cerrar Sesión", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
