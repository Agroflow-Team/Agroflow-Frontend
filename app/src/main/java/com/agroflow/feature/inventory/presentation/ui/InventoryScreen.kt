package com.agroflow.feature.inventory.presentation.ui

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agroflow.core.session.SessionManager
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
import com.agroflow.core.ui.LiquidGlassEmptyState
import com.agroflow.core.ui.LiquidGlassFab
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.LiquidGlassSectionHeader
import com.agroflow.core.ui.liquidGlassOutlinedFieldColors
import com.agroflow.feature.inventory.data.CreateInventoryItemRequest
import com.agroflow.feature.inventory.data.InventoryItem
import com.agroflow.feature.inventory.data.TipoItemEnum
import com.agroflow.feature.inventory.data.UpdateInventoryItemRequest
import com.agroflow.feature.inventory.presentation.InventoryUiState
import com.agroflow.feature.inventory.presentation.InventoryViewModel
import com.agroflow.feature.personnel.presentation.PersonnelViewModel

@Composable
fun InventoryScreen(
    personnelViewModel: PersonnelViewModel,
    inventoryViewModel: InventoryViewModel = viewModel()
) {
    val finca = personnelViewModel.selectedFinca
    val isTrabajador = SessionManager.roleId?.equals(SessionManager.ROLE_TRABAJADOR, ignoreCase = true) == true

    LaunchedEffect(finca) {
        if (finca != null) {
            inventoryViewModel.loadInventory(finca.id)
        }
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<InventoryItem?>(null) }
    var itemToDelete by remember { mutableStateOf<InventoryItem?>(null) }

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Scaffold(
            floatingActionButton = {
                if (finca != null && !isTrabajador) {
                    LiquidGlassFab(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Añadir",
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
                if (finca == null) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Agriculture,
                        title = "Selecciona una finca",
                        subtitle = "Por favor, selecciona una finca en la pestaña Fincas/Personal para ver su inventario."
                    )
                    return@Column
                }

                LiquidGlassSectionHeader(
                    title = "Inventario de ${finca.nombre}",
                    subtitle = "${inventoryViewModel.items.size} ítems registrados"
                )

                Spacer(Modifier.height(16.dp))

                if (inventoryViewModel.uiState is InventoryUiState.Loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AgroFlowLeafGreen)
                    }
                }

                if (inventoryViewModel.uiState is InventoryUiState.Error) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = (inventoryViewModel.uiState as InventoryUiState.Error).message,
                            color = AppleRed,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        LiquidGlassButton(
                            text = "Reintentar",
                            onClick = { inventoryViewModel.loadInventory(finca.id) },
                            containerColor = AgroFlowLeafGreen,
                            height = 42.dp
                        )
                    }
                }

                if (inventoryViewModel.items.isEmpty() && inventoryViewModel.uiState !is InventoryUiState.Loading) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Inventory2,
                        title = "Inventario vacío",
                        subtitle = "Agrega insumos o productos con el botón + para llevar control de tu finca."
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 84.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(inventoryViewModel.items, key = { it.id ?: it.nombreItem }) { item ->
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 22.dp,
                                borderColor = AgroFlowMintBorder.copy(alpha = 0.45f),
                                onClick = if (!isTrabajador) { { itemToEdit = item } } else null,
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LiquidGlassIconBadge(
                                        icon = Icons.Rounded.Eco,
                                        contentDescription = null,
                                        tint = AgroFlowLeafGreen,
                                        size = 52.dp,
                                        iconSize = 26.dp,
                                        shape = CircleShape
                                    )

                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        text = item.nombreItem,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AgroFlowForestGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.tipo.name.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AppleTextSecondary
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = "${item.cantidad} ${item.unidadMedida}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AgroFlowDeepGreen
                                    )

                                    Spacer(Modifier.height(12.dp))

                                    if (isTrabajador) {
                                        LiquidGlassButton(
                                            text = "Usar",
                                            onClick = { /* Acción de Usar */ },
                                            containerColor = AgroFlowLeafGreen,
                                            modifier = Modifier.fillMaxWidth(),
                                            height = 40.dp
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            IconButton(
                                                onClick = { itemToEdit = item },
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(AgroFlowMintSoft)
                                                    .border(1.dp, AgroFlowLeafGreen.copy(alpha = 0.22f), CircleShape)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Editar",
                                                    tint = AgroFlowLeafGreen,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { itemToDelete = item },
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(AppleRed.copy(alpha = 0.10f))
                                                    .border(1.dp, AppleRed.copy(alpha = 0.24f), CircleShape)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Delete,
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
    }

    val outlinedTextFieldColors = liquidGlassOutlinedFieldColors()

    if (showCreateDialog && finca != null) {
        var nombre by remember { mutableStateOf("") }
        var cantidad by remember { mutableStateOf("0") }
        var unidad by remember { mutableStateOf("Unidad") }

        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    text = "Añadir Ítem",
                    color = AgroFlowDeepGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del ítem") },
                        singleLine = true,
                        colors = outlinedTextFieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it },
                        label = { Text("Cantidad") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = outlinedTextFieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = unidad,
                        onValueChange = { unidad = it },
                        label = { Text("Unidad de medida (ej. kg, litros)") },
                        singleLine = true,
                        colors = outlinedTextFieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Guardar",
                    onClick = {
                        val trabajadorId = personnelViewModel.trabajadores.firstOrNull()?.id
                            ?: "00000000-0000-0000-0000-000000000000"

                        val request = CreateInventoryItemRequest(
                            fincaId = finca.id,
                            registradoPorTrabajadorId = trabajadorId,
                            nombreItem = nombre,
                            tipo = TipoItemEnum.INSUMO,
                            cantidad = cantidad.toDoubleOrNull() ?: 0.0,
                            unidadMedida = unidad,
                            costoUnitario = 0.0
                        )
                        inventoryViewModel.addItem(request) {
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

    if (itemToEdit != null && finca != null) {
        var nombre by remember { mutableStateOf(itemToEdit!!.nombreItem) }
        var cantidad by remember { mutableStateOf(itemToEdit!!.cantidad.toString()) }
        var unidad by remember { mutableStateOf(itemToEdit!!.unidadMedida) }

        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { itemToEdit = null },
            title = {
                Text(
                    text = "Editar Ítem",
                    color = AgroFlowDeepGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del ítem") },
                        singleLine = true,
                        colors = outlinedTextFieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it },
                        label = { Text("Cantidad") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = outlinedTextFieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = unidad,
                        onValueChange = { unidad = it },
                        label = { Text("Unidad de medida") },
                        singleLine = true,
                        colors = outlinedTextFieldColors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Actualizar",
                    onClick = {
                        val request = UpdateInventoryItemRequest(
                            nombreItem = nombre,
                            cantidad = cantidad.toDoubleOrNull() ?: 0.0,
                            unidadMedida = unidad
                        )
                        itemToEdit?.id?.let { itemId ->
                            inventoryViewModel.editItem(finca.id, itemId, request) {
                                itemToEdit = null
                            }
                        }
                    },
                    containerColor = AgroFlowLeafGreen,
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { itemToEdit = null }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            }
        )
    }

    if (itemToDelete != null && finca != null) {
        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { itemToDelete = null },
            title = {
                Text(
                    text = "Eliminar Ítem",
                    color = AgroFlowDeepGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de eliminar '${itemToDelete!!.nombreItem}' del inventario?",
                    color = AppleTextSecondary
                )
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Eliminar",
                    onClick = {
                        itemToDelete?.id?.let { itemId ->
                            inventoryViewModel.deleteItem(finca.id, itemId) {
                                itemToDelete = null
                            }
                        }
                    },
                    containerColor = AppleRed,
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            }
        )
    }
}
