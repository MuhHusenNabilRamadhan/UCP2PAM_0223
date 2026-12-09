package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.muat
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.RegisterViewModel

@Composable
fun HalamanRegister(
    onRegisterSukses: () -> Unit,
    onKeLogin: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val pesanBerhasil = stringResource(R.string.pesan_register_berhasil)
    var tampilPassword by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))

        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(R.string.register_judul),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = viewModel.username,
                    onValueChange = { v ->
                        viewModel.username = v.filter { it.isLetter() || it == ' ' }
                        viewModel.hapusError()
                    },
                    label = { Text(stringResource(R.string.label_username)) },
                    placeholder = { Text(stringResource(R.string.hint_username)) },
                    singleLine = true,
                    isError = viewModel.usernameError != null,
                    supportingText = { viewModel.usernameError?.let { Text(it.muat()) } },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = viewModel.email,
                    onValueChange = { viewModel.email = it; viewModel.hapusError() },
                    label = { Text(stringResource(R.string.label_email)) },
                    placeholder = { Text(stringResource(R.string.hint_email)) },
                    singleLine = true,
                    isError = viewModel.emailError != null,
                    supportingText = { viewModel.emailError?.let { Text(it.muat()) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    enabled = !viewModel.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = viewModel.password,
                    onValueChange = { viewModel.password = it; viewModel.hapusError() },
                    label = { Text(stringResource(R.string.label_password)) },
                    placeholder = { Text(stringResource(R.string.hint_password_min)) },
                    singleLine = true,
                    isError = viewModel.passwordError != null,
                    supportingText = { viewModel.passwordError?.let { Text(it.muat()) } },
                    visualTransformation = if (tampilPassword) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { tampilPassword = !tampilPassword }) {
                            Icon(
                                if (tampilPassword) Icons.Default.VisibilityOff
                                else Icons.Default.Visibility,
                                contentDescription = stringResource(
                                    if (tampilPassword) R.string.sembunyikan_password
                                    else R.string.tampilkan_password
                                )
                            )
                        }
                    },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                viewModel.errorMessage?.let {
                    Text(
                        it.muat(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {
                        viewModel.register {
                            Toast.makeText(context, pesanBerhasil, Toast.LENGTH_SHORT).show()
                            onRegisterSukses()
                        }
                    },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            Modifier.size(20.dp), strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.btn_daftar))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onKeLogin) {
            Text(stringResource(R.string.sudah_punya_akun))
        }
    }
}