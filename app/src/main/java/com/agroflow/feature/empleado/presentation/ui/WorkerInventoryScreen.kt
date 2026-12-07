package com.agroflow.feature.empleado.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowForestGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowLeafGreen
import com.agroflow.core.theme.AgroFlowMintBorder
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassEmptyState
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.LiquidGlassSectionHeader
import com.agroflow.core.ui.liquidGlassOutlinedFieldColors
import com.agroflow.feature.empleado.presentation.EmpleadoViewModel
import com.agroflow.feature.inventory.data.InventoryItem

@Composable
fun WorkerInventoryScreen(viewModel: EmpleadoViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<InventoryItem?>(null) }
    var inputAmount by remember { mutableStateOf("") }

    val items = viewModel.insumos

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            LiquidGlassSectionHeader(
                title = "Inventario de Insumos",
                subtitle = "${items.size} insumos disponibles"
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (items.isEmpty()) {
                LiquidGlassEmptyState(
                    icon = Icons.Rounded.Inventory2,
                    title = "Sin insumos disponibles",
                    subtitle = "Los insumos registrados en tu finca aparecerán aquí."
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items, key = { it.id ?: it.nombreItem }) { item ->
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 22.dp,
                            borderColor = AgroFlowMintBorder.copy(alpha = 0.45f),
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
                                    size = 54.dp,
                                    iconSize = 26.dp,
                                    shape = CircleShape
                                )

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = item.nombreItem,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AgroFlowForestGreen,
                                    textAlign = TextAlign.Center,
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
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AgroFlowDeepGreen
                                )

                                Spacer(Modifier.height(14.dp))

                                LiquidGlassButton(
                                    text = "Usar",
                                    onClick = {
                                        selectedItem = item
                                        inputAmount = ""
                                        showDialog = true
                                    },
                                    containerColor = AgroFlowLeafGreen,
                                    modifier = Modifier.fillMaxWidth(),
                                    height = 42.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog && selectedItem != null) {
        val current = selectedItem!!
        AlertDialog(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White.copy(alpha = 0.96f),
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    text = "Usar Insumo",
                    fontWeight = FontWeight.Bold,
                    color = AgroFlowDeepGreen
                )
            },
            text = {
                Column {
                    Text("¿Cuánto deseas descontar del inventario de ${current.nombreItem}?")
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = inputAmount,
                        onValueChange = { inputAmount = it },
                        label = { Text("Cantidad (${current.unidadMedida})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        colors = liquidGlassOutlinedFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                LiquidGlassButton(
                    text = "Confirmar Uso",
                    onClick = {
                        val amount = inputAmount.toDoubleOrNull() ?: 0.0
                        if (amount > 0 && amount <= current.cantidad) {
                            viewModel.updateInsumoStock(current.id!!, amount) {
                                viewModel.loadTasks()
                            }
                        }
                        showDialog = false
                    },
                    containerColor = AgroFlowGreen,
                    height = 44.dp
                )
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar", color = AppleTextSecondary)
                }
            }
        )
    }
}
