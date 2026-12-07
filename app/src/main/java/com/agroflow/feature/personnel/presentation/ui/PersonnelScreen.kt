package com.agroflow.feature.personnel.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowForestGreen
import com.agroflow.core.theme.AgroFlowLeafGreen
import com.agroflow.core.theme.AgroFlowMintBorder
import com.agroflow.core.theme.AgroFlowMintSoft
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassFab
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.LiquidGlassSectionHeader
import com.agroflow.core.ui.liquidGlassOutlinedFieldColors
import com.agroflow.feature.personnel.data.Trabajador
import com.agroflow.feature.personnel.presentation.PersonnelUiState
import com.agroflow.feature.personnel.presentation.PersonnelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonnelScreen(viewModel: PersonnelViewModel) {
    LaunchedEffect(Unit) {
        viewModel.loadFincas()
    }

    var showCreateFincaDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var trabajadorToEdit by remember { mutableStateOf<Trabajador?>(null) }
    var trabajadorToDelete by remember { mutableStateOf<Trabajador?>(null) }

    val outlinedTextFieldColors = liquidGlassOutlinedFieldColors()

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Scaffold(
            floatingActionButton = {
                if (viewModel.selectedFinca != null) {
                    LiquidGlassFab(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Añadir Trabajador",
                        onClick = { showCreateDialog = true },
                        containerColor = AgroFlowLeafGreen
                    )
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                LiquidGlassSectionHeader(
                    title = "Fincas y Trabajadores",
                    subtitle = viewModel.selectedFinca?.nombre ?: "Administración de personal",
                    trailing = {
                        LiquidGlassButton(
                            text = "Finca",
                            icon = Icons.Rounded.Add,
                            onClick = { showCreateFincaDialog = true },
                            containerColor = AgroFlowLeafGreen,
                            height = 40.dp
                        )
                    }
                )
                Spacer(Modifier.height(16.dp))

                if (viewModel.uiState is PersonnelUiState.Loading) {
                    CircularProgressIndicator(
                        color = AgroFlowLeafGreen,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(12.dp))
                }

                if (viewModel.uiState is PersonnelUiState.Error) {
                    Text(
                        text = (viewModel.uiState as PersonnelUiState.Error).message,
                        color = AppleRed,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                var expanded by remember { mutableStateOf(false) }

                LaunchedEffect(viewModel.fincas) {
                    if (viewModel.fincas.isNotEmpty() && viewModel.selectedFinca == null) {
                        val initialFinca = viewModel.fincas.first()
                        viewModel.selectedFinca = initialFinca
                        viewModel.loadTrabajadores(initialFinca.id)
                    }
                }

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = "Selecciona una Finca",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AgroFlowForestGreen
                    )
                    Spacer(Modifier.height(8.dp))

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = viewModel.selectedFinca?.nombre ?: "Selecciona Finca",
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = { Icon(Icons.Rounded.Agriculture, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            colors = outlinedTextFieldColors,
                            shape = RoundedCornerShape(16.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            containerColor = Color.White.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            viewModel.fincas.forEach { finca ->
                                DropdownMenuItem(
                                    text = { Text(finca.nombre, color = AgroFlowForestGreen) },
                                    onClick = {
                                        viewModel.selectedFinca = finca
                                        viewModel.selectedTrabajador = null
                                        viewModel.loadTrabajadores(finca.id)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (viewModel.selectedFinca != null) {
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Trabajadores (${viewModel.trabajadores.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AgroFlowDeepGreen
                    )
                    Spacer(Modifier.height(10.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 84.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(viewModel.trabajadores, key = { it.id }) { trabajador ->
                            val isSelected = viewModel.selectedTrabajador?.id == trabajador.id
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 22.dp,
                                borderColor = if (isSelected) AgroFlowLeafGreen else AgroFlowMintBorder.copy(alpha = 0.45f),
                                onClick = {
                                    viewModel.selectedTrabajador = trabajador
                                    trabajadorToEdit = trabajador
                                    showEditDialog = true
                                },
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LiquidGlassIconBadge(
                                        icon = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = AgroFlowLeafGreen,
                                        size = 56.dp,
                                        iconSize = 28.dp,
                                        shape = CircleShape
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = trabajador.nombreCompleto.split(" ").firstOrNull() ?: trabajador.nombreCompleto,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AgroFlowForestGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = trabajador.documento,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AppleTextSecondary
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        IconButton(
                                            onClick = {
                                                trabajadorToEdit = trabajador
                                                showEditDialog = true
                                            },
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(AgroFlowMintSoft)
                                                .border(1.dp, AgroFlowLeafGreen.copy(alpha = 0.22f), CircleShape)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Edit,
                                                contentDescription = "Editar",
                                                tint = AgroFlowLeafGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                trabajadorToDelete = trabajador
                                                showDeleteDialog = true
                                            },
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(AppleRed.copy(alpha = 0.10f))
                                                .border(1.dp, AppleRed.copy(alpha = 0.24f), CircleShape)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Delete,
                                                contentDescription = "Eliminar",
                                                tint = AppleRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateFincaDialog) {
        var nombreFinca by remember { mutableStateOf("") }

        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { showCreateFincaDialog = false },
            title = {
                Text(
                    "Registrar Nueva Finca",
                    color = AgroFlowForestGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = nombreFinca,
                    onValueChange = { nombreFinca = it },
                    label = { Text("Nombre de la finca (ej. Villa Verde)") },
                    singleLine = true,
                    colors = outlinedTextFieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Registrar",
                    onClick = {
                        if (nombreFinca.isNotBlank()) {
                            viewModel.createFinca(nombreFinca.trim())
                            showCreateFincaDialog = false
                        }
                    },
                    containerColor = AgroFlowLeafGreen,
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateFincaDialog = false }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            }
        )
    }

    if (showCreateDialog) {
        var nombre by remember { mutableStateOf("") }
        var documento by remember { mutableStateOf("") }
        var correo by remember { mutableStateOf("") }
        var clave by remember { mutableStateOf("") }
        var tarifaHora by remember { mutableStateOf("") }

        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    "Nuevo Trabajador",
                    color = AgroFlowForestGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre Completo") }, singleLine = true, colors = outlinedTextFieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = documento, onValueChange = { documento = it }, label = { Text("Documento") }, singleLine = true, colors = outlinedTextFieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo") }, singleLine = true, colors = outlinedTextFieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = clave, onValueChange = { clave = it }, label = { Text("Contraseña") }, singleLine = true, colors = outlinedTextFieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tarifaHora, onValueChange = { tarifaHora = it }, label = { Text("Tarifa / Hora (ej. 10000)") }, singleLine = true, colors = outlinedTextFieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Crear",
                    onClick = {
                        if (nombre.isNotBlank() && correo.isNotBlank() && clave.isNotBlank()) {
                            viewModel.createTrabajador(
                                viewModel.selectedFinca!!.id,
                                nombre,
                                documento,
                                tarifaHora.toDoubleOrNull() ?: 0.0,
                                correo,
                                clave
                            )
                            showCreateDialog = false
                        }
                    },
                    containerColor = AgroFlowLeafGreen,
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            }
        )
    }

    if (showEditDialog && trabajadorToEdit != null) {
        var nombre by remember { mutableStateOf(trabajadorToEdit!!.nombreCompleto) }
        var documento by remember { mutableStateOf(trabajadorToEdit!!.documento) }
        var tarifaHora by remember { mutableStateOf(trabajadorToEdit!!.tarifaHora.toString()) }

        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { showEditDialog = false },
            title = {
                Text(
                    "Editar Trabajador",
                    color = AgroFlowForestGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre Completo") }, singleLine = true, colors = outlinedTextFieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = documento, onValueChange = { documento = it }, label = { Text("Documento") }, singleLine = true, colors = outlinedTextFieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tarifaHora, onValueChange = { tarifaHora = it }, label = { Text("Tarifa / Hora") }, singleLine = true, colors = outlinedTextFieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Guardar",
                    onClick = {
                        viewModel.updateTrabajador(
                            trabajadorToEdit!!.id,
                            nombre,
                            documento,
                            tarifaHora.toDoubleOrNull() ?: 0.0
                        )
                        showEditDialog = false
                    },
                    containerColor = AgroFlowLeafGreen,
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            }
        )
    }

    if (showDeleteDialog && trabajadorToDelete != null) {
        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    "Eliminar Trabajador",
                    color = AgroFlowForestGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("¿Eliminar a ${trabajadorToDelete!!.nombreCompleto}?", color = AppleTextSecondary)
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Eliminar",
                    onClick = {
                        viewModel.deleteTrabajador(trabajadorToDelete!!.id)
                        showDeleteDialog = false
                    },
                    containerColor = AppleRed,
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            }
        )
    }
}
