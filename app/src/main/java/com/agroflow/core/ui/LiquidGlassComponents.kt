package com.agroflow.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.agroflow.core.session.SessionManager
import com.agroflow.core.theme.AgroFlowBackground
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowForestGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowJade
import com.agroflow.core.theme.AgroFlowMintBorder
import com.agroflow.core.theme.AgroFlowMintGlow
import com.agroflow.core.theme.AgroFlowMintHeader
import com.agroflow.core.theme.AgroFlowMintSoft
import com.agroflow.core.theme.AgroFlowMintSurface
import com.agroflow.core.theme.AgroFlowOverlayGreen
import com.agroflow.core.theme.AgroFlowSurface
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.theme.GlassCharcoalBottom
import com.agroflow.core.theme.GlassCharcoalTop
import com.agroflow.core.theme.GlassLightBottom
import com.agroflow.core.theme.GlassLightMid
import com.agroflow.core.theme.GlassLightTop
import com.agroflow.core.theme.GlassRimBright
import com.agroflow.core.theme.GlassRimCaustic
import com.agroflow.core.theme.GlassRimMid
import com.agroflow.core.theme.GlassRimSubtleGreen
import com.agroflow.core.theme.GlassShadowTint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BackdropStyle {
    SOFT_MINT,
    WARM_BEIGE,
    DEEP_FOREST
}

/**
 * Apple 2026 Living Liquid Glass Ambient Mesh Backdrop.
 * Uses a single draw-phase breathing phase (zero recompositions per frame) so light pools
 * gently drift behind translucent glass surfaces, creating genuine optical depth.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    style: BackdropStyle = BackdropStyle.SOFT_MINT,
    animated: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val phaseState = if (animated) {
        val transition = rememberInfiniteTransition(label = "liquid_mesh")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "mesh_phase"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val w = size.width
                val h = size.height
                val p = phaseState.value
                val dx1 = sin(p.toDouble()).toFloat() * w * 0.08f
                val dy1 = cos(p.toDouble()).toFloat() * h * 0.04f
                val dx2 = cos((p * 0.85f).toDouble()).toFloat() * w * 0.09f
                val dy2 = sin((p * 0.85f).toDouble()).toFloat() * h * 0.05f

                // Rich botanical emerald-mist base canvas (crisp, airy, zero yellow cast)
                val baseColors = when (style) {
                    BackdropStyle.SOFT_MINT -> listOf(
                        Color(0xFFD5F0E3),
                        AgroFlowMintSoft,
                        AgroFlowBackground,
                        Color(0xFFDCF3E8)
                    )
                    BackdropStyle.WARM_BEIGE -> listOf(
                        Color(0xFFE7F3ED),
                        AgroFlowBackground,
                        AgroFlowMintSoft,
                        Color(0xFFE2F2EA)
                    )
                    BackdropStyle.DEEP_FOREST -> listOf(
                        AgroFlowDeepGreen,
                        AgroFlowOverlayGreen,
                        Color(0xFF06271C)
                    )
                }
                drawRect(brush = Brush.verticalGradient(colors = baseColors))

                if (style == BackdropStyle.DEEP_FOREST) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(AgroFlowGreen.copy(alpha = 0.58f), Color.Transparent),
                            center = Offset(w * 0.18f + dx1, h * 0.16f + dy1),
                            radius = w * 0.92f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(AgroFlowJade.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(w * 0.84f + dx2, h * 0.82f + dy2),
                            radius = w * 0.90f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(AgroFlowMintGlow.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(w * 0.52f - dx1, h * 0.48f - dy2),
                            radius = w * 0.65f
                        )
                    )
                } else {
                    // Top emerald light pool (makes floating glass headers & top cards refract lush emerald)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AgroFlowGreen.copy(alpha = if (style == BackdropStyle.SOFT_MINT) 0.26f else 0.18f),
                                AgroFlowMintHeader.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.86f + dx1, h * 0.08f + dy1),
                            radius = w * 0.92f
                        )
                    )
                    // Mid-left crystal jade refractive orb
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AgroFlowMintGlow.copy(alpha = 0.30f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.10f + dx2, h * 0.42f + dy2),
                            radius = w * 0.82f
                        )
                    )
                    // Lower-right fresh botanical mist highlight
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AgroFlowJade.copy(alpha = 0.18f),
                                AgroFlowMintSurface.copy(alpha = 0.26f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.82f - dx2, h * 0.78f - dy1),
                            radius = w * 0.85f
                        )
                    )
                    // Lower-left deep emerald anchor orb
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AgroFlowGreen.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.16f - dx1, h * 0.90f + dy2),
                            radius = w * 0.75f
                        )
                    )
                }
            },
        content = content
    )
}

/**
 * Staggered Apple spring entrance animation (translateY + alpha + micro-scale in draw phase).
 */
