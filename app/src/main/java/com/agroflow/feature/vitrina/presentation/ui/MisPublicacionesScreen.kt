package com.agroflow.feature.vitrina.presentation.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ImageNotSupported
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import com.agroflow.core.session.SessionManager
import com.agroflow.core.theme.AgroFlowBackground
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowMintSoft
import com.agroflow.core.theme.AgroFlowSurface
import com.agroflow.core.theme.AppleBlue
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassEmptyState
import com.agroflow.core.ui.LiquidGlassFab
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.buildPublicacionDescription
import com.agroflow.core.ui.liquidGlassOutlinedFieldColors
import com.agroflow.core.ui.parsePublicacionDescription
import com.agroflow.feature.personnel.presentation.PersonnelViewModel
import com.agroflow.feature.vitrina.data.CreatePublicacionRequest
import com.agroflow.feature.vitrina.data.Publicacion
import com.agroflow.feature.vitrina.presentation.VitrinaViewModel

/** Convierte una ruta relativa del backend ("/uploads/x.jpg") en URL completa. */
internal fun resolveImageUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    if (path.startsWith("http") || path.startsWith("content:") || path.startsWith("file:")) return path
    return SessionManager.baseUrl + path.removePrefix("/")
}

/** Vista previa de la imagen seleccionada (Uri local o URL remota). Toca para cambiarla. */
@Composable
fun ImagePreviewBox(model: Any?, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(AgroFlowMintSoft)
            .border(1.dp, AgroFlowGreen.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (model != null) {
            SubcomposeAsyncImage(
                model = model,
                contentDescription = "Vista previa de la imagen",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = { CircularProgressIndicator(color = AgroFlowGreen, modifier = Modifier.size(32.dp)) },
                error = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.ImageNotSupported,
                            contentDescription = null,
                            tint = AppleTextSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("No se pudo cargar la imagen", color = AppleTextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LiquidGlassIconBadge(
                    icon = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = AgroFlowGreen,
                    size = 54.dp,
                    iconSize = 26.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Toca para elegir una foto",
                    color = AppleTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisPublicacionesScreen(
    personnelViewModel: PersonnelViewModel,
    viewModel: VitrinaViewModel = viewModel()
) {
    val publicaciones by viewModel.misPublicaciones.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var publicacionToEdit by remember { mutableStateOf<Publicacion?>(null) }
    var publicacionToDelete by remember { mutableStateOf<Publicacion?>(null) }

    val selectedFinca = personnelViewModel.selectedFinca
    val fincaId = selectedFinca?.id

    LaunchedEffect(fincaId) {
        if (fincaId != null) {
            viewModel.loadMisPublicaciones(fincaId)
        }
    }

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Scaffold(
            floatingActionButton = {
                if (fincaId != null) {
                    LiquidGlassFab(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Nueva Publicación",
                        onClick = { showCreateDialog = true },
                        containerColor = AgroFlowGreen
                    )
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (fincaId == null) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Agriculture,
                        title = "Selecciona una finca",
                        subtitle = "Selecciona una finca en la pestaña Fincas para ver tus publicaciones."
                    )
                } else if (isLoading && publicaciones.isEmpty()) {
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
                } else if (publicaciones.isEmpty()) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Storefront,
                        title = "Sin publicaciones",
                        subtitle = "No tienes publicaciones en ${selectedFinca.nombre}."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(publicaciones, key = { it.id }) { pub ->
                            MiPublicacionItem(
                                pub = pub,
                                onToggleState = { isActiva ->
                                    val newState = if (isActiva) "ACTIVA" else "VENDIDA"
                                    viewModel.updateEstado(pub.id, newState, fincaId)
                                },
                                onEdit = { publicacionToEdit = pub },
                                onDelete = { publicacionToDelete = pub }
                            )
                        }
                    }
                }
            }
        }
    }

    val context = LocalContext.current
    if (showCreateDialog && fincaId != null) {
        CreatePublicacionDialog(
            fincaId = fincaId,
            onDismiss = { showCreateDialog = false },
            onCreate = { request, uri ->
                viewModel.createPublicacionWithImage(context, uri, request) {
                    showCreateDialog = false
                }
            }
        )
    }

    publicacionToEdit?.let { pub ->
        EditPublicacionDialog(
            publicacion = pub,
            fincaId = fincaId ?: "",
            onDismiss = { publicacionToEdit = null },
            onEdit = { request, uri ->
                viewModel.updatePublicacionWithImage(pub.id, context, uri, request) {
                    publicacionToEdit = null
                }
            }
        )
    }

    publicacionToDelete?.let { pub ->
        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            onDismissRequest = { publicacionToDelete = null },
            title = { Text("Eliminar Publicación", fontWeight = FontWeight.Bold, color = AgroFlowDeepGreen) },
            text = { Text("¿Estás seguro de que deseas eliminar esta publicación?") },
            confirmButton = {
                LiquidGlassButton(
                    text = "Eliminar",
                    containerColor = AppleRed,
                    height = 44.dp,
                    onClick = {
                        viewModel.deletePublicacion(pub.id, fincaId ?: "") {
                            publicacionToDelete = null
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { publicacionToDelete = null }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            },
            containerColor = AgroFlowSurface
        )
    }
}

@Composable
fun MiPublicacionItem(
    pub: Publicacion,
    onToggleState: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val meta = remember(pub.descripcion) { parsePublicacionDescription(pub.descripcion) }
    val phone = meta.phone
    val location = meta.location ?: "Finca"
    val cleanDesc = meta.cleanDescription

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(0.dp)
    ) {
        if (!pub.imagenUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = resolveImageUrl(pub.imagenUrl),
                contentDescription = "Imagen del producto",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(AgroFlowMintSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AgroFlowGreen)
                    }
                },
                error = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(AgroFlowMintSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.ImageNotSupported,
                                contentDescription = null,
                                tint = AppleTextSecondary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Imagen no disponible", color = AppleTextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        AgroFlowMintSoft,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassIconBadge(
                    icon = Icons.Rounded.Eco,
                    contentDescription = null,
                    tint = AgroFlowGreen,
                    size = 64.dp,
                    iconSize = 32.dp,
                    shape = CircleShape
                )
            }
        }

        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = pub.tituloProducto,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = AgroFlowDeepGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "\$${pub.precio}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AgroFlowGreen
            )
            Text(
                text = "Disponibles: ${pub.cantidadDisponible}",
                style = MaterialTheme.typography.bodyMedium,
                color = AppleTextSecondary
            )
            if (phone != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = AgroFlowGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = phone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleDarkGrey
                    )
                }
            }

            if (cleanDesc.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = cleanDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleDarkGrey.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (pub.estadoPublicacion == "ACTIVA") "ACTIVA" else "VENDIDO",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (pub.estadoPublicacion == "ACTIVA") AgroFlowGreen else AppleTextSecondary
                    )
                    Switch(
                        checked = pub.estadoPublicacion == "ACTIVA",
                        onCheckedChange = onToggleState,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AgroFlowGreen
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AgroFlowBackground)
                            .border(1.dp, AgroFlowGreen.copy(alpha = 0.22f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Editar",
                            tint = AgroFlowGreen,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AppleRed.copy(alpha = 0.10f))
                            .border(1.dp, AppleRed.copy(alpha = 0.24f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Eliminar",
                            tint = AppleRed,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LiquidGlassButton(
                text = "Ver Ubicación",
                icon = Icons.Rounded.LocationOn,
                containerColor = AppleBlue,
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp,
                onClick = {
                    val uri = Uri.parse("geo:0,0?q=${Uri.encode(location)}")
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    intent.setPackage("com.google.android.apps.maps")
                    if (intent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(intent)
                    } else {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePublicacionDialog(
    fincaId: String,
    onDismiss: () -> Unit,
    onCreate: (CreatePublicacionRequest, Uri?) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val textFieldColors = liquidGlassOutlinedFieldColors()

    AlertDialog(
        shape = RoundedCornerShape(28.dp),
        containerColor = AgroFlowBackground,
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Nueva Publicación",
                color = AgroFlowDeepGreen,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título del producto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp)
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio (\$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it },
                        label = { Text("Cantidad") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono / WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp)
                )
                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = { ubicacion = it },
                    label = { Text("Ubicación en Google Maps") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        val ctx = LocalContext.current
                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/"))
                            ctx.startActivity(intent)
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Abrir mapa",
                                tint = AgroFlowGreen
                            )
                        }
                    }
                )
                val launcher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri: Uri? ->
                    imageUri = uri
                }

                ImagePreviewBox(
                    model = imageUri,
                    onClick = { launcher.launch("image/*") }
                )

                LiquidGlassButton(
                    text = if (imageUri != null) "Cambiar Foto" else "Seleccionar Foto",
                    icon = Icons.Rounded.PhotoCamera,
                    containerColor = AgroFlowGreen,
                    modifier = Modifier.fillMaxWidth(),
                    height = 46.dp,
                    onClick = { launcher.launch("image/*") }
                )
            }
        },
        confirmButton = {
            LiquidGlassButton(
                text = "Publicar",
                height = 44.dp,
                onClick = {
                    val p = precio.toDoubleOrNull() ?: 0.0
                    val c = cantidad.toDoubleOrNull() ?: 0.0
                    if (titulo.isNotBlank() && p > 0 && c > 0) {
                        val fullDesc = buildPublicacionDescription(desc, telefono, ubicacion)
                        onCreate(
                            CreatePublicacionRequest(
                                fincaId = fincaId,
                                tituloProducto = titulo.trim(),
                                descripcion = fullDesc,
                                precio = p,
                                cantidadDisponible = c,
                                imagenUrl = null
                            ),
                            imageUri
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = AppleTextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPublicacionDialog(
    publicacion: Publicacion,
    fincaId: String,
    onDismiss: () -> Unit,
    onEdit: (CreatePublicacionRequest, Uri?) -> Unit
) {
    val initialMeta = remember(publicacion.descripcion) {
        parsePublicacionDescription(publicacion.descripcion)
    }

    var titulo by remember { mutableStateOf(publicacion.tituloProducto) }
    var desc by remember { mutableStateOf(initialMeta.cleanDescription) }
    var precio by remember { mutableStateOf(publicacion.precio.toString()) }
    var cantidad by remember { mutableStateOf(publicacion.cantidadDisponible.toString()) }
    var telefono by remember { mutableStateOf(initialMeta.phone.orEmpty()) }
    var ubicacion by remember { mutableStateOf(initialMeta.location.orEmpty()) }
    var selectedImagePath by remember { mutableStateOf<String?>(publicacion.imagenUrl) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val textFieldColors = liquidGlassOutlinedFieldColors()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            selectedImagePath = uri.toString()
        }
    }

    AlertDialog(
        shape = RoundedCornerShape(28.dp),
        containerColor = AgroFlowBackground,
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Editar Publicación",
                color = AgroFlowDeepGreen,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título del producto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp)
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio (\$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it },
                        label = { Text("Cantidad") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono / WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp)
                )
                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = { ubicacion = it },
                    label = { Text("Ubicación") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        val ctx = LocalContext.current
                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/"))
                            ctx.startActivity(intent)
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Abrir mapa",
                                tint = AgroFlowGreen
                            )
                        }
                    }
                )

                ImagePreviewBox(
                    model = imageUri ?: resolveImageUrl(selectedImagePath),
                    onClick = { imagePickerLauncher.launch("image/*") }
                )

                LiquidGlassButton(
                    text = "Cambiar Foto",
                    icon = Icons.Rounded.PhotoCamera,
                    containerColor = AgroFlowGreen,
                    modifier = Modifier.fillMaxWidth(),
                    height = 46.dp,
                    onClick = { imagePickerLauncher.launch("image/*") }
                )
            }
        },
        confirmButton = {
            LiquidGlassButton(
                text = "Guardar",
                height = 44.dp,
                onClick = {
                    val p = precio.toDoubleOrNull() ?: 0.0
                    val c = cantidad.toDoubleOrNull() ?: 0.0
                    if (titulo.isNotBlank() && p > 0 && c > 0) {
                        val finalDesc = buildPublicacionDescription(desc, telefono, ubicacion)
                        onEdit(
                            CreatePublicacionRequest(
                                fincaId = fincaId,
                                tituloProducto = titulo.trim(),
                                descripcion = finalDesc,
                                precio = p,
                                cantidadDisponible = c,
                                imagenUrl = if (imageUri == null) selectedImagePath else null
                            ),
                            imageUri
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = AppleTextSecondary)
            }
        }
    )
}
