package com.agroflow.feature.sales.presentation.ui

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agroflow.core.theme.AgroFlowBackground
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowMintHeader
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleGreen
import com.agroflow.core.theme.AppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassAccentCard
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassEmptyState
import com.agroflow.core.ui.LiquidGlassFab
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.LiquidGlassSectionHeader
import com.agroflow.core.ui.formatCurrencyCOP
import com.agroflow.core.ui.liquidGlassTextFieldColors
import com.agroflow.core.ui.shimmerEffect
import com.agroflow.feature.finance.presentation.FinanceUiState
import com.agroflow.feature.finance.presentation.FinanceViewModel
import com.agroflow.feature.personnel.presentation.PersonnelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    personnelViewModel: PersonnelViewModel,
    financeViewModel: FinanceViewModel = viewModel()
) {
    val finca = personnelViewModel.selectedFinca

    LaunchedEffect(finca) {
        if (finca != null) {
            financeViewModel.loadBalance(finca.id)
        }
    }

    var showCreateDialog by remember { mutableStateOf(false) }

    val balance = financeViewModel.balance
    val salesSummary = remember(balance) {
        val sales = balance?.transacciones.orEmpty().filter {
            it.tipoMovimiento == "INGRESO" && it.categoria.startsWith("Venta: ", ignoreCase = true)
        }
        sales.asReversed() to sales.sumOf { it.montoTotal }
    }
    val salesTransactions = salesSummary.first
    val totalSales = salesSummary.second

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Scaffold(
            floatingActionButton = {
                if (finca != null) {
                    LiquidGlassFab(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Registrar Venta",
                        onClick = { showCreateDialog = true },
                        containerColor = AgroFlowGreen
                    )
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            if (finca == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Agriculture,
                        title = "Selecciona una finca",
                        subtitle = "Selecciona una finca en la pestaña Fincas para registrar y consultar tus ventas."
                    )
                }
                return@Scaffold
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header") {
                    LiquidGlassSectionHeader(
                        title = "Registro de Ventas",
                        subtitle = "Finca: ${finca.nombre}"
                    )
                }

                if (financeViewModel.uiState is FinanceUiState.Loading) {
                    item(key = "loading") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .shimmerEffect(cornerRadius = 22.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .shimmerEffect(cornerRadius = 22.dp)
                            )
                        }
                    }
                }

                if (financeViewModel.uiState is FinanceUiState.Error) {
                    item(key = "error") {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = (financeViewModel.uiState as FinanceUiState.Error).message,
                                color = AppleRed,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(10.dp))
                            LiquidGlassButton(
                                text = "Reintentar",
                                onClick = { financeViewModel.loadBalance(finca.id) },
                                height = 42.dp
                            )
                        }
                    }
                }

                if (balance != null) {
                    item(key = "total_sales") {
                        LiquidGlassAccentCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = AgroFlowGreen,
                            secondaryColor = AgroFlowDeepGreen
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Total Ventas",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = formatCurrencyCOP(totalSales),
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                LiquidGlassIconBadge(
                                    icon = Icons.Rounded.PointOfSale,
                                    contentDescription = null,
                                    tint = Color.White,
                                    containerColor = Color.White.copy(alpha = 0.20f),
                                    size = 52.dp,
                                    iconSize = 26.dp
                                )
                            }
                        }
                    }

                    item(key = "history_header") {
                        Column {
                            Text(
                                text = "Historial de Ventas",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = AppleDarkGrey
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                                    .background(AgroFlowMintHeader.copy(alpha = 0.72f))
                                    .border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.75f),
                                        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Categoría / Producto", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), color = AgroFlowDeepGreen, style = MaterialTheme.typography.labelLarge)
                                Text("Fecha", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f), color = AgroFlowDeepGreen, style = MaterialTheme.typography.labelLarge)
                                Text("Monto", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f), color = AgroFlowDeepGreen, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    if (salesTransactions.isEmpty()) {
                        item(key = "empty_sales") {
                            Surface(
                                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                                color = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Aún no has registrado ventas en esta finca.",
                                    color = AppleTextSecondary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = salesTransactions,
                            key = { idx, tx -> "${tx.fechaTransaccion}_${tx.categoria}_${tx.montoTotal}_$idx" }
                        ) { index, tx ->
                            val isLast = index == salesTransactions.lastIndex
                            val rowShape = if (isLast) {
                                RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)
                            } else {
                                RoundedCornerShape(0.dp)
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(Color.White.copy(alpha = 0.80f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tx.categoria.removePrefix("Venta: ").removePrefix("venta: ").trim(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AppleDarkGrey,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = tx.fechaTransaccion.take(10),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AppleTextSecondary,
                                        modifier = Modifier.weight(0.7f)
                                    )
                                    Text(
                                        text = "+ ${formatCurrencyCOP(tx.montoTotal)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AppleGreen,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                }
                                if (!isLast) {
                                    HorizontalDivider(color = AgroFlowGreen.copy(alpha = 0.10f))
                                }
                            }
                        }
                    }
                }
            }

            if (showCreateDialog) {
                var productName by remember { mutableStateOf("") }
                var quantity by remember { mutableStateOf("") }
                var amount by remember { mutableStateOf("") }
                val context = LocalContext.current
                val fieldColors = liquidGlassTextFieldColors(containerColor = AgroFlowBackground.copy(alpha = 0.82f))

                AlertDialog(
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color.White.copy(alpha = 0.96f),
                    onDismissRequest = { showCreateDialog = false },
                    title = {
                        Text(
                            "Nueva Venta",
                            fontWeight = FontWeight.Bold,
                            color = AgroFlowDeepGreen
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TextField(
                                value = productName,
                                onValueChange = { productName = it },
                                placeholder = { Text("Producto (ej. Aguacate Hass)") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            TextField(
                                value = quantity,
                                onValueChange = { quantity = it },
                                placeholder = { Text("Cantidad (ej. 100 kg)") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            TextField(
                                value = amount,
                                onValueChange = { amount = it },
                                placeholder = { Text("Monto Total") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        LiquidGlassButton(
                            text = "Guardar Venta",
                            onClick = {
                                val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                                val categorySuffix = if (quantity.isNotBlank()) "$productName ($quantity)" else productName
                                val finalCategoria = "Venta: $categorySuffix"
                                financeViewModel.registrarTransaccion(finca.id, "INGRESO", finalCategoria, parsedAmount) {
                                    showCreateDialog = false
                                    Toast.makeText(context, "Venta guardada con éxito", Toast.LENGTH_SHORT).show()
                                }
                            },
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
        }
    }
}