@Composable
fun LiquidGlassAnimatedEntry(
    index: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val translationY = remember { Animatable(26f) }
    val scale = remember { Animatable(0.97f) }

    LaunchedEffect(Unit) {
        if (index > 0) {
            delay((index.coerceAtMost(8) * 55L))
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing))
        }
        launch {
            translationY.animateTo(
                0f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            scale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = 0.80f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = translationY.value * density
            this.scaleX = scale.value
            this.scaleY = scale.value
        }
    ) {
        content()
    }
}

/**
 * Apple 2026 Liquid Glass Card:
 * Translucent refractive crystal fill, top optical lens sheen, bottom caustic bounce,
 * 45° specular rim highlight, and tactile spring press physics.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    containerTint: Color = Color.Transparent,
    borderColor: Color = GlassRimSubtleGreen,
    elevation: Dp = 10.dp,
    glassAlphaScale: Float = 1f,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glass_card_scale"
    )

    val topFill = remember(containerTint, glassAlphaScale) {
        val base = if (containerTint == Color.Transparent) {
            GlassLightTop
        } else {
            Color(
                red = GlassLightTop.red * 0.80f + containerTint.red * 0.20f,
                green = GlassLightTop.green * 0.80f + containerTint.green * 0.20f,
                blue = GlassLightTop.blue * 0.80f + containerTint.blue * 0.20f,
                alpha = 0.78f
            )
        }
        base.copy(alpha = (base.alpha * glassAlphaScale).coerceIn(0.28f, 0.94f))
    }

    val midFill = remember(containerTint, glassAlphaScale) {
        val base = if (containerTint == Color.Transparent) {
            GlassLightMid
        } else {
            Color(
                red = GlassLightMid.red * 0.78f + containerTint.red * 0.22f,
                green = GlassLightMid.green * 0.78f + containerTint.green * 0.22f,
                blue = GlassLightMid.blue * 0.78f + containerTint.blue * 0.22f,
                alpha = 0.58f
            )
        }
        base.copy(alpha = (base.alpha * glassAlphaScale).coerceIn(0.22f, 0.88f))
    }

    val bottomFill = remember(containerTint, glassAlphaScale) {
        val base = if (containerTint == Color.Transparent) {
            GlassLightBottom
        } else {
            Color(
                red = GlassLightBottom.red * 0.82f + containerTint.red * 0.18f,
                green = GlassLightBottom.green * 0.82f + containerTint.green * 0.18f,
                blue = GlassLightBottom.blue * 0.82f + containerTint.blue * 0.18f,
                alpha = 0.68f
            )
        }
        base.copy(alpha = (base.alpha * glassAlphaScale).coerceIn(0.25f, 0.92f))
    }

    val fillBrush = remember(topFill, midFill, bottomFill) {
        Brush.verticalGradient(colors = listOf(topFill, midFill, bottomFill))
    }
    val rimBrush = remember(borderColor) {
        Brush.linearGradient(
            colors = listOf(
                GlassRimBright,
                GlassRimMid,
                borderColor,
                GlassRimCaustic
            )
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = GlassShadowTint,
                spotColor = GlassShadowTint
            )
            .clip(shape)
            .background(brush = fillBrush, shape = shape)
            .drawBehind {
                // Top curved specular lens highlight
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.52f),
                            Color.White.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.36f
                    )
                )
                // Diagonal crystal reflection band
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.12f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
            }
            .border(width = 1.2.dp, brush = rimBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Luminous colored Apple 2026 Liquid Glass card with optional gentle specular light sweep.
 */
@Composable
fun LiquidGlassAccentCard(
    modifier: Modifier = Modifier,
    accentColor: Color = AgroFlowGreen,
    secondaryColor: Color = AgroFlowDeepGreen,
    cornerRadius: Dp = 26.dp,
    shimmerSweep: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "accent_glass_scale"
    )

    val sweepState = if (shimmerSweep) {
        val transition = rememberInfiniteTransition(label = "glass_specular_sweep")
        transition.animateFloat(
            initialValue = -0.6f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sweep_x"
        )
    } else {
        null
    }

    val fillBrush = remember(accentColor, secondaryColor) {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.90f),
                secondaryColor.copy(alpha = 0.88f)
            )
        )
    }
    val rimBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.68f),
                Color.White.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.42f)
            )
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = secondaryColor.copy(alpha = 0.30f),
                spotColor = secondaryColor.copy(alpha = 0.36f)
            )
            .clip(shape)
            .background(brush = fillBrush, shape = shape)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.45f
                    )
                )
                if (sweepState != null) {
                    val sx = sweepState.value * size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            start = Offset(sx - size.width * 0.35f, 0f),
                            end = Offset(sx + size.width * 0.25f, size.height)
                        )
                    )
                }
            }
            .border(width = 1.2.dp, brush = rimBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Dark charcoal Apple Liquid Glass card (used in Vitrina Comercial).
 */
@Composable
fun LiquidGlassDarkCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = remember {
        Brush.verticalGradient(colors = listOf(GlassCharcoalTop, GlassCharcoalBottom))
    }
    val rimBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.22f)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.30f),
                spotColor = Color.Black.copy(alpha = 0.34f)
            )
            .clip(shape)
            .background(brush = fillBrush, shape = shape)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.28f
                    )
                )
            }
            .border(width = 1.1.dp, brush = rimBrush, shape = shape)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * Apple iOS 26 Floating Liquid Glass Top Bar:
 * Replaces heavy opaque Material header blocks with floating crystal pills & circular glass icon buttons.
 */
@Composable
fun LiquidGlassFloatingTopBar(
    title: String,
    subtitle: String? = null,
    titleIcon: ImageVector? = null,
    leadingIcon: ImageVector,
    leadingContentDescription: String,
    onLeadingClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentPill: Boolean = true,
    trailingContent: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left circular Liquid Glass button
        LiquidGlassCircleIconButton(
            icon = leadingIcon,
            contentDescription = leadingContentDescription,
            tint = if (accentPill) AgroFlowDeepGreen else AppleDarkGrey,
            onClick = onLeadingClick
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Center Floating Liquid Glass Title Capsule
        val capsuleShape = CircleShape
        val capsuleFill = if (accentPill) {
            Brush.linearGradient(
                colors = listOf(
                    AgroFlowDeepGreen.copy(alpha = 0.88f),
                    AgroFlowGreen.copy(alpha = 0.84f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.80f), Color.White.copy(alpha = 0.58f))
            )
        }
        val capsuleBorder = if (accentPill) {
            Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.16f))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(GlassRimBright, GlassRimSubtleGreen)
            )
        }
        val fgColor = if (accentPill) Color.White else AppleDarkGrey

        Box(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 10.dp,
                    shape = capsuleShape,
                    ambientColor = AgroFlowDeepGreen.copy(alpha = 0.22f),
                    spotColor = AgroFlowDeepGreen.copy(alpha = 0.25f)
                )
                .clip(capsuleShape)
                .background(brush = capsuleFill, shape = capsuleShape)
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.5f
                        )
                    )
                }
                .border(1.dp, capsuleBorder, capsuleShape)
                .padding(horizontal = 16.dp, vertical = if (subtitle != null) 7.dp else 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (titleIcon != null) {
                    Icon(
                        imageVector = titleIcon,
                        contentDescription = null,
                        tint = fgColor.copy(alpha = 0.92f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        color = fgColor,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = fgColor.copy(alpha = 0.80f),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Right trailing action slot
        trailingContent()
    }
}

/**
 * Circular translucent Liquid Glass icon button (iOS 26 toolbar orb).
 */
@Composable
fun LiquidGlassCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = AgroFlowDeepGreen,
    size: Dp = 44.dp,
    badgeColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "circle_glass_btn"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(8.dp, CircleShape, ambientColor = GlassShadowTint, spotColor = GlassShadowTint)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.84f), Color.White.copy(alpha = 0.56f))
                )
            )
            .border(
                1.1.dp,
                Brush.linearGradient(colors = listOf(GlassRimBright, GlassRimSubtleGreen, GlassRimCaustic)),
                CircleShape
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        if (badgeColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 9.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .border(1.dp, Color.White, CircleShape)
            )
        }
    }
}

data class LiquidSegmentItem(
    val label: String,
    val count: Int,
    val icon: ImageVector,
    val accentColor: Color
)

/**
 * Apple iOS 26 Liquid Glass Sliding Segmented Control:
 * Animated crystal capsule smoothly slides behind the active segment with spring physics.
 */
@Composable
fun LiquidGlassSegmentedControl(
    items: List<LiquidSegmentItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val activeAccent = items.getOrNull(safeIndex)?.accentColor ?: AgroFlowGreen

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = GlassShadowTint, spotColor = GlassShadowTint)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.68f), Color.White.copy(alpha = 0.44f))
                )
            )
            .border(
                1.1.dp,
                Brush.linearGradient(colors = listOf(GlassRimBright, GlassRimSubtleGreen, GlassRimCaustic)),
                RoundedCornerShape(22.dp)
            )
            .padding(4.dp)
    ) {
        val segmentWidth = if (items.isNotEmpty()) maxWidth / items.size else maxWidth
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * safeIndex,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "segment_slide"
        )
        val indicatorTint by animateColorAsState(
            targetValue = activeAccent,
            label = "segment_tint"
        )

        // Sliding luminous Liquid Glass capsule indicator
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .height(50.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = indicatorTint.copy(alpha = 0.35f))
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            indicatorTint.copy(alpha = 0.92f),
                            indicatorTint.copy(alpha = 0.80f)
                        )
                    )
                )
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.5f
                        )
                    )
                }
                .border(1.dp, Color.White.copy(alpha = 0.52f), RoundedCornerShape(18.dp))
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                val isSelected = index == safeIndex
                val fg by animateColorAsState(
                    targetValue = if (isSelected) Color.White else AppleDarkGrey,
                    label = "segment_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else item.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.count.toString(),
                                color = fg,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = item.label,
                            color = fg.copy(alpha = if (isSelected) 0.96f else 0.72f),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Luminous frosted icon badge replacing flat circles and emojis across the entire UI.
 */
@Composable
fun LiquidGlassIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color = AgroFlowGreen,
    containerColor: Color = tint.copy(alpha = 0.16f),
    size: Dp = 46.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = RoundedCornerShape(15.dp),
    modifier: Modifier = Modifier
) {
    val rimBrush = remember(tint) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.92f),
                tint.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.65f)
            )
        )
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.68f),
                        containerColor
                    )
                ),
                shape = shape
            )
            .border(width = 1.dp, brush = rimBrush, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Capsule Apple Liquid Glass primary button with optical sheen and subtle tactile bounce.
 */
@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = AgroFlowGreen,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    height: Dp = 52.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glass_btn_scale"
    )

    val effectiveBg = if (enabled) containerColor else containerColor.copy(alpha = 0.45f)

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = contentColor,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = contentColor.copy(alpha = 0.7f)
        ),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        ),
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = CircleShape,
                ambientColor = effectiveBg.copy(alpha = 0.36f),
                spotColor = effectiveBg.copy(alpha = 0.42f)
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        effectiveBg.copy(alpha = 0.90f),
                        effectiveBg
                    )
                ),
                shape = CircleShape
            )
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.52f
                    )
                )
            }
            .border(
                width = 1.1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.58f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = CircleShape
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Translucent glass secondary pill button (frosted crystal fill with green accent ink).
 */
@Composable
fun LiquidGlassFrostedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = AgroFlowDeepGreen,
    height: Dp = 50.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "frosted_btn_scale"
    )

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(8.dp, CircleShape, ambientColor = GlassShadowTint, spotColor = GlassShadowTint)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.84f), Color.White.copy(alpha = 0.60f))
                )
            )
            .border(
                1.2.dp,
                Brush.linearGradient(colors = listOf(GlassRimBright, tint.copy(alpha = 0.28f), GlassRimCaustic)),
                CircleShape
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = tint,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Translucent glass pill chip for filters, periods, and quick actions.
 */
@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selectedColor: Color = AgroFlowGreen
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) selectedColor else Color.White.copy(alpha = 0.64f),
        label = "chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else AppleDarkGrey,
        label = "chip_fg"
    )
    val borderColor = if (selected) {
        Color.White.copy(alpha = 0.48f)
    } else {
        GlassRimBright
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = bgColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (selected) 5.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

/**
 * Floating Liquid Glass Action Button with luminous rim.
 */
@Composable
fun LiquidGlassFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    containerColor: Color = AgroFlowGreen,
    contentColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "fab_scale"
    )

    Box(
        modifier = modifier
            .size(58.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = containerColor.copy(alpha = 0.45f),
                spotColor = containerColor.copy(alpha = 0.48f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        containerColor.copy(alpha = 0.92f),
                        AgroFlowDeepGreen
                    )
                ),
                shape = shape
            )
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.48f
                    )
                )
            }
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.65f),
                        Color.White.copy(alpha = 0.16f)
                    )
                ),
                shape = shape
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(26.dp)
        )
    }
}

/**
 * Clean empty/prompt state presented inside a floating Liquid Glass card.
 */
@Composable
fun LiquidGlassEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LiquidGlassIconBadge(
                    icon = icon,
                    contentDescription = null,
                    tint = AgroFlowGreen,
                    size = 64.dp,
                    iconSize = 30.dp,
                    shape = RoundedCornerShape(20.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AppleDarkGrey,
                    textAlign = TextAlign.Center
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
                if (actionLabel != null && onAction != null) {
                    Spacer(modifier = Modifier.height(20.dp))
                    LiquidGlassButton(
                        text = actionLabel,
                        onClick = onAction,
                        height = 46.dp
                    )
                }
            }
        }
    }
}

/**
 * Clean section header with optional subtitle and trailing action.
 */
@Composable
fun LiquidGlassSectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = AppleDarkGrey
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AgroFlowGreen,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

/**
 * Frosted glass TextField colors preserving the AgroFlow green & warm neutral palette.
 */
@Composable
fun liquidGlassTextFieldColors(
    containerColor: Color = Color.White.copy(alpha = 0.72f),
    focusedTextColor: Color = AgroFlowDeepGreen,
    unfocusedTextColor: Color = AppleDarkGrey
): TextFieldColors = TextFieldDefaults.colors(
    focusedContainerColor = containerColor,
    unfocusedContainerColor = containerColor.copy(alpha = (containerColor.alpha * 0.85f).coerceIn(0f, 1f)),
    errorContainerColor = Color(0xFFFFF5F5),
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    errorIndicatorColor = Color.Transparent,
    focusedTextColor = focusedTextColor,
    unfocusedTextColor = unfocusedTextColor,
    errorTextColor = AppleDarkGrey,
    focusedPlaceholderColor = AppleTextSecondary,
    unfocusedPlaceholderColor = AppleTextSecondary,
    errorPlaceholderColor = AppleRed,
    cursorColor = AgroFlowGreen,
    errorCursorColor = AppleRed,
    focusedLeadingIconColor = AgroFlowGreen,
    unfocusedLeadingIconColor = AppleTextSecondary,
    focusedTrailingIconColor = AgroFlowGreen,
    unfocusedTrailingIconColor = AppleTextSecondary,
    errorTrailingIconColor = AppleRed
)

/**
 * Resolves a stored user profile photo path (relative `/uploads/...`, `http`, `content:`, or `file:`)
 * into a Coil-loadable model string.
 */
fun resolveUserPhotoUrl(rawPath: String?): String? {
    if (rawPath.isNullOrBlank()) return null
    val trimmed = rawPath.trim()
    if (trimmed.startsWith("http://", true) ||
        trimmed.startsWith("https://", true) ||
        trimmed.startsWith("content:", true) ||
        trimmed.startsWith("file:", true)
    ) {
        return trimmed
    }
    return SessionManager.baseUrl + trimmed.removePrefix("/")
}

/**
 * Circular Liquid Glass Profile Avatar:
 * Shows the user's real profile photo with a luminous emerald crystal ring, smooth loading shimmer,
 * crisp initials/icon fallback when no photo exists, and optional online status indicator dot.
 */
@Composable
fun LiquidGlassUserAvatar(
    photoUrl: String?,
    displayName: String,
    size: Dp = 72.dp,
    showOnlineDot: Boolean = true,
    darkSurface: Boolean = true,
    fallbackIcon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val resolvedUrl = remember(photoUrl) { resolveUserPhotoUrl(photoUrl) }
    val initials = remember(displayName) {
        displayName
            .trim()
            .split(" ", ".", "_", "-")
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "A" }
    }

    val ringBrush = remember(darkSurface) {
        if (darkSurface) {
            Brush.linearGradient(
                colors = listOf(
                    AgroFlowMintGlow,
                    Color.White.copy(alpha = 0.85f),
                    AgroFlowJade
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White,
                    AgroFlowMintBorder,
                    AgroFlowGreen.copy(alpha = 0.65f)
                )
            )
        }
    }

    val fallbackBg = remember(darkSurface) {
        if (darkSurface) {
            Brush.linearGradient(
                colors = listOf(
                    AgroFlowGreen.copy(alpha = 0.88f),
                    AgroFlowForestGreen.copy(alpha = 0.95f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    AgroFlowMintSurface,
                    AgroFlowMintHeader.copy(alpha = 0.85f)
                )
            )
        }
    }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = AgroFlowDeepGreen.copy(alpha = 0.35f),
                    spotColor = AgroFlowDeepGreen.copy(alpha = 0.38f)
                )
                .clip(CircleShape)
                .border(2.dp, ringBrush, CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
                .background(fallbackBg),
            contentAlignment = Alignment.Center
        ) {
            if (resolvedUrl != null) {
                SubcomposeAsyncImage(
                    model = resolvedUrl,
                    contentDescription = "Foto de perfil de $displayName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .shimmerEffect(cornerRadius = size)
                        )
                    },
                    error = {
                        AvatarFallbackContent(
                            initials = initials,
                            fallbackIcon = fallbackIcon,
                            darkSurface = darkSurface,
                            size = size
                        )
                    }
                )
            } else {
                AvatarFallbackContent(
                    initials = initials,
                    fallbackIcon = fallbackIcon,
                    darkSurface = darkSurface,
                    size = size
                )
            }
        }

        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
                    .size((size * 0.22f).coerceIn(11.dp, 16.dp))
                    .clip(CircleShape)
                    .background(AgroFlowJade)
                    .border(
                        width = 2.dp,
                        color = if (darkSurface) AgroFlowDeepGreen else Color.White,
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
private fun AvatarFallbackContent(
    initials: String,
    fallbackIcon: ImageVector?,
    darkSurface: Boolean,
    size: Dp
) {
    if (fallbackIcon != null && initials == "A") {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = null,
            tint = if (darkSurface) Color.White else AgroFlowDeepGreen,
            modifier = Modifier.size(size * 0.44f)
        )
    } else {
        Text(
            text = initials,
            color = if (darkSurface) Color.White else AgroFlowDeepGreen,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.32f).sp
        )
    }
}

/**
 * Frosted glass OutlinedTextField colors preserving the AgroFlow green & white palette.
 */
@Composable
fun liquidGlassOutlinedFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = AppleDarkGrey,
    unfocusedTextColor = AppleDarkGrey,
    focusedContainerColor = AgroFlowSurface.copy(alpha = 0.82f),
    unfocusedContainerColor = AgroFlowSurface.copy(alpha = 0.64f),
    focusedBorderColor = AgroFlowGreen,
    unfocusedBorderColor = AgroFlowMintBorder.copy(alpha = 0.65f),
    cursorColor = AgroFlowGreen,
    focusedLabelColor = AgroFlowGreen,
    unfocusedLabelColor = AppleTextSecondary,
    focusedLeadingIconColor = AgroFlowGreen,
    unfocusedLeadingIconColor = AppleTextSecondary,
    focusedTrailingIconColor = AgroFlowGreen,
    unfocusedTrailingIconColor = AppleTextSecondary
)
