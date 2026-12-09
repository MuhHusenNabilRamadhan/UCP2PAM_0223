package com.example.ternakku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.muat
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusDetail

@Composable
fun HalamanDetail(
    onKembali: () -> Unit,
    onEdit: () -> Unit,
    onSetelahHapus: () -> Unit,
    onSesiHabis: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.sesiHabis) { if (viewModel.sesiHabis) onSesiHabis() }
    LaunchedEffect(Unit) { viewModel.muatData() }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                stringResource(R.string.detail_judul),
                canNavigateBack = true,
                navigateUp = onKembali
            )
        }
    ) { padding ->
        when (val s = viewModel.status) {
            is StatusDetail.Loading -> LoadingView(Modifier.padding(padding))
            is StatusDetail.Error -> ErrorView(
                s.pesan.muat(),
                onRetry = { viewModel.muatData() },
                modifier = Modifier.padding(padding)
            )
            is StatusDetail.Success -> Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IsiDetail(s.hewan)

                viewModel.errorHapus?.let {
                    Text(
                        it.muat(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = onEdit,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Edit, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_edit_katalog))
                }

                OutlinedButton(
                    onClick = { tampilDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_hapus_katalog))
                }
            }
        }
    }

    if (tampilDialog) {
        AlertDialog(
            onDismissRequest = { tampilDialog = false },
            title = { Text(stringResource(R.string.dialog_hapus_judul)) },
            text = { Text(stringResource(R.string.dialog_hapus_pesan)) },
            confirmButton = {
                TextButton(onClick = {
                    tampilDialog = false
                    viewModel.hapus(onSetelahHapus)
                }) {
                    Text(
                        stringResource(R.string.btn_ya_hapus),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialog = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

@Composable
private fun IsiDetail(h: Hewan) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    h.nama,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                BadgeStatus(h.status)
            }
            BarisInfo(stringResource(R.string.label_jenis), h.jenis)
            BarisInfo(stringResource(R.string.label_tanggal_lahir), formatTanggal(h.tanggalLahir))
            BarisInfo(stringResource(R.string.label_harga), formatRupiah(h.harga))
        }
    }
}

@Composable
private fun BarisInfo(label: String, nilai: String) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            nilai,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}