package com.agroflow.feature.vitrina.presentation.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.preference.PreferenceManager
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ImageNotSupported
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleGreen
import com.agroflow.core.theme.AppleLightGrey
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassChip
import com.agroflow.core.ui.LiquidGlassDarkCard
import com.agroflow.core.ui.LiquidGlassEmptyState
import com.agroflow.core.ui.parsePublicacionDescription
import com.agroflow.feature.vitrina.data.Publicacion
import com.agroflow.feature.vitrina.presentation.VitrinaViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private val VITRINA_FILTERS = listOf("Todos", "Frutas", "Verduras", "Menor Precio")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitrinaScreen(
    onLogout: () -> Unit,
    viewModel: VitrinaViewModel = viewModel()
) {
    val publicaciones by viewModel.publicacionesActivas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val context = LocalContext.current

    var isMapView by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("Todos") }

    LaunchedEffect(Unit) {
        viewModel.loadPublicacionesActivas()
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
    }

    val filteredPublicaciones = remember(publicaciones, selectedFilter) {
        val base = publicaciones.filter { pub ->
            when (selectedFilter) {
                "Frutas" -> pub.tituloProducto.contains("Fruta", true) || pub.descripcion?.contains("Fruta", true) == true
                "Verduras" -> pub.tituloProducto.contains("Verdura", true) || pub.descripcion?.contains("Verdura", true) == true
                else -> true
            }
        }
        if (selectedFilter == "Menor Precio") base.sortedBy { it.precio } else base
    }

    LiquidGlassBackdrop(style = BackdropStyle.WARM_BEIGE) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White.copy(alpha = 0.86f)
                    ),
                    title = {
                        Text(
                            text = "Vitrina Comercial",
                            fontWeight = FontWeight.Bold,
                            color = AgroFlowDeepGreen
                        )
                    },
                    actions = {
                        IconButton(onClick = { isMapView = !isMapView }) {
                            Icon(
                                imageVector = if (isMapView) Icons.AutoMirrored.Rounded.List else Icons.Rounded.Map,
                                contentDescription = "Cambiar vista",
                                tint = AgroFlowGreen
                            )
                        }
                        IconButton(onClick = onLogout) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Salir",
                                tint = AppleRed
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(VITRINA_FILTERS, key = { it }) { filter ->
                        LiquidGlassChip(
                            label = filter,
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    if (isLoading && publicaciones.isEmpty()) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = AgroFlowGreen
                        )
                    } else if (!error.isNullOrEmpty()) {
                        Text(
                            text = error ?: "",
                            color = AppleRed,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    } else if (filteredPublicaciones.isEmpty()) {
                        LiquidGlassEmptyState(
                            icon = Icons.Rounded.Storefront,
                            title = "No hay resultados",
                            subtitle = "Prueba con otro filtro para explorar los productos disponibles."
                        )
                    } else {
                        if (isMapView) {
                            OsmMapView(filteredPublicaciones)
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredPublicaciones, key = { it.id }) { pub ->
                                    PublicacionItem(pub, context)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OsmMapView(publicaciones: List<Publicacion>) {
    val context = LocalContext.current
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            MapView(context).apply {
                setMultiTouchControls(true)
                controller.setZoom(6.0)
                controller.setCenter(GeoPoint(4.5709, -74.2973))
            }
        },
        update = { map ->
            map.overlays.clear()
            publicaciones.forEach { pub ->
                val hash = pub.id.hashCode()
                val lat = 4.5709 + (hash % 100) / 100.0 * 4.0 - 2.0
                val lon = -74.2973 + (hash % 100) / 100.0 * 4.0 - 2.0

                val marker = Marker(map).apply {
                    position = GeoPoint(lat, lon)
                    title = pub.tituloProducto
                    snippet = "\$${pub.precio}"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                map.overlays.add(marker)
            }
            map.invalidate()
        }
    )
}

@Composable
fun PublicacionItem(pub: Publicacion, context: Context) {
    val meta = remember(pub.descripcion) { parsePublicacionDescription(pub.descripcion) }
    val extractedPhone = meta.phone?.replace(" ", "")?.replace("-", "")?.takeIf { it.isNotBlank() }
    val extractedLocation = meta.location
    val cleanDescription = meta.cleanDescription

    LiquidGlassDarkCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        cornerRadius = 24.dp
    ) {
        if (!pub.imagenUrl.isNullOrBlank()) {
            val fullImageUrl = resolveImageUrl(pub.imagenUrl)
            SubcomposeAsyncImage(
                model = fullImageUrl,
                contentDescription = "Imagen del producto",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(AppleLightGrey),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AppleGreen)
                    }
                },
                error = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(AppleLightGrey),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.ImageNotSupported,
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Imagen no disponible", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            )
        }

        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pub.tituloProducto,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "\$${pub.precio}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AppleGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            if (cleanDescription.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = cleanDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            if (extractedLocation != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = AppleGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = extractedLocation,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }

            if (extractedPhone != null) {
                Spacer(modifier = Modifier.height(16.dp))
                LiquidGlassButton(
                    text = "Contactar ($extractedPhone)",
                    icon = Icons.Rounded.Phone,
                    containerColor = AppleGreen,
                    contentColor = AppleDarkGrey,
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$extractedPhone"))
                        context.startActivity(intent)
                    }
                )
            }
        }
    }
}
