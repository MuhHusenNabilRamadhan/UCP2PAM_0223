package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.uicontroller.route.DestinasiDashboard
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiProfil
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import com.example.ternakku.AplikasiTernak
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TernakTopAppBar(
    title: String,
    canNavigateBack: Boolean,
    modifier: Modifier = Modifier,
    navigateUp: () -> Unit = {}
) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.nav_kembali)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun TernakBottomBar(aktif: String, onTab: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        NavigationBarItem(
            selected = aktif == DestinasiDashboard.route,
            onClick = { onTab(DestinasiDashboard.route) },
            icon = { Icon(Icons.Default.Dashboard, null) },
            label = { Text(stringResource(R.string.nav_dashboard)) }
        )
        NavigationBarItem(
            selected = aktif == DestinasiHome.route,
            onClick = { onTab(DestinasiHome.route) },
            icon = { Icon(Icons.Default.Pets, null) },
            label = { Text(stringResource(R.string.nav_katalog)) }
        )
        NavigationBarItem(
            selected = aktif == DestinasiProfil.route,
            onClick = { onTab(DestinasiProfil.route) },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text(stringResource(R.string.nav_profil)) }
        )
    }
}

// Muat ulang data setiap kembali ke layar (setelah tambah/edit/hapus).
// Event resume pertama dilewati karena ViewModel sudah memuat data di init.
@Composable
fun SaatKembali(aksi: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    val aksiTerbaru by rememberUpdatedState(aksi)
    DisposableEffect(owner) {
        var pertama = true
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (pertama) pertama = false else aksiTerbaru()
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.pesan_memuat))
        }
    }
}

@Composable
fun ErrorView(pesan: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                pesan,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) { Text(stringResource(R.string.pesan_coba_lagi)) }
        }
    }
}

@Composable
fun BadgeStatus(status: String) {
    val tersedia = status == "tersedia"
    Surface(
        shape = CircleShape,
        color = if (tersedia) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = stringResource(
                if (tersedia) R.string.status_tersedia else R.string.status_terjual
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (tersedia) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun KartuHewan(hewan: Hewan, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${hewan.jenis} · " +
                            stringResource(R.string.lahir_prefix, formatTanggal(hewan.tanggalLahir)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                BadgeStatus(hewan.status)
                Spacer(Modifier.height(6.dp))
                Text(
                    formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

fun formatRupiah(harga: Int): String =
    "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(harga)

// "2024-01-12" -> "12 Jan 2024"
fun formatTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    val bagian = tanggal.take(10).split("-")
    if (bagian.size != 3) return tanggal
    val bulan = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )
    val idx = (bagian[1].toIntOrNull() ?: return tanggal) - 1
    if (idx !in 0..11) return tanggal
    return "${bagian[2]} ${bulan[idx]} ${bagian[0]}"
}

// Top bar utama: "TernakKU" + nama pengguna (klik ke Profil) + ikon logout
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarUtama(onProfil: () -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as AplikasiTernak).container
    val username by container.tokenManager.usernameFlow.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    var tampilDialog by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.app_name),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (!username.isNullOrBlank()) {
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        onClick = onProfil,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Person, null,
                                Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                username ?: "",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 110.dp)
                            )
                        }
                    }
                }
            }
        },
        actions = {
            IconButton(onClick = { tampilDialog = true }) {
                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = stringResource(R.string.btn_keluar),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )

    if (tampilDialog) {
        AlertDialog(
            onDismissRequest = { tampilDialog = false },
            title = { Text(stringResource(R.string.dialog_keluar_judul)) },
            text = { Text(stringResource(R.string.dialog_keluar_pesan)) },
            confirmButton = {
                TextButton(onClick = {
                    tampilDialog = false
                    scope.launch {
                        container.repositoryAuth.logout()
                        onLogout()
                    }
                }) {
                    Text(
                        stringResource(R.string.btn_ya_keluar),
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