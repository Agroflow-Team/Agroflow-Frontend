package com.agroflow.feature.finance.presentation.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.agroflow.core.theme.AppleGreen as CoreAppleGreen
import com.agroflow.core.theme.AppleRed as CoreAppleRed
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassChip
import com.agroflow.core.ui.LiquidGlassEmptyState
import com.agroflow.core.ui.LiquidGlassFab
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.LiquidGlassSectionHeader
import com.agroflow.core.ui.formatCurrencyCOP
import com.agroflow.core.ui.liquidGlassTextFieldColors
import com.agroflow.core.ui.shimmerEffect
import com.agroflow.feature.finance.data.Transaccion
import com.agroflow.feature.finance.presentation.FinanceUiState
import com.agroflow.feature.finance.presentation.FinanceViewModel
import com.agroflow.feature.personnel.presentation.PersonnelViewModel
import java.time.LocalDate

val AppleGreen = CoreAppleGreen
val AppleRed = CoreAppleRed

private val FINANCE_PERIODS = listOf("Día", "Semana", "Mes")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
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
    var selectedPeriod by remember { mutableIntStateOf(0) } // 0: Día, 1: Semana, 2: Mes

    val balance = financeViewModel.balance
    val filteredData = remember(balance, selectedPeriod) {
        val transactions = balance?.transacciones.orEmpty()
        val today = LocalDate.now()
        val filtered = when (selectedPeriod) {
            0 -> transactions.filter { it.fechaTransaccion.take(10) == today.toString() }
            1 -> transactions.filter {
                val txDate = runCatching { LocalDate.parse(it.fechaTransaccion.take(10)) }.getOrNull()
                txDate != null && (txDate.isAfter(today.minusWeeks(1)) || txDate.isEqual(today.minusWeeks(1)))
            }
            else -> transactions.filter {
                val txDate = runCatching { LocalDate.parse(it.fechaTransaccion.take(10)) }.getOrNull()
                txDate != null && (txDate.isAfter(today.minusMonths(1)) || txDate.isEqual(today.minusMonths(1)))
            }
        }
        val ingresos = filtered.filter { it.tipoMovimiento == "INGRESO" }.sumOf { it.montoTotal }
        val egresos = filtered.filter { it.tipoMovimiento == "EGRESO" }.sumOf { it.montoTotal }
        Triple(filtered, ingresos, egresos)
    }

    val filteredTransactions = filteredData.first
    val totalIngresos = filteredData.second
    val totalEgresos = filteredData.third
    val balanceTotal = totalIngresos - totalEgresos
    val reversedTransactions = remember(filteredTransactions) { filteredTransactions.asReversed() }
    val context = LocalContext.current

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Scaffold(
            floatingActionButton = {
                if (finca != null) {
                    LiquidGlassFab(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Nueva Transacción",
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
                        subtitle = "Por favor, selecciona una finca en la pestaña Fincas para consultar sus finanzas."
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
                        title = "Finanzas de ${finca.nombre}",
                        subtitle = "Resumen de ingresos, egresos y flujo"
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
                    item(key = "periods") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FINANCE_PERIODS.forEachIndexed { index, label ->
                                LiquidGlassChip(
                                    label = label,
                                    selected = selectedPeriod == index,
                                    onClick = { selectedPeriod = index }
                                )
                            }
                        }
                    }

                    item(key = "metrics") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricCard(
                                    title = "Ingresos",
                                    amount = totalIngresos,
                                    color = AgroFlowDeepGreen,
                                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricCard(
                                    title = "Egresos",
                                    amount = totalEgresos,
                                    color = AppleRed,
                                    icon = Icons.AutoMirrored.Rounded.TrendingDown,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            MetricCard(
                                title = "Balance Total",
                                amount = balanceTotal,
                                color = if (balanceTotal >= 0) AgroFlowDeepGreen else AppleRed,
                                icon = Icons.Rounded.AccountBalanceWallet,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    item(key = "export_actions") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                onClick = { financeViewModel.exportReport(finca.id, context) },
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.82f),
                                border = BorderStroke(1.dp, AgroFlowGreen.copy(alpha = 0.2f)),
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TableChart,
                                        contentDescription = null,
                                        tint = AgroFlowGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Excel", color = AppleDarkGrey, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Surface(
                                onClick = { financeViewModel.exportReport(finca.id, context) },
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.82f),
                                border = BorderStroke(1.dp, AgroFlowGreen.copy(alpha = 0.2f)),
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PictureAsPdf,
                                        contentDescription = null,
                                        tint = AppleRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("PDF", color = AppleDarkGrey, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    if (filteredTransactions.isNotEmpty()) {
                        item(key = "trend_chart") {
                            FinanceLineChart(filteredTransactions)
                        }
                    }

                    item(key = "history_header") {
                        Column {
                            Text(
                                text = "Historial (Ingresos y Egresos)",
                                style = MaterialTheme.typography.titleMedium,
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
                                Text("Concepto", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), color = AgroFlowDeepGreen, style = MaterialTheme.typography.labelLarge)
                                Text("Fecha", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f), color = AgroFlowDeepGreen, style = MaterialTheme.typography.labelLarge)
                                Text("Monto", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f), color = AgroFlowDeepGreen, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    if (reversedTransactions.isEmpty()) {
                        item(key = "empty_tx") {
                            Surface(
                                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                                color = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No hay movimientos en este período.",
                                    color = AppleTextSecondary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = reversedTransactions,
                            key = { idx, tx -> "${tx.fechaTransaccion}_${tx.categoria}_${tx.montoTotal}_$idx" }
                        ) { index, tx ->
                            val isIngreso = tx.tipoMovimiento == "INGRESO"
                            val isLast = index == reversedTransactions.lastIndex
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
                                        text = tx.categoria,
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
                                        text = "${if (isIngreso) "+" else "-"} ${formatCurrency(tx.montoTotal)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isIngreso) AppleGreen else AppleRed,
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
                var tipo by remember { mutableStateOf("INGRESO") }
                var categoria by remember { mutableStateOf("") }
                var monto by remember { mutableStateOf("") }
                val fieldColors = liquidGlassTextFieldColors(containerColor = AgroFlowBackground.copy(alpha = 0.82f))

                AlertDialog(
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color.White.copy(alpha = 0.96f),
                    onDismissRequest = { showCreateDialog = false },
                    title = {
                        Text(
                            "Nueva Transacción",
                            fontWeight = FontWeight.Bold,
                            color = AgroFlowDeepGreen
                        )
                    },
                    text = {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LiquidGlassChip(
                                    label = "Ingreso",
                                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                    selected = tipo == "INGRESO",
                                    selectedColor = AgroFlowGreen,
                                    onClick = { tipo = "INGRESO" },
                                    modifier = Modifier.weight(1f)
                                )
                                LiquidGlassChip(
                                    label = "Egreso",
                                    icon = Icons.AutoMirrored.Rounded.TrendingDown,
                                    selected = tipo == "EGRESO",
                                    selectedColor = AppleRed,
                                    onClick = { tipo = "EGRESO" },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            TextField(
                                value = categoria,
                                onValueChange = { categoria = it },
                                placeholder = { Text("Categoría (ej. Venta, Salario)") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            TextField(
                                value = monto,
                                onValueChange = { monto = it },
                                placeholder = { Text("Monto") },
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
                            text = "Guardar",
                            onClick = {
                                val amount = monto.toDoubleOrNull() ?: 0.0
                                financeViewModel.registrarTransaccion(finca.id, tipo, categoria, amount) {
                                    showCreateDialog = false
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

@Composable
fun MetricCard(
    title: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                LiquidGlassIconBadge(
                    icon = icon,
                    contentDescription = null,
                    tint = color,
                    size = 32.dp,
                    iconSize = 17.dp,
                    shape = RoundedCornerShape(10.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = AppleDarkGrey,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = formatCurrency(amount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

fun formatCurrency(amount: Double): String = formatCurrencyCOP(amount)

@Composable
fun FinanceLineChart(transactions: List<Transaccion>) {
    if (transactions.isEmpty()) return

    val chartData = remember(transactions) {
        val sorted = transactions.sortedBy { it.fechaTransaccion }
        var runningBalance = 0.0
        val points = ArrayList<Double>(sorted.size)
        for (t in sorted) {
            if (t.tipoMovimiento == "INGRESO") runningBalance += t.montoTotal
            else runningBalance -= t.montoTotal
            points.add(runningBalance)
        }
        val maxVal = points.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
        val minVal = points.minOrNull()?.coerceAtMost(0.0) ?: 0.0
        val range = (maxVal - minVal).coerceAtLeast(1.0)
        Triple(points, minVal, range)
    }

    val points = chartData.first
    val minVal = chartData.second
    val range = chartData.third

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiquidGlassIconBadge(
                icon = Icons.AutoMirrored.Rounded.ShowChart,
                contentDescription = null,
                tint = AgroFlowGreen,
                size = 34.dp,
                iconSize = 18.dp,
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Tendencia de Balance",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = AppleDarkGrey
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val width = size.width
                    val height = size.height
                    val stepX = if (points.size > 1) width / (points.size - 1) else width
                    val linePath = Path()
                    val fillPath = Path()
                    val coords = ArrayList<Pair<Offset, Boolean>>(points.size)

                    points.forEachIndexed { index, value ->
                        val x = index * stepX
                        val y = height - (((value - minVal) / range) * height).toFloat()
                        val offset = Offset(x, y)
                        coords.add(offset to (value >= 0))
                        if (index == 0) {
                            linePath.moveTo(x, y)
                            fillPath.moveTo(x, height)
                            fillPath.lineTo(x, y)
                        } else {
                            linePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }
                    if (coords.isNotEmpty()) {
                        fillPath.lineTo(coords.last().first.x, height)
                        fillPath.close()
                    }

                    val fillBrush = Brush.verticalGradient(
                        colors = listOf(AgroFlowGreen.copy(alpha = 0.22f), Color.Transparent)
                    )
                    val stroke = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val dotRadius = 4.5.dp.toPx()

                    onDrawBehind {
                        drawPath(path = fillPath, brush = fillBrush)
                        drawPath(path = linePath, color = AgroFlowGreen, style = stroke)
                        for ((center, isPositive) in coords) {
                            drawCircle(color = Color.White, radius = dotRadius + 1.5.dp.toPx(), center = center)
                            drawCircle(
                                color = if (isPositive) CoreAppleGreen else CoreAppleRed,
                                radius = dotRadius,
                                center = center
                            )
                        }
                    }
                }
        )
    }
}
