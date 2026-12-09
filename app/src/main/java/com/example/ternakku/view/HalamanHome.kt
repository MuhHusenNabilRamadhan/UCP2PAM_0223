package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DAFTAR_JENIS
import com.example.ternakku.modeldata.muat
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiProfil
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusHome

@Composable
fun HalamanHome(
    onTambah: () -> Unit,
    onItemClick: (Int) -> Unit,
    onTab: (String) -> Unit,
    onSesiHabis: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var menuFilter by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.sesiHabis) { if (viewModel.sesiHabis) onSesiHabis() }
    LaunchedEffect(Unit) { viewModel.muatData() }

    Scaffold(
        topBar = {
            TopBarUtama(
                onProfil = { onTab(DestinasiProfil.route) },
                onLogout = onSesiHabis
            )
        },
        bottomBar = { TernakBottomBar(DestinasiHome.route, onTab) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTambah,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_tambah))
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Text(
                stringResource(R.string.katalog_judul),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp)
            )

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = viewModel.kataCari,
                    onValueChange = { viewModel.kataCari = it },
                    placeholder = { Text(stringResource(R.string.katalog_cari)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                Box {
                    FilterChip(
                        selected = viewModel.filterJenis != null,
                        onClick = { menuFilter = true },
                        label = {
                            Text(viewModel.filterJenis ?: stringResource(R.string.filter_semua))
                        },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                    )
                    DropdownMenu(
                        expanded = menuFilter,
                        onDismissRequest = { menuFilter = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.filter_semua)) },
                            onClick = {
                                viewModel.filterJenis = null
                                menuFilter = false
                            }
                        )
                        DAFTAR_JENIS.forEach { j ->
                            DropdownMenuItem(
                                text = { Text(j) },
                                onClick = {
                                    viewModel.filterJenis = j
                                    menuFilter = false
                                }
                            )
                        }
                    }
                }
            }

            when (val s = viewModel.status) {
                is StatusHome.Loading -> LoadingView()
                is StatusHome.Error -> ErrorView(
                    s.pesan.muat(), onRetry = { viewModel.muatData() }
                )
                is StatusHome.Success -> {
                    val hasil = viewModel.hasilFilter(s.data)
                    if (hasil.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(24.dp)) {
                            Text(
                                stringResource(
                                    if (s.data.isEmpty()) R.string.katalog_kosong
                                    else R.string.katalog_tidak_ditemukan
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(hasil, key = { it.id }) { h ->
                                KartuHewan(h, onClick = { onItemClick(h.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}