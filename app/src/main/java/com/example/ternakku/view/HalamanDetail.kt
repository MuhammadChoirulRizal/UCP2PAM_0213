package com.example.ternakku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanFormatter
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.view.components.ErrorStateCard
import com.example.ternakku.view.components.InlineErrorBanner
import com.example.ternakku.view.components.LoadingScreen
import com.example.ternakku.view.components.StatusBadge
import com.example.ternakku.view.components.TernakTopAppBar
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.StatusUiDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetail(
    viewModel: DetailViewModel,
    navigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadDetail()
    }

    LaunchedEffect(viewModel.isDeleted) {
        if (viewModel.isDeleted) {
            navigateBack()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TernakTopAppBar(
                title = DestinasiDetail.titleRes,
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (uiState is StatusUiDetail.Success) {
                FloatingActionButton(
                    onClick = { onEditClick(uiState.hewan.id) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Ternak"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (uiState) {
                is StatusUiDetail.Loading -> {
                    LoadingScreen(message = "Memuat detail hewan...")
                }

                is StatusUiDetail.Error -> {
                    ErrorStateCard(
                        message = uiState.message,
                        onRetry = viewModel::loadDetail
                    )
                }

                is StatusUiDetail.Success -> {
                    DetailHewanBody(
                        hewan = uiState.hewan,
                        isDeleting = viewModel.isDeleting,
                        deleteError = viewModel.deleteError,
                        onDeleteClick = { showDeleteDialog = true }
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!viewModel.isDeleting) showDeleteDialog = false },
            title = { Text("Hapus Data Ternak?") },
            text = { Text("Data hewan yang dihapus tidak dapat dikembalikan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteHewan()
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun DetailHewanBody(
    hewan: Hewan,
    isDeleting: Boolean,
    deleteError: String?,
    onDeleteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!deleteError.isNullOrBlank()) {
            InlineErrorBanner(message = deleteError)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusBadge(status = hewan.status)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DetailInfoRow(
                    icon = Icons.Default.Tag,
                    label = "ID Katalog",
                    value = "#${hewan.id}"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                DetailInfoRow(
                    icon = Icons.Default.Category,
                    label = "Jenis Ternak",
                    value = hewan.jenis
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                DetailInfoRow(
                    icon = Icons.Default.Payments,
                    label = "Harga Jual",
                    value = HewanFormatter.formatRupiah(hewan.harga),
                    highlight = true
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                DetailInfoRow(
                    icon = Icons.Default.CalendarMonth,
                    label = "Tanggal Lahir",
                    value = hewan.tanggalLahir?.takeIf { it.isNotBlank() } ?: "Belum dicatat"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                DetailInfoRow(
                    icon = Icons.Default.Pets,
                    label = "Estimasi Umur",
                    value = HewanFormatter.hitungUmur(hewan.tanggalLahir)
                )
            }
        }

        OutlinedButton(
            onClick = onDeleteClick,
            enabled = !isDeleting,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isDeleting) "Menghapus..." else "Hapus Data Ternak")
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = if (highlight) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.bodyLarge
                },
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
                color = if (highlight) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}
