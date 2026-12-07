package com.agroflow.feature.vitrina.presentation.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleGreen
import com.agroflow.feature.vitrina.data.Publicacion
import com.agroflow.feature.vitrina.presentation.VitrinaViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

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
        Configuration.getInstance().load(context, android.preference.PreferenceManager.getDefaultSharedPreferences(context))
    }

    val filteredPublicaciones = publicaciones.filter { pub ->
        when (selectedFilter) {
            "Frutas" -> pub.tituloProducto.contains("Fruta", true) || pub.descripcion?.contains("Fruta", true) == true
            "Verduras" -> pub.tituloProducto.contains("Verdura", true) || pub.descripcion?.contains("Verdura", true) == true
            else -> true
        }
    }.sortedBy { pub ->
        if (selectedFilter == "Menor Precio") pub.precio else 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vitrina Comercial") },
                actions = {
                    IconButton(onClick = { isMapView = !isMapView }) {
                        Icon(if (isMapView) Icons.Default.List else Icons.Default.Map, contentDescription = "Toggle View")
                    }
                    IconButton(onClick = onLogout) {
                        Text("Salir")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Filters
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("Todos", "Frutas", "Verduras", "Menor Precio")
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                if (isLoading && publicaciones.isEmpty()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (!error.isNullOrEmpty()) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                } else if (filteredPublicaciones.isEmpty()) {
                    Text(
                        text = "No hay resultados",
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    if (isMapView) {
                        OsmMapView(filteredPublicaciones)
                    } else {
                        androidx.compose.foundation.lazy.LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredPublicaciones) { pub ->
                                PublicacionItem(pub, context)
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
                controller.setCenter(GeoPoint(4.5709, -74.2973)) // Colombia center
            }
        },
        update = { map ->
            map.overlays.clear()
            publicaciones.forEach { pub ->
                // Use dummy coordinates based on ID or hash if latitude/longitude are missing, just for demonstration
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

// Regex sin emojis para que no dependan de la codificación del archivo
private val PHONE_REGEX = Regex("""(?:Tel:?|Contacto:?)\s*([0-9+\s-]+)""")
private val LOCATION_REGEX = Regex("""Ubicaci[oó]n:?\s*([^\n\r]+)""")

@Composable
fun PublicacionItem(pub: Publicacion, context: Context) {
    val desc = pub.descripcion.orEmpty()
    val phoneMatch = PHONE_REGEX.find(desc)
    val extractedPhone = phoneMatch?.groupValues?.get(1)?.trim()?.replace(" ", "")?.replace("-", "")
        ?.takeIf { it.isNotBlank() }

    val locationMatch = LOCATION_REGEX.find(desc)
    val extractedLocation = locationMatch?.groupValues?.get(1)?.trim()

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppleDarkGrey)
    ) {
        Column {
            if (!pub.imagenUrl.isNullOrBlank()) {
                val fullImageUrl = if (pub.imagenUrl.startsWith("http")) pub.imagenUrl
                                   else com.agroflow.core.session.SessionManager.baseUrl + pub.imagenUrl.removePrefix("/")
                coil.compose.SubcomposeAsyncImage(
                    model = fullImageUrl,
                    contentDescription = "Imagen del producto",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    loading = {
                        Box(Modifier.fillMaxSize().background(Color(0xFF2C2C2E)), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AppleGreen)
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize().background(Color(0xFF2C2C2E)), contentAlignment = Alignment.Center) {
                            Text("\uD83C\uDF3E Imagen no disponible", color = Color.LightGray)
                        }
                    }
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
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
                    Text(
                        text = "\$${pub.precio}",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppleGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray
                )

                if (extractedLocation != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("\uD83D\uDCCD ", fontSize = 16.sp)
                        Text(
                            text = extractedLocation,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }

                if (extractedPhone != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$extractedPhone"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AppleGreen),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Contactar ($extractedPhone)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
