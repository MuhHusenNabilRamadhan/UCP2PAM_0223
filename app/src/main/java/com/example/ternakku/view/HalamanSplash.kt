package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.AplikasiTernak
import com.example.ternakku.R
import kotlinx.coroutines.delay

@Composable
fun HalamanSplash(
    onSudahLogin: () -> Unit,
    onBelumLogin: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val app = context.applicationContext as AplikasiTernak
        val token = app.container.tokenManager.getToken()
        delay(800)
        if (token.isNullOrBlank()) onBelumLogin() else onSudahLogin()
    }

    Box(
        Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))
            LinearProgressIndicator(Modifier.width(160.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.memuat_sesi),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}