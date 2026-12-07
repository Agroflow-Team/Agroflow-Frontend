package com.agroflow.feature.auth.presentation.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

    val errorColor = Color(0xFFFF453A)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Fondo general
        Image(
            painter = painterResource(id = R.drawable.bg_butterflies),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF2C4A22).copy(alpha = 0.85f))
        )

        // Mariposas animadas flotando
        AnimatedButterflies()

        // Contenedor central translúcido
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_logo),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Registro Cliente",
                    color = Color(0xFF1B5E20),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Todos los campos marcados con * son obligatorios",
                    color = Color.DarkGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                val textFieldColors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.8f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.8f),
                    errorContainerColor = Color(0xFFFFF5F5),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    focusedTextColor = Color(0xFF1B5E20),
                    unfocusedTextColor = Color.Black,
                    errorTextColor = Color.Black,
                    focusedPlaceholderColor = Color.Gray,
                    unfocusedPlaceholderColor = Color.Gray,
                    errorPlaceholderColor = Color(0xFFB71C1C),
                    cursorColor = Color(0xFF1B5E20),
                    errorCursorColor = errorColor,
                    focusedTrailingIconColor = Color(0xFF1B5E20),
                    unfocusedTrailingIconColor = Color.Gray,
                    errorTrailingIconColor = errorColor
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
                    isError = nombreError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (nombreError != null) {
                                Modifier.border(1.5.dp, errorColor, RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            }
                        ),
                    shape = RoundedCornerShape(14.dp),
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

                Spacer(modifier = Modifier.height(16.dp))

                // Correo electrónico
                TextField(
                    value = correo,
                    onValueChange = {
                        correo = it
                        if (correoError != null) correoError = null
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = { Text("Correo electrónico *") },
                    isError = correoError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (correoError != null) {
                                Modifier.border(1.5.dp, errorColor, RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            }
                        ),
                    shape = RoundedCornerShape(14.dp),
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

                Spacer(modifier = Modifier.height(16.dp))

                // Contraseña
                TextField(
                    value = clave,
                    onValueChange = {
                        clave = it
                        if (claveError != null) claveError = null
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = { Text("Contraseña *") },
                    isError = claveError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (claveError != null) {
                                Modifier.border(1.5.dp, errorColor, RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            }
                        ),
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = "Toggle password visibility")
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

                Spacer(modifier = Modifier.height(24.dp))

                errorMessage?.let {
                    Text(
                        text = it,
                        color = errorColor, // AppleRed
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                        RunningPlantAnimation()
                    }
                } else {
                    Button(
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF558B2F)) // Verde oliva/hoja
                    ) {
                        Text("Registrarme", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                TextButton(onClick = onNavigateToLogin) {
                    Text("Ya tengo cuenta, ingresar", color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
