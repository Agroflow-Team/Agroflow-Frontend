package com.agroflow.feature.auth.presentation.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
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
import com.agroflow.core.theme.AgroFlowBackground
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
import com.agroflow.feature.auth.presentation.LoginUiState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LoginScreen(
    viewModel: AuthViewModel = viewModel(),
    onLoginSuccess: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {},
    onRecoverPasswordClick: () -> Unit = {}
) {
    val uiState = viewModel.uiState

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is LoginUiState.Success) {
            onLoginSuccess()
        }
    }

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
                // Logo con aro de cristal especular
                Box(
                    modifier = Modifier
                        .size(104.dp)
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

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Bienvenido a AgroFlow",
                    color = AgroFlowDeepGreen,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Inicia sesión para gestionar tu campo",
                    color = AppleTextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                val textFieldColors = liquidGlassTextFieldColors(
                    containerColor = Color.White.copy(alpha = 0.84f),
                    focusedTextColor = AgroFlowDeepGreen
                )

                // Correo electrónico
                TextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("Correo electrónico") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AgroFlowGreen.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Contraseña
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Contraseña") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AgroFlowGreen.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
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

                Spacer(modifier = Modifier.height(22.dp))

                if (uiState is LoginUiState.Error) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppleRed.copy(alpha = 0.10f))
                            .border(1.dp, AppleRed.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = AppleRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.message,
                            color = AppleRed,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (uiState is LoginUiState.Loading) {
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
                        text = "Iniciar Sesión",
                        onClick = { viewModel.login(email, password) },
                        icon = Icons.AutoMirrored.Rounded.Login,
                        containerColor = AgroFlowOliveGreen,
                        modifier = Modifier.fillMaxWidth(),
                        height = 54.dp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                TextButton(onClick = onNavigateToRegister) {
                    Text("Registrarse", color = AgroFlowDeepGreen, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onRecoverPasswordClick) {
                    Text(
                        "Olvidé mi contraseña",
                        color = AppleTextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        }
    }
}

private data class ButterflySpec(
    val color: Color,
    val scale: Float,
    val yFactor: Float,
    val amplitude: Float,
    val phaseOffset: Float,
    val reverse: Boolean
)

private val BUTTERFLY_SPECS = listOf(
    ButterflySpec(Color(0xFF10B981), 1.05f, 0.18f, 160f, 0.0f, false),
    ButterflySpec(Color(0xFF34D399), 0.85f, 0.72f, 200f, 1.4f, true),
    ButterflySpec(Color(0xFF6EE7B7), 0.95f, 0.86f, 140f, 2.8f, false),
    ButterflySpec(Color(0xFFA7F3D0), 0.75f, 0.32f, 150f, 4.1f, true),
    ButterflySpec(Color(0xFF15805A), 1.10f, 0.52f, 180f, 5.2f, false)
)

/**
 * Optimized ambient butterfly canvas: uses a single shared clock + wing flap
 * (2 animators instead of 9) and reads state strictly in draw phase.
 */
@Composable
fun AnimatedButterflies() {
    val infiniteTransition = rememberInfiniteTransition(label = "butterflies")

    val clock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing)),
        label = "clock"
    )
    val flap by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(220, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "flap"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val twoPi = (2.0 * PI).toFloat()
                onDrawBehind {
                    val w = size.width
                    val h = size.height
                    val currentFlap = flap
                    val currentClock = clock

                    for (spec in BUTTERFLY_SPECS) {
                        val t = (currentClock + spec.phaseOffset / twoPi) % 1f
                        val angle = t * twoPi
                        val x = if (spec.reverse) {
                            w + 140f - t * (w + 280f)
                        } else {
                            t * (w + 280f) - 140f
                        }
                        val y = h * spec.yFactor + sin(angle.toDouble()).toFloat() * spec.amplitude
                        val rot = (if (spec.reverse) -1f else 1f) * (18f * cos(angle.toDouble()).toFloat() + 35f)
                        val wingColor = spec.color.copy(alpha = 0.52f)
                        val lowerWingColor = spec.color.copy(alpha = 0.38f)

                        withTransform({
                            translate(left = x, top = y)
                            rotate(rot)
                            val baseScale = spec.scale * 3.0f
                            scale(baseScale, baseScale)
                        }) {
                            withTransform({ scale(currentFlap, 1f, Offset.Zero) }) {
                                drawOval(color = wingColor, topLeft = Offset(-15f, -20f), size = Size(15f, 25f))
                                drawOval(color = wingColor, topLeft = Offset(0f, -20f), size = Size(15f, 25f))
                                drawOval(color = lowerWingColor, topLeft = Offset(-12f, 2f), size = Size(12f, 18f))
                                drawOval(color = lowerWingColor, topLeft = Offset(0f, 2f), size = Size(12f, 18f))
                            }
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(0f, -12f),
                                end = Offset(0f, 15f),
                                strokeWidth = 2.5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
    )
}

/**
 * Optimized RunningPlantAnimation: caches all vector Paths once per size change
 * inside drawWithCache and translates using draw-phase graphicsLayer (0 Path allocs/frame).
 */
@Composable
fun RunningPlantAnimation(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "plant_animation")

    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(280, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )

    val legSwing by infiniteTransition.animateFloat(
        initialValue = -25f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(280, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "legSwing"
    )

    Box(
        modifier = modifier
            .size(96.dp)
            .graphicsLayer { translationY = offsetY * density }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val outlineStroke = Stroke(4.5f, join = StrokeJoin.Round)
                val smileStroke = Stroke(3f, cap = StrokeCap.Round)
                val leafColor = Color(0xFF34D399)
                val potColor = AgroFlowBackground
                val inkColor = AgroFlowDeepGreen

                val leaves = listOf(
                    Path().apply {
                        moveTo(w * 0.5f, h * 0.45f)
                        quadraticTo(w * 0.35f, h * 0.2f, w * 0.5f, h * 0.1f)
                        quadraticTo(w * 0.65f, h * 0.2f, w * 0.5f, h * 0.45f)
                    },
                    Path().apply {
                        moveTo(w * 0.5f, h * 0.45f)
                        quadraticTo(w * 0.2f, h * 0.4f, w * 0.2f, h * 0.25f)
                        quadraticTo(w * 0.4f, h * 0.25f, w * 0.5f, h * 0.45f)
                    },
                    Path().apply {
                        moveTo(w * 0.5f, h * 0.45f)
                        quadraticTo(w * 0.8f, h * 0.4f, w * 0.8f, h * 0.25f)
                        quadraticTo(w * 0.6f, h * 0.25f, w * 0.5f, h * 0.45f)
                    },
                    Path().apply {
                        moveTo(w * 0.5f, h * 0.45f)
                        quadraticTo(w * 0.2f, h * 0.2f, w * 0.35f, h * 0.15f)
                        quadraticTo(w * 0.4f, h * 0.25f, w * 0.5f, h * 0.45f)
                    },
                    Path().apply {
                        moveTo(w * 0.5f, h * 0.45f)
                        quadraticTo(w * 0.8f, h * 0.2f, w * 0.65f, h * 0.15f)
                        quadraticTo(w * 0.6f, h * 0.25f, w * 0.5f, h * 0.45f)
                    }
                )

                val potPath = Path().apply {
                    moveTo(w * 0.3f, h * 0.45f)
                    lineTo(w * 0.7f, h * 0.45f)
                    lineTo(w * 0.65f, h * 0.75f)
                    lineTo(w * 0.35f, h * 0.75f)
                    close()
                }

                val rimPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            Rect(Offset(w * 0.25f, h * 0.43f), Size(w * 0.5f, h * 0.06f)),
                            CornerRadius(8f, 8f)
                        )
                    )
                }

                val smilePath = Path().apply {
                    moveTo(w * 0.47f, h * 0.65f)
                    quadraticTo(w * 0.5f, h * 0.68f, w * 0.53f, h * 0.65f)
                }

                val leftLegPivot = Offset(w * 0.4f, h * 0.75f)
                val leftLegEnd = Offset(w * 0.4f, h * 0.95f)
                val rightLegPivot = Offset(w * 0.6f, h * 0.75f)
                val rightLegEnd = Offset(w * 0.6f, h * 0.95f)
                val leftEye = Offset(w * 0.42f, h * 0.6f)
                val rightEye = Offset(w * 0.58f, h * 0.6f)

                onDrawBehind {
                    val swing = legSwing
                    rotate(swing, pivot = leftLegPivot) {
                        drawLine(color = inkColor, start = leftLegPivot, end = leftLegEnd, strokeWidth = 5.5f, cap = StrokeCap.Round)
                    }
                    rotate(-swing, pivot = rightLegPivot) {
                        drawLine(color = inkColor, start = rightLegPivot, end = rightLegEnd, strokeWidth = 5.5f, cap = StrokeCap.Round)
                    }

                    for (leaf in leaves) {
                        drawPath(path = leaf, color = leafColor)
                        drawPath(path = leaf, color = inkColor, style = outlineStroke)
                    }

                    drawPath(path = potPath, color = potColor)
                    drawPath(path = potPath, color = inkColor, style = outlineStroke)

                    drawPath(path = rimPath, color = potColor)
                    drawPath(path = rimPath, color = inkColor, style = outlineStroke)

                    drawCircle(color = inkColor, radius = 3.8f, center = leftEye)
                    drawCircle(color = inkColor, radius = 3.8f, center = rightEye)
                    drawPath(path = smilePath, color = inkColor, style = smileStroke)
                }
            }
    )
}
