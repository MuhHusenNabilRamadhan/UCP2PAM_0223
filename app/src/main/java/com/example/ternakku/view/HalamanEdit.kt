package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.muat
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun HalamanEdit(
    onKembali: () -> Unit,
    onSukses: () -> Unit,
    onSesiHabis: () -> Unit,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.sesiHabis) { if (viewModel.sesiHabis) onSesiHabis() }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                stringResource(R.string.edit_judul),
                canNavigateBack = true,
                navigateUp = onKembali
            )
        }
    ) { padding ->
        when {
            viewModel.gagalMuat -> ErrorView(
                viewModel.errorMessage?.muat() ?: stringResource(R.string.pesan_gagal_muat),
                onRetry = { viewModel.muatData() },
                modifier = Modifier.padding(padding)
            )
            viewModel.isLoading && viewModel.uiState.detailHewan.nama.isEmpty() ->
                LoadingView(Modifier.padding(padding))
            else -> Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FormKatalog(
                    detail = viewModel.uiState.detailHewan,
                    errors = viewModel.errors,
                    onValueChange = { viewModel.updateState(it) },
                    enabled = !viewModel.isLoading
                )

                viewModel.errorMessage?.let {
                    Text(
                        it.muat(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = { viewModel.simpan(onSukses) },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            Modifier.size(20.dp), strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.btn_simpan_perubahan))
                    }
                }
            }
        }
    }
}