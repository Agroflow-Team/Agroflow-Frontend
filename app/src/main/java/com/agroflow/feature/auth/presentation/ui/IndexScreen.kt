package com.agroflow.feature.auth.presentation.ui

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agroflow.R
import com.agroflow.core.theme.AgroFlowBackground
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowMintSoft
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.theme.GlassRimBright
import com.agroflow.core.ui.LiquidGlassAnimatedEntry
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassFrostedButton
import com.agroflow.core.ui.LiquidGlassIconBadge
import kotlinx.coroutines.delay

private data class HeroSlide(
    val imageRes: Int,
    val badge: String,
    val headline: String,
    val subtitle: String
)

private val HERO_SLIDES = listOf(
    HeroSlide(R.drawable.campo, "Ecosistema Agrícola", "Bienvenido a AgroFlow", "Tecnología de campo simple, fluida y lista incluso sin conexión."),
    HeroSlide(R.drawable.campito, "Gestión de Fincas", "Control Total de tu Cultivo", "Organiza personal, insumos y tareas diarias desde tu celular."),
    HeroSlide(R.drawable.campos, "Finanzas Claras", "Decisiones con Datos Reales", "Monitorea ventas, egresos y rentabilidad en tiempo real."),
    HeroSlide(R.drawable.arandanos, "Vitrina Comercial", "Cosechas Frescas al Instante", "Publica tu producción y conecta directo con compradores."),
    HeroSlide(R.drawable.cebollas, "Trabajo en Equipo", "Tareas Siempre en Orden", "Asigna labores a tus trabajadores y sigue su avance al minuto."),
    HeroSlide(R.drawable.moras, "Sin Intermediarios", "Mejores Precios del Campo", "Comercio transparente entre agricultores y clientes finales."),
    HeroSlide(R.drawable.papa, "Inventario Inteligente", "Insumos Bajo Control", "Registra entradas, usos y stock disponible sin complicaciones."),
    HeroSlide(R.drawable.papa_criolla, "Productividad Rural", "Tu Finca en la Palma de tu Mano", "Diseñado para funcionar con fluidez en el campo y la ciudad."),
    HeroSlide(R.drawable.zanahorias, "Crecimiento Sostenible", "Impulsa tu Producción", "Todo el ciclo agrícola unido en una sola plataforma.")
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IndexScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegistroCliente: () -> Unit
) {
    val scrollState = rememberScrollState()
    val pagerState = rememberPagerState(pageCount = { HERO_SLIDES.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4200)
            val nextPage = (pagerState.currentPage + 1) % HERO_SLIDES.size
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
        }
    }

    val activeSlide = HERO_SLIDES[pagerState.currentPage]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFlowBackground)
    ) {
        // 1. Full-bleed refractive ambient extension behind lower Liquid Glass cards
        // On Android 12+ (API 31+), hardware RenderEffect blurs the active crop image softly underneath!
        Image(
            painter = painterResource(id = activeSlide.imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(34.dp)
                    } else {
                        Modifier
                    }
                )
        )

        // Luminous warm-cream + emerald atmospheric veil so glass surfaces visibly refract lush tones
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.36f to AgroFlowDeepGreen.copy(alpha = 0.28f),
                        0.50f to AgroFlowMintSoft.copy(alpha = 0.72f),
                        0.72f to AgroFlowBackground.copy(alpha = 0.84f),
                        1.0f to AgroFlowMintSoft.copy(alpha = 0.88f)
                    )
                )
        )

        // 2. Scrollable Hero + Floating Apple 2026 Liquid Glass Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Immersive Curved Hero Carousel Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(410.dp)
                    .clip(RoundedCornerShape(bottomStart = 38.dp, bottomEnd = 38.dp))
                    .shadow(16.dp, RoundedCornerShape(bottomStart = 38.dp, bottomEnd = 38.dp))
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    HeroCarouselItem(
                        page = page,
                        isActive = pagerState.currentPage == page
                    )
                }

                // Cinematic lighting gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.48f),
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.76f)
                                )
                            )
                        )
                )

                // Animated Hero Headline & Liquid Glass Indicator
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Frosted emerald crystal pill badge
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f))
                            .border(1.dp, Color.White.copy(alpha = 0.44f), CircleShape)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        AnimatedContent(
                            targetState = activeSlide.badge,
                            transitionSpec = {
                                (fadeIn(tween(260)) + slideInVertically { it / 3 })
                                    .togetherWith(fadeOut(tween(180)) + slideOutVertically { -it / 3 })
                            },
                            label = "hero_badge"
                        ) { badgeText ->
                            Text(
                                text = badgeText,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    AnimatedContent(
                        targetState = activeSlide.headline to activeSlide.subtitle,
                        transitionSpec = {
                            (fadeIn(tween(340)) + slideInVertically { it / 4 })
                                .togetherWith(fadeOut(tween(220)) + slideOutVertically { -it / 4 })
                        },
                        label = "hero_copy"
                    ) { (headline, subtitle) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Liquid Glass Pager Capsule
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.24f))
                            .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(HERO_SLIDES.size) { iteration ->
                            val isSelected = pagerState.currentPage == iteration
                            val dotWidth by animateDpAsState(
                                targetValue = if (isSelected) 24.dp else 7.dp,
                                animationSpec = spring(dampingRatio = 0.75f),
                                label = "dot_width"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(7.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color.White else Color.White.copy(alpha = 0.42f)
                                    )
                            )
                        }
                    }
                }
            }

            // Floating Liquid Glass Sections over the softly blurred refractive background
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Quick Feature Highlights Strip
                LiquidGlassAnimatedEntry(index = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassHighlightPill(
                            icon = Icons.Rounded.CloudDone,
                            label = "Modo Offline",
                            modifier = Modifier.weight(1f)
                        )
                        GlassHighlightPill(
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            label = "Finanzas",
                            modifier = Modifier.weight(1f)
                        )
                        GlassHighlightPill(
                            icon = Icons.Rounded.Storefront,
                            label = "Vitrina",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Farmers Liquid Glass Card
                LiquidGlassAnimatedEntry(index = 1) {
                    InfoCard(
                        title = "¿Para Agricultores?",
                        description = "Gestiona tu inventario, tareas de empleados y finanzas en un solo lugar. Trabaja offline y sincroniza cuando tengas conexión.",
                        imageRes = R.drawable.campo,
                        icon = Icons.Rounded.Agriculture,
                        tag = "Gestión Integral"
                    )
                }

                // Clients Liquid Glass Card
                LiquidGlassAnimatedEntry(index = 2) {
                    InfoCard(
                        title = "¿Para Clientes?",
                        description = "Explora los catálogos de cosechas directamente de las manos de los agricultores y asegura los mejores precios.",
                        imageRes = R.drawable.tomates,
                        icon = Icons.Rounded.Storefront,
                        tag = "Compra Directa"
                    )
                }

                // Floating Apple 2026 Liquid Glass CTA Card
                LiquidGlassAnimatedEntry(index = 3) {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 28.dp,
                        glassAlphaScale = 0.96f,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Text(
                            text = "Comienza ahora",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AgroFlowDeepGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Accede a tu finca o crea una cuenta de cliente en segundos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppleTextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LiquidGlassButton(
                            text = "Iniciar Sesión",
                            icon = Icons.AutoMirrored.Rounded.Login,
                            onClick = onNavigateToLogin,
                            containerColor = AgroFlowGreen,
                            modifier = Modifier.fillMaxWidth(),
                            height = 52.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LiquidGlassFrostedButton(
                            text = "Registrarme como Cliente",
                            icon = Icons.Rounded.PersonAdd,
                            onClick = onNavigateToRegistroCliente,
                            tint = AgroFlowDeepGreen,
                            modifier = Modifier.fillMaxWidth(),
                            height = 50.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // 3. Floating Apple 2026 Liquid Glass Top Navigation Capsule (always pinned on top)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Brand Pill
            Row(
                modifier = Modifier
                    .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.30f))
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(alpha = 0.56f), CircleShape)
                    .padding(start = 5.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f))
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_logo),
                        contentDescription = "Logo AgroFlow",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AgroFlow",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            // Frosted Crystal Login Pill
            LiquidGlassFrostedButton(
                text = "Iniciar Sesión",
                icon = Icons.AutoMirrored.Rounded.Login,
                onClick = onNavigateToLogin,
                tint = AgroFlowDeepGreen,
                height = 44.dp
            )
        }
    }
}

@Composable
private fun GlassHighlightPill(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        elevation = 6.dp,
        glassAlphaScale = 0.92f,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiquidGlassIconBadge(
                icon = icon,
                contentDescription = null,
                tint = AgroFlowGreen,
                size = 34.dp,
                iconSize = 18.dp,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = AppleDarkGrey,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HeroCarouselItem(page: Int, isActive: Boolean = true) {
    val imageRes = HERO_SLIDES[page.coerceIn(0, HERO_SLIDES.lastIndex)].imageRes

    val scale = if (isActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "zoom_effect")
        val animated by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(
                animation = tween(9000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )
        animated
    } else {
        1f
    }

    Image(
        painter = painterResource(id = imageRes),
        contentDescription = null,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentScale = ContentScale.Crop
    )
}

@Composable
fun InfoCard(
    title: String,
    description: String,
    imageRes: Int,
    icon: ImageVector = Icons.Rounded.Agriculture,
    tag: String? = null
) {
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        glassAlphaScale = 0.94f,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassIconBadge(
                        icon = icon,
                        contentDescription = null,
                        tint = AgroFlowGreen,
                        size = 36.dp,
                        iconSize = 19.dp,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = AgroFlowDeepGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleDarkGrey.copy(alpha = 0.78f)
                )
                if (!tag.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = CircleShape,
                        color = AgroFlowGreen.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AgroFlowGreen.copy(alpha = 0.24f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = AgroFlowGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = AgroFlowDeepGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier
                    .size(92.dp)
                    .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = AgroFlowDeepGreen.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, GlassRimBright, RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}
