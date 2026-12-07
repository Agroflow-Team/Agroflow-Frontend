package com.agroflow.feature.profile.presentation.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.agroflow.core.session.SessionManager
import com.agroflow.core.theme.AgroFlowBackground
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleGreen
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.liquidGlassTextFieldColors
import com.agroflow.feature.profile.presentation.ProfileViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileEditScreen(
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var nombre by remember {
        mutableStateOf(
            SessionManager.userName ?: SessionManager.userEmail?.substringBefore("@") ?: "Agricultor"
        )
    }
    var email by remember { mutableStateOf(SessionManager.userEmail ?: "") }
    var telefono by remember { mutableStateOf(SessionManager.userPhone ?: "") }
    var direccion by remember { mutableStateOf(SessionManager.userAddress ?: "") }
    var savedMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var photoUri by remember {
        mutableStateOf<Uri?>(
            SessionManager.userPhotoUri?.let { url ->
                if (url.startsWith("http")) Uri.parse(url)
                else Uri.parse(SessionManager.baseUrl + url.removePrefix("/"))
            }
        )
    }
    var isSaving by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                photoUri = uri
            }
        }
    )

    val textFieldColors = liquidGlassTextFieldColors(
        containerColor = AgroFlowBackground.copy(alpha = 0.78f),
        focusedTextColor = AppleDarkGrey,
        unfocusedTextColor = AppleDarkGrey
    )

    val roleLabel = remember {
        when (SessionManager.roleId) {
            SessionManager.ROLE_AGRICULTOR -> "Agricultor"
            SessionManager.ROLE_TRABAJADOR -> "Trabajador"
            SessionManager.ROLE_CLIENTE -> "Cliente"
            SessionManager.ROLE_ADMIN -> "Administrador"
            else -> "Usuario"
        }
    }

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Profile Photo with Liquid Glass ring and Camera Badge
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .shadow(10.dp, CircleShape, ambientColor = AgroFlowDeepGreen.copy(alpha = 0.22f))
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Avatar",
                            tint = AgroFlowGreen,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(36.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(AgroFlowGreen)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = "Cambiar foto",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Toca para cambiar foto",
                style = MaterialTheme.typography.bodySmall,
                color = AgroFlowGreen,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = SessionManager.userName ?: SessionManager.userEmail?.substringBefore("@") ?: "Usuario",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = AppleDarkGrey
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Main Form inside Liquid Glass Card
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Text(
                    text = "Nombre",
                    style = MaterialTheme.typography.labelLarge,
                    color = AppleDarkGrey
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    placeholder = { Text("Tu nombre completo") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Correo electrónico (Solo lectura)",
                    style = MaterialTheme.typography.labelLarge,
                    color = AppleDarkGrey
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = email,
                    onValueChange = {},
                    readOnly = true,
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    singleLine = true,
                    colors = textFieldColors.copy(
                        focusedContainerColor = Color(0xFFE5E5EA).copy(alpha = 0.85f),
                        unfocusedContainerColor = Color(0xFFE5E5EA).copy(alpha = 0.85f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Teléfono",
                    style = MaterialTheme.typography.labelLarge,
                    color = AppleDarkGrey
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    placeholder = { Text("300 123 4567") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    singleLine = true,
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Dirección",
                    style = MaterialTheme.typography.labelLarge,
                    color = AppleDarkGrey
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = direccion,
                    onValueChange = { direccion = it },
                    placeholder = { Text("Tu dirección o vereda") },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                    singleLine = false,
                    maxLines = 3,
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Account metadata glass card
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = AgroFlowGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Rol", style = MaterialTheme.typography.bodyMedium, color = AppleTextSecondary)
                    }
                    Text(
                        text = roleLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AgroFlowGreen
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ID Usuario", style = MaterialTheme.typography.bodyMedium, color = AppleTextSecondary)
                    Text(
                        text = SessionManager.userId?.take(8)?.plus("...") ?: "N/A",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleDarkGrey
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            savedMessage?.let { msg ->
                val statusColor = if (isError) AppleRed else AppleGreen
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.34f)),
                    modifier = Modifier.padding(bottom = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (isError) AppleRed else AgroFlowDeepGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = msg,
                            color = if (isError) AppleRed else AgroFlowDeepGreen,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (isSaving) {
                CircularProgressIndicator(color = AgroFlowGreen)
            } else {
                LiquidGlassButton(
                    text = "Guardar Cambios",
                    icon = Icons.Rounded.Save,
                    containerColor = AgroFlowGreen,
                    onClick = {
                        if (SessionManager.userId != null) {
                            isSaving = true
                            savedMessage = null
                            viewModel.updateUserProfile(
                                context = context,
                                id = SessionManager.userId!!,
                                nombre = nombre,
                                telefono = telefono,
                                direccion = direccion,
                                imageUri = photoUri,
                                onSuccess = { finalUrl ->
                                    isSaving = false
                                    SessionManager.userName = nombre
                                    SessionManager.userPhone = telefono
                                    SessionManager.userAddress = direccion
                                    if (finalUrl != null) {
                                        SessionManager.userPhotoUri = finalUrl
                                        photoUri = Uri.parse(finalUrl)
                                    }
                                    isError = false
                                    savedMessage = "Cambios guardados"
                                    coroutineScope.launch {
                                        delay(3000)
                                        savedMessage = null
                                    }
                                },
                                onError = { error ->
                                    isSaving = false
                                    isError = true
                                    savedMessage = error
                                }
                            )
                        } else {
                            isError = true
                            savedMessage = "Error: ID de usuario no encontrado"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    SessionManager.clearSession()
                    onLogout()
                },
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White.copy(alpha = 0.72f),
                    contentColor = AppleRed
                ),
                border = BorderStroke(1.25.dp, AppleRed.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cerrar Sesión",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppleRed
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
