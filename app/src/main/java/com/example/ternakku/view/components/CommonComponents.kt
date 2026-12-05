package com.example.ternakku.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanFormState
import com.example.ternakku.modeldata.HewanFormatter
import com.example.ternakku.ui.theme.StatusTersediaBg
import com.example.ternakku.ui.theme.StatusTersediaText
import com.example.ternakku.ui.theme.StatusTerjualBg
import com.example.ternakku.ui.theme.StatusTerjualText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val isTersedia = status.equals(Hewan.STATUS_TERSEDIA, ignoreCase = true)
    val bgColor = if (isTersedia) StatusTersediaBg else StatusTerjualBg
    val textColor = if (isTersedia) StatusTersediaText else StatusTerjualText
    val label = if (isTersedia) "Tersedia" else "Terjual"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
fun LoadingScreen(
    message: String = "Memuat data...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorStateCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = onRetry) {
                Text("Coba Lagi")
            }
        }
    }
}

@Composable
fun InlineErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormBody(
    formState: HewanFormState,
    onFormChange: (HewanFormState) -> Unit,
    onSubmit: () -> Unit,
    submitLabel: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val jenisPresets = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam", "Bebek")

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!errorMessage.isNullOrBlank()) {
            InlineErrorBanner(message = errorMessage)
        }

        OutlinedTextField(
            value = formState.nama,
            onValueChange = { onFormChange(formState.copy(nama = it)) },
            label = { Text("Nama Hewan *") },
            placeholder = { Text("Contoh: Sapi Limousin A1") },
            leadingIcon = { Icon(Icons.Default.Pets, contentDescription = null) },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.jenis,
            onValueChange = { onFormChange(formState.copy(jenis = it)) },
            label = { Text("Jenis Ternak *") },
            placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            jenisPresets.forEach { preset ->
                val selected = formState.jenis.equals(preset, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { onFormChange(formState.copy(jenis = preset)) },
                    label = { Text(preset) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
        }

        OutlinedTextField(
            value = formState.tanggalLahir,
            onValueChange = { onFormChange(formState.copy(tanggalLahir = it)) },
            label = { Text("Tanggal Lahir (Opsional)") },
            placeholder = { Text("YYYY-MM-DD (Contoh: 2024-03-15)") },
            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }, enabled = !isSubmitting) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih Tanggal")
                }
            },
            supportingText = {
                if (formState.tanggalLahir.isNotBlank() && HewanFormatter.isValidIsoDate(formState.tanggalLahir.trim())) {
                    Text("Estimasi umur: ${HewanFormatter.hitungUmur(formState.tanggalLahir)}")
                } else {
                    Text("Ketuk ikon kalender atau isi format YYYY-MM-DD")
                }
            },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.harga,
            onValueChange = { raw ->
                val digitsOnly = raw.filter { it.isDigit() }
                onFormChange(formState.copy(harga = digitsOnly))
            },
            label = { Text("Harga (IDR) *") },
            placeholder = { Text("Contoh: 24500000") },
            leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = {
                val parsed = formState.harga.toLongOrNull()
                if (parsed != null && parsed > 0) {
                    Text("Terformat: ${HewanFormatter.formatRupiah(parsed)}")
                } else {
                    Text("Masukkan nominal harga dalam Rupiah")
                }
            },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Status Ketersediaan",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(
                    Hewan.STATUS_TERSEDIA to "Tersedia",
                    Hewan.STATUS_TERJUAL to "Terjual"
                ).forEach { (value, label) ->
                    val selected = formState.status.equals(value, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onFormChange(formState.copy(status = value)) },
                        label = { Text(label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onSubmit,
            enabled = !isSubmitting,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Menyimpan...")
            } else {
                Text(submitLabel, style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        onFormChange(formState.copy(tanggalLahir = sdf.format(Date(millis))))
                    }
                    showDatePicker = false
                }) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
