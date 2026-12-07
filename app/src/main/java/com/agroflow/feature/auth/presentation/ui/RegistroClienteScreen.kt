package com.agroflow.feature.auth.presentation.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agroflow.R
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowOliveGreen
import com.agroflow.core.theme.AgroFlowOverlayGreen
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.LiquidGlassAnimatedEntry
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.liquidGlassTextFieldColors
import com.agroflow.feature.auth.presentation.AuthViewModel
import com.agroflow.feature.auth.presentation.ClienteRegistrationValidator

@Composable
fun RegistroClienteScreen(
    viewModel: AuthViewModel = viewModel(),
    onNavigateToLogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var nombreError by remember { mutableStateOf<String?>(null) }
    var correoError by remember { mutableStateOf<String?>(null) }
    var claveError by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val errorColor = AppleRed

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Fondo general preservado
        Image(
            painter = painterResource(id = R.drawable.bg_butterflies),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AgroFlowOverlayGreen.copy(alpha = 0.80f),
                            AgroFlowDeepGreen.copy(alpha = 0.86f)
                        )
                    )
                )
        )

        // Mariposas animadas optimizadas
        AnimatedButterflies()

        // Contenedor central Apple Liquid Glass con entrada animada
        LiquidGlassAnimatedEntry(
            index = 0,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                elevation = 16.dp,
                contentPadding = PaddingValues(24.dp)
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .shadow(10.dp, CircleShape, ambientColor = AgroFlowDeepGreen.copy(alpha = 0.25f))
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f))
                        .border(2.dp, Color.White, CircleShape)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_logo),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Registro Cliente",
                    color = AgroFlowDeepGreen,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Todos los campos marcados con * son obligatorios",
                    color = AppleTextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                val textFieldColors = liquidGlassTextFieldColors(
                    containerColor = Color.White.copy(alpha = 0.88f),
                    focusedTextColor = AgroFlowDeepGreen
                )

                // Nombre Completo
                TextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        if (nombreError != null) nombreError = null
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = { Text("Nombre Completo *") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    isError = nombreError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (nombreError != null) 1.5.dp else 1.dp,
                            color = if (nombreError != null) errorColor else AgroFlowGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors,
                    singleLine = true
                )
                nombreError?.let {
                    Text(
                        text = it,
                        color = errorColor,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Correo electrónico
                TextField(
                    value = correo,
                    onValueChange = {
                        correo = it
                        if (correoError != null) correoError = null
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = { Text("Correo electrónico *") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    isError = correoError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (correoError != null) 1.5.dp else 1.dp,
                            color = if (correoError != null) errorColor else AgroFlowGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
                correoError?.let {
                    Text(
                        text = it,
                        color = errorColor,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Contraseña
                TextField(
                    value = clave,
                    onValueChange = {
                        clave = it
                        if (claveError != null) claveError = null
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = { Text("Contraseña *") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    isError = claveError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (claveError != null) 1.5.dp else 1.dp,
                            color = if (claveError != null) errorColor else AgroFlowGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = "Mostrar u ocultar contraseña")
                        }
                    }
                )
                claveError?.let {
                    Text(
                        text = it,
                        color = errorColor,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                errorMessage?.let {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(errorColor.copy(alpha = 0.10f))
                            .border(1.dp, errorColor.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = errorColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = it,
                            color = errorColor,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        RunningPlantAnimation()
                    }
                } else {
                    LiquidGlassButton(
                        text = "Registrarme",
                        onClick = {
                            val validation = ClienteRegistrationValidator.validate(nombre, correo, clave)
                            nombreError = validation.nombreError
                            correoError = validation.correoError
                            claveError = validation.claveError

                            if (!validation.isValid) {
                                errorMessage = "Por favor completa todos los campos obligatorios correctamente"
                            } else {
                                isLoading = true
                                errorMessage = null
                                viewModel.registerCliente(
                                    nombre = nombre.trim(),
                                    correo = correo.trim(),
                                    clave = clave,
                                    onSuccess = {
                                        isLoading = false
                                        onNavigateToLogin()
                                    },
                                    onError = {
                                        isLoading = false
                                        errorMessage = it
                                    }
                                )
                            }
                        },
                        icon = Icons.Rounded.PersonAdd,
                        containerColor = AgroFlowOliveGreen,
                        modifier = Modifier.fillMaxWidth(),
                        height = 54.dp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                TextButton(onClick = onNavigateToLogin) {
                    Text(
                        "Ya tengo cuenta, ingresar",
                        color = AgroFlowDeepGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        }
    }
}
