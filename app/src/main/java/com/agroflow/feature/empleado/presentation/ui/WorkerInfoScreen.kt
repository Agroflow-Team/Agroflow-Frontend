package com.agroflow.feature.empleado.presentation.ui

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AppleDarkGrey
import com.agroflow.core.theme.AppleTextSecondary
import com.agroflow.core.ui.BackdropStyle
import com.agroflow.core.ui.LiquidGlassAccentCard
import com.agroflow.core.ui.LiquidGlassBackdrop
import com.agroflow.core.ui.LiquidGlassButton
import com.agroflow.core.ui.LiquidGlassCard
import com.agroflow.core.ui.LiquidGlassChip
import com.agroflow.core.ui.LiquidGlassIconBadge
import com.agroflow.core.ui.formatCurrencyCOP
import com.agroflow.feature.empleado.presentation.EmpleadoViewModel
import com.agroflow.feature.tasks.data.TaskStatus
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

private val WORKER_PERIOD_LABELS = listOf("Hoy", "Esta Semana", "Este Mes")
private val WORKER_PDF_LABELS = listOf("Hoy", "Semana", "Mes")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerInfoScreen(viewModel: EmpleadoViewModel) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Hoy, 1: Semana, 2: Mes

    val filteredTasks = remember(viewModel.tasks, selectedTab) {
        val completedTasks = viewModel.tasks.filter { it.estado == TaskStatus.COMPLETADA }
        val today = LocalDate.now()
        when (selectedTab) {
            0 -> completedTasks.filter {
                val d = runCatching { LocalDate.parse(it.fechaCompletada?.take(10) ?: "") }.getOrDefault(today)
                d.isEqual(today)
            }
            1 -> completedTasks.filter {
                val d = runCatching { LocalDate.parse(it.fechaCompletada?.take(10) ?: "") }.getOrDefault(today.minusDays(10))
                d.isAfter(today.minusWeeks(1)) || d.isEqual(today.minusWeeks(1))
            }
            2 -> completedTasks.filter {
                val d = runCatching { LocalDate.parse(it.fechaCompletada?.take(10) ?: "") }.getOrDefault(today.minusDays(40))
                d.isAfter(today.minusMonths(1)) || d.isEqual(today.minusMonths(1))
            }
            else -> completedTasks
        }
    }

    val horasEnFiltro = remember(filteredTasks) { filteredTasks.sumOf { it.horasEfectivas } }
    val pagoEnFiltro = horasEnFiltro * 5000.0

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Información Financiera",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AppleDarkGrey,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                LiquidGlassButton(
                    text = "PDF",
                    icon = Icons.Rounded.PictureAsPdf,
                    height = 42.dp,
                    onClick = {
                        try {
                            val pdfDocument = PdfDocument()
                            val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
                            val page = pdfDocument.startPage(pageInfo)
                            val canvas = page.canvas
                            val paint = Paint()

                            paint.textSize = 16f
                            paint.isFakeBoldText = true
                            canvas.drawText("Recibo de Pago AgroFlow", 50f, 50f, paint)

                            paint.textSize = 12f
                            paint.isFakeBoldText = false
                            canvas.drawText("Trabajador: Operario", 20f, 100f, paint)
                            canvas.drawText("Filtro: ${WORKER_PDF_LABELS[selectedTab]}", 20f, 130f, paint)
                            canvas.drawText("Horas Totales: $horasEnFiltro", 20f, 160f, paint)

                            paint.isFakeBoldText = true
                            canvas.drawText("Total a Pagar: ${formatCurrencyCOP(pagoEnFiltro)}", 20f, 200f, paint)

                            pdfDocument.finishPage(page)

                            val file = File(context.cacheDir, "recibo_pago_${System.currentTimeMillis()}.pdf")
                            FileOutputStream(file).use { out ->
                                pdfDocument.writeTo(out)
                            }
                            pdfDocument.close()

                            Toast.makeText(context, "PDF guardado en descargas (cache)", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error al generar PDF: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WORKER_PERIOD_LABELS.forEachIndexed { index, label ->
                    LiquidGlassChip(
                        label = label,
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }

            LiquidGlassAccentCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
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
                            text = "Resumen ($horasEnFiltro horas)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = formatCurrencyCOP(pagoEnFiltro),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Pago Estimado",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    LiquidGlassIconBadge(
                        icon = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = Color.White,
                        containerColor = Color.White.copy(alpha = 0.2f),
                        size = 52.dp,
                        iconSize = 26.dp
                    )
                }
            }

            Text(
                text = "Tareas Completadas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppleDarkGrey,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredTasks, key = { it.id ?: it.hashCode() }) { task ->
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        elevation = 4.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                LiquidGlassIconBadge(
                                    icon = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = AgroFlowGreen,
                                    size = 38.dp,
                                    iconSize = 20.dp,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = task.titulo,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AppleDarkGrey
                                    )
                                    Text(
                                        text = task.fechaCompletada?.take(10) ?: "Fecha no disponible",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AppleTextSecondary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = AgroFlowGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${task.horasEfectivas} hrs",
                                    color = AgroFlowGreen,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
