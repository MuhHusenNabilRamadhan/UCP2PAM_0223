package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.route.DestinasiDashboard
import com.example.ternakku.uicontroller.route.DestinasiProfil
import com.example.ternakku.viewmodel.DashboardViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.RingkasanTernak
import com.example.ternakku.viewmodel.StatusDashboard

@Composable
fun HalamanDashboard(
    onLihatSemua: () -> Unit,
    onTambah: () -> Unit,
    onItemClick: (Int) -> Unit,
    onTab: (String) -> Unit,
    onSesiHabis: () -> Unit,
    viewModel: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.sesiHabis) { if (viewModel.sesiHabis) onSesiHabis() }
    // Muat data setiap layar ini tampil
    LaunchedEffect(Unit) { viewModel.muatData() }

    Scaffold(
        topBar = {
            TopBarUtama(
                onProfil = { onTab(DestinasiProfil.route) },
                onLogout = onSesiHabis
            )
        },
        bottomBar = { TernakBottomBar(DestinasiDashboard.route, onTab) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTambah,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.btn_tambah_ternak)
                )
            }
        }
    ) { padding ->
        when (val s = viewModel.status) {
            is StatusDashboard.Loading -> LoadingView(Modifier.padding(padding))
            is StatusDashboard.Error -> ErrorView(
                s.pesan, onRetry = { viewModel.muatData() }, modifier = Modifier.padding(padding)
            )
            is StatusDashboard.Success -> IsiDashboard(
                ringkasan = s.ringkasan,
                onLihatSemua = onLihatSemua,
                onItemClick = onItemClick,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun IsiDashboard(
    ringkasan: RingkasanTernak,
    onLihatSemua: () -> Unit,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        stringResource(R.string.dashboard_total),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            ringkasan.total.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.dashboard_satuan),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KartuStatistik(
                    stringResource(R.string.dashboard_tersedia),
                    ringkasan.tersedia, Modifier.weight(1f)
                )
                KartuStatistik(
                    stringResource(R.string.dashboard_terjual),
                    ringkasan.terjual, Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.dashboard_data_terbaru),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onLihatSemua) {
                    Text(stringResource(R.string.dashboard_lihat_semua))
                }
            }
        }

        if (ringkasan.terbaru.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.dashboard_kosong),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(ringkasan.terbaru, key = { it.id }) { h ->
                KartuHewan(h, onClick = { onItemClick(h.id) })
            }
        }
    }
}

@Composable
private fun KartuStatistik(label: String, jumlah: Int, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                jumlah.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}