package com.pocoisland.app.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.core.net.toUri
import com.pocoisland.app.core.controller.OverlayEvent
import com.pocoisland.app.core.controller.OverlayRuntime
import com.pocoisland.app.core.controller.Phase
import com.pocoisland.app.core.model.Calibration
import com.pocoisland.app.core.model.CalibrationStore
import com.pocoisland.app.service.OverlayService
import java.io.IOException
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private var hasPermission by mutableStateOf(false)
    private var actionError by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by OverlayRuntime.state.collectAsStateWithLifecycle()
            val store = remember { CalibrationStore(applicationContext) }
            val lifecycle = LocalLifecycleOwner.current.lifecycle
            val scope = rememberCoroutineScope()
            var calibration by remember { mutableStateOf(Calibration()) }
            var loaded by remember { mutableStateOf(false) }
            var storageError by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(store, lifecycle) {
                lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    try {
                        store.calibration.collect {
                            calibration = it
                            loaded = true
                            storageError = null
                        }
                    } catch (_: IOException) {
                        loaded = false
                        storageError = "Pengaturan tidak dapat dibaca. Tutup dan buka kembali aplikasi."
                    }
                }
            }
            MaterialTheme {
                Scaffold { padding ->
                    Column(
                        Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text("PocoIsland", style = MaterialTheme.typography.headlineLarge)
                        Text("Milestone 1 · Standard · 0.1.3", style = MaterialTheme.typography.labelLarge)
                        Text("Pulau lokal sederhana. Atur posisi, lalu mulai dari halaman ini. Ketuk pulau untuk berhenti.")
                        Text(if (hasPermission) "Izin overlay: diberikan" else "Izin overlay: belum diberikan")
                        OutlinedButton(onClick = ::openOverlayPermission) { Text("Buka pengaturan izin overlay") }
                        Text(when (state.phase) {
                            Phase.STOPPED -> "Layanan: berhenti"
                            Phase.STARTING -> "Layanan: menyiapkan overlay…"
                            Phase.RUNNING -> "Layanan: aktif (pulau disembunyikan saat layar terkunci)"
                        })
                        (state.error ?: storageError ?: actionError)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = ::startOverlay, enabled = hasPermission && loaded && state.phase == Phase.STOPPED) {
                                Text("Mulai")
                            }
                            OutlinedButton(onClick = ::stopOverlay, enabled = state.phase != Phase.STOPPED) {
                                Text("Berhenti")
                            }
                        }
                        Text("Kalibrasi posisi (dp)", style = MaterialTheme.typography.titleLarge)
                        CalibrationControls(calibration, loaded) { updated ->
                            scope.launch {
                                try {
                                    store.save(updated)
                                    storageError = null
                                } catch (_: IOException) {
                                    storageError = "Posisi gagal disimpan. Coba lagi."
                                }
                            }
                        }
                        Text("Mode kamera meminta posisi lebih tinggi. Android/firmware dapat membatasinya; gunakan mode di bawah status bar bila pulau terpotong.")
                        Text("Kalibrasikan mode kamera saat HP tegak. Saat layar diputar, pulau ikut berputar; jarak dari atas menjadi jarak dari sisi kamera.")
                        Text("Sebelum membuka aplikasi bank, tekan Berhenti. Jika bank menolak, cabut izin overlay melalui Pengaturan. Jangan mencoba melewati perlindungannya.")
                        Text("Android 13+: pemberitahuan layanan mungkin hanya terlihat di daftar Aplikasi aktif karena izin notifikasi belum diminta. Tombol Berhenti di sini tetap tersedia.")
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hasPermission = Settings.canDrawOverlays(this)
        if (!hasPermission && OverlayRuntime.state.value.phase != Phase.STOPPED) {
            OverlayRuntime.dispatch(OverlayEvent.Failed("Izin overlay dicabut. Layanan dihentikan."))
            stopService(Intent(this, OverlayService::class.java))
        }
    }

    private fun openOverlayPermission() {
        actionError = null
        try {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:$packageName".toUri()))
        } catch (_: ActivityNotFoundException) {
            actionError = "Halaman izin tidak tersedia. Buka Pengaturan > Aplikasi > Akses khusus > Tampil di atas aplikasi lain."
        } catch (_: SecurityException) {
            actionError = "Android menolak membuka halaman izin. Buka lewat Pengaturan ponsel."
        }
    }

    private fun startOverlay() {
        hasPermission = Settings.canDrawOverlays(this)
        OverlayRuntime.dispatch(OverlayEvent.Start(hasPermission))
        if (!hasPermission) return
        try {
            startForegroundService(Intent(this, OverlayService::class.java).setAction(OverlayService.ACTION_START))
        } catch (_: RuntimeException) {
            OverlayRuntime.dispatch(OverlayEvent.Failed("Layanan tidak dapat dimulai. Periksa izin dan coba lagi dari halaman ini."))
        }
    }

    private fun stopOverlay() {
        if (!stopService(Intent(this, OverlayService::class.java))) {
            OverlayRuntime.dispatch(OverlayEvent.Stop)
        }
    }
}

@Composable
private fun CalibrationControls(calibration: Calibration, enabled: Boolean, onSave: (Calibration) -> Unit) {
    var draft by remember(calibration) { mutableStateOf(calibration) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Di bawah status bar", Modifier.weight(1f))
        Switch(checked = draft.belowStatusBar, enabled = enabled, onCheckedChange = {
            draft = draft.copy(belowStatusBar = it)
            onSave(draft)
        })
    }
    CalibrationSlider("Geser horizontal", draft.offsetX, -160f..160f, enabled,
        { draft = draft.copy(offsetX = it) }, { onSave(draft) })
    CalibrationSlider("Jarak dari atas", draft.offsetY, 0f..240f, enabled,
        { draft = draft.copy(offsetY = it) }, { onSave(draft) })
    CalibrationSlider("Lebar", draft.width, 80f..240f, enabled,
        { draft = draft.copy(width = it) }, { onSave(draft) })
    CalibrationSlider("Tinggi", draft.height, 24f..72f, enabled,
        { draft = draft.copy(height = it) }, { onSave(draft) })
    OutlinedButton(onClick = { onSave(Calibration()) }, enabled = enabled) { Text("Kembalikan posisi awal") }
}

@Composable
private fun CalibrationSlider(
    label: String,
    value: Int,
    range: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    onChange: (Int) -> Unit,
    onFinished: () -> Unit,
) {
    Column {
        Text("$label: $value dp")
        Slider(value = value.toFloat(), onValueChange = { onChange(it.roundToInt()) },
            valueRange = range, enabled = enabled, onValueChangeFinished = onFinished)
    }
}
