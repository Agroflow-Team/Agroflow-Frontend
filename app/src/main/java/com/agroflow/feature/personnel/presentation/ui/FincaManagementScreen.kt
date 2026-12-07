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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import com.agroflow.core.theme.AgroFlowDeepGreen
import com.agroflow.core.theme.AgroFlowGreen
import com.agroflow.core.theme.AgroFlowMintSoft
import com.agroflow.core.theme.AgroFlowMintSurface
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
import com.agroflow.core.ui.LiquidGlassSectionHeader
import com.agroflow.core.ui.liquidGlassOutlinedFieldColors
import com.agroflow.feature.personnel.data.Finca
import com.agroflow.feature.personnel.presentation.PersonnelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FincaManagementScreen(viewModel: PersonnelViewModel) {
    var showCreateFincaDialog by remember { mutableStateOf(false) }
    var showEditFincaDialog by remember { mutableStateOf<Finca?>(null) }
    var fincaToDelete by remember { mutableStateOf<Finca?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadFincas()
    }

    LiquidGlassBackdrop(style = BackdropStyle.SOFT_MINT) {
        Scaffold(
            floatingActionButton = {
                LiquidGlassFab(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Nueva Finca",
                    onClick = { showCreateFincaDialog = true },
                    containerColor = AgroFlowGreen
                )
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
                    title = "Tus Fincas",
                    subtitle = "${viewModel.fincas.size} predios registrados"
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (viewModel.fincas.isEmpty()) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Agriculture,
                        title = "No tienes fincas registradas",
                        subtitle = "Crea tu primera finca con el botón + para comenzar a gestionar tus operaciones."
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(viewModel.fincas, key = { it.id }) { finca ->
                            val isSelected = viewModel.selectedFinca?.id == finca.id
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 20.dp,
                                containerTint = if (isSelected) AgroFlowMintSurface else Color.Transparent,
                                borderColor = if (isSelected) AgroFlowGreen.copy(alpha = 0.55f) else AgroFlowGreen.copy(alpha = 0.14f),
                                onClick = { viewModel.selectedFinca = finca },
                                contentPadding = PaddingValues(16.dp)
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
                                            icon = Icons.Rounded.Agriculture,
                                            contentDescription = null,
                                            tint = if (isSelected) AgroFlowDeepGreen else AgroFlowGreen,
                                            size = 46.dp,
                                            iconSize = 22.dp
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = finca.nombre,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isSelected) AgroFlowDeepGreen else AppleDarkGrey
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            if (isSelected) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = AgroFlowGreen,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "Seleccionada",
                                                        color = AgroFlowGreen,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = "Toca para seleccionar",
                                                    color = AppleTextSecondary,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IconButton(
                                            onClick = { showEditFincaDialog = finca },
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(AgroFlowMintSoft)
                                                .border(1.dp, AgroFlowGreen.copy(alpha = 0.2f), CircleShape)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Edit,
                                                contentDescription = "Editar",
                                                tint = AgroFlowGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { fincaToDelete = finca },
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

            val fieldColors = liquidGlassOutlinedFieldColors()

            if (showCreateFincaDialog) {
                var nombre by remember { mutableStateOf("") }
                AlertDialog(
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color.White.copy(alpha = 0.96f),
                    onDismissRequest = { showCreateFincaDialog = false },
                    title = { Text("Nueva Finca", fontWeight = FontWeight.Bold, color = AgroFlowDeepGreen) },
                    text = {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre de la finca") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        LiquidGlassButton(
                            text = "Guardar",
                            onClick = {
                                viewModel.createFinca(nombre)
                                showCreateFincaDialog = false
                            },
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

            showEditFincaDialog?.let { fincaToEdit ->
                var nombre by remember { mutableStateOf(fincaToEdit.nombre) }
                AlertDialog(
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color.White.copy(alpha = 0.96f),
                    onDismissRequest = { showEditFincaDialog = null },
                    title = { Text("Editar Finca", fontWeight = FontWeight.Bold, color = AgroFlowDeepGreen) },
                    text = {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre de la finca") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        LiquidGlassButton(
                            text = "Guardar",
                            onClick = {
                                showEditFincaDialog = null
                            },
                            height = 44.dp
                        )
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditFincaDialog = null }) {
                            Text("Cancelar", color = AppleTextSecondary)
                        }
                    }
                )
            }

            fincaToDelete?.let { finca ->
                AlertDialog(
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color.White.copy(alpha = 0.96f),
                    onDismissRequest = { fincaToDelete = null },
                    title = { Text("Eliminar Finca", fontWeight = FontWeight.Bold, color = AgroFlowDeepGreen) },
                    text = {
                        Text("¿Estás seguro de que deseas eliminar la finca '${finca.nombre}'? Esta acción no se puede deshacer.")
                    },
                    confirmButton = {
                        LiquidGlassButton(
                            text = "Eliminar",
                            onClick = {
                                viewModel.deleteFinca(finca.id)
                                fincaToDelete = null
                            },
                            containerColor = AppleRed,
                            height = 44.dp
                        )
                    },
                    dismissButton = {
                        TextButton(onClick = { fincaToDelete = null }) {
                            Text("Cancelar", color = AppleTextSecondary)
                        }
                    }
                )
            }

            if (viewModel.deleteError != null) {
                AlertDialog(
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color.White.copy(alpha = 0.96f),
                    onDismissRequest = { viewModel.clearDeleteError() },
                    title = { Text("Error al eliminar", color = AppleRed, fontWeight = FontWeight.Bold) },
                    text = { Text(viewModel.deleteError!!) },
                    confirmButton = {
                        LiquidGlassButton(
                            text = "Aceptar",
                            onClick = { viewModel.clearDeleteError() },
                            height = 44.dp
                        )
                    }
                )
            }
        }
    }
}
