package com.example.ternakku.view

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.modeldata.DAFTAR_JENIS
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.muat
import com.example.ternakku.viewmodel.ErrorForm
import com.example.ternakku.viewmodel.jenisDiNama
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormKatalog(
    detail: DetailHewan,
    errors: ErrorForm,
    onValueChange: (DetailHewan) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var menuJenis by remember { mutableStateOf(false) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Nama (jenis terisi otomatis jika nama menyebut jenis dan jenis masih kosong)
        OutlinedTextField(
            value = detail.nama,
            onValueChange = { baru ->
                val tebak = jenisDiNama(baru)
                onValueChange(
                    if (tebak != null && detail.jenis.isBlank())
                        detail.copy(nama = baru, jenis = tebak)
                    else detail.copy(nama = baru)
                )
            },
            label = { Text(stringResource(R.string.label_nama)) },
            placeholder = { Text(stringResource(R.string.hint_nama)) },
            singleLine = true,
            enabled = enabled,
            isError = errors.nama != null,
            supportingText = { errors.nama?.let { Text(it.muat()) } },
            modifier = Modifier.fillMaxWidth()
        )

        // Jenis (dropdown)
        ExposedDropdownMenuBox(
            expanded = menuJenis,
            onExpandedChange = { if (enabled) menuJenis = it }
        ) {
            OutlinedTextField(
                value = detail.jenis,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.label_jenis)) },
                placeholder = { Text(stringResource(R.string.pilih_jenis)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuJenis) },
                enabled = enabled,
                isError = errors.jenis != null,
                supportingText = { errors.jenis?.let { Text(it.muat()) } },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = menuJenis,
                onDismissRequest = { menuJenis = false }
            ) {
                DAFTAR_JENIS.forEach { j ->
                    DropdownMenuItem(
                        text = { Text(j) },
                        onClick = {
                            onValueChange(detail.copy(jenis = j))
                            menuJenis = false
                        }
                    )
                }
            }
        }

        // Tanggal lahir (date picker, tidak boleh lewat hari ini)
        FieldTanggal(
            nilai = detail.tanggalLahir,
            onPilih = { onValueChange(detail.copy(tanggalLahir = it)) },
            pesanError = errors.tanggal,
            enabled = enabled
        )

        // Harga
        OutlinedTextField(
            value = detail.harga,
            onValueChange = { v -> onValueChange(detail.copy(harga = v.filter { it.isDigit() })) },
            label = { Text(stringResource(R.string.label_harga_jual)) },
            placeholder = { Text(stringResource(R.string.hint_harga)) },
            prefix = { Text(stringResource(R.string.prefix_rupiah)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            enabled = enabled,
            isError = errors.harga != null,
            supportingText = { errors.harga?.let { Text(it.muat()) } },
            modifier = Modifier.fillMaxWidth()
        )

        // Status
        Text(
            stringResource(R.string.label_status),
            style = MaterialTheme.typography.labelLarge
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = detail.status == "tersedia",
                onClick = { onValueChange(detail.copy(status = "tersedia")) },
                label = { Text(stringResource(R.string.status_tersedia)) },
                enabled = enabled
            )
            FilterChip(
                selected = detail.status == "terjual",
                onClick = { onValueChange(detail.copy(status = "terjual")) },
                label = { Text(stringResource(R.string.status_terjual)) },
                enabled = enabled
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FieldTanggal(
    nilai: String,
    onPilih: (String) -> Unit,
    pesanError: Pesan?,
    enabled: Boolean
) {
    var tampil by remember { mutableStateOf(false) }
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    LaunchedEffect(ditekan) { if (ditekan && enabled) tampil = true }

    OutlinedTextField(
        value = if (nilai.isBlank()) "" else formatTanggal(nilai),
        onValueChange = {},
        readOnly = true,
        label = { Text(stringResource(R.string.label_tanggal_lahir)) },
        placeholder = { Text(stringResource(R.string.pilih_tanggal)) },
        trailingIcon = {
            IconButton(onClick = { if (enabled) tampil = true }) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.cd_pilih_tanggal)
                )
            }
        },
        enabled = enabled,
        isError = pesanError != null,
        supportingText = {
            Text(pesanError?.muat() ?: stringResource(R.string.tanggal_info))
        },
        interactionSource = interaksi,
        modifier = Modifier.fillMaxWidth()
    )

    if (tampil) {
        val batas = akhirHariIniUtc()
        val tahunIni = Calendar.getInstance().get(Calendar.YEAR)
        val state = rememberDatePickerState(
            initialSelectedDateMillis = parseMillisUtc(nilai),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= batas
                override fun isSelectableYear(year: Int) = year <= tahunIni
            }
        )
        DatePickerDialog(
            onDismissRequest = { tampil = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onPilih(formatMillisUtc(it)) }
                    tampil = false
                }) { Text(stringResource(R.string.btn_pilih)) }
            },
            dismissButton = {
                TextButton(onClick = { tampil = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

private fun formatMillisUtc(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = UTC }.format(millis)

private fun parseMillisUtc(tanggal: String): Long? = try {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = UTC }
        .parse(tanggal.trim())?.time
} catch (e: Exception) { null }

// Batas pilihan: akhir hari ini (tanggal lokal), dinyatakan dalam UTC seperti DatePicker
private fun akhirHariIniUtc(): Long {
    val lokal = Calendar.getInstance()
    return Calendar.getInstance(UTC).apply {
        clear()
        set(
            lokal.get(Calendar.YEAR), lokal.get(Calendar.MONTH),
            lokal.get(Calendar.DAY_OF_MONTH), 23, 59, 59
        )
    }.timeInMillis
}