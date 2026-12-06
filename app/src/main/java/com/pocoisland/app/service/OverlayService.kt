package com.pocoisland.app.service

import android.app.AppOpsManager
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import com.pocoisland.app.R
import com.pocoisland.app.core.controller.OverlayEvent
import com.pocoisland.app.core.controller.OverlayRuntime
import com.pocoisland.app.core.model.Calibration
import com.pocoisland.app.core.model.CalibrationStore
import com.pocoisland.app.overlay.StandardOverlayHost
import com.pocoisland.app.settings.MainActivity
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class OverlayService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var host: StandardOverlayHost? = null
    private var calibration = Calibration()
    private var observing = false
    private var receiverRegistered = false
    private var appOpsRegistered = false
    private var stopping = false

    private val permissionListener = AppOpsManager.OnOpChangedListener { _, packageName ->
        if (packageName == this.packageName) mainHandler.post {
            if (!stopping && !Settings.canDrawOverlays(this)) fail("Izin overlay dicabut. Layanan dihentikan.")
        }
    }
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    debug("Screen event: screen_off")
                    host?.hide()
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    debug(if (intent.action == Intent.ACTION_USER_PRESENT) "Screen event: user_present" else "Screen event: screen_on")
                    refresh()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action != ACTION_START) {
            OverlayRuntime.dispatch(OverlayEvent.Stop)
            shutdown()
            return START_NOT_STICKY
        }
        if (stopping) return START_NOT_STICKY
        if (!Settings.canDrawOverlays(this)) {
            fail("Izin overlay belum diberikan atau sudah dicabut.")
            return START_NOT_STICKY
        }
        try {
            val notification = notification()
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else startForeground(NOTIFICATION_ID, notification)
            if (!observing) {
                host = StandardOverlayHost(this,
                    onStop = { OverlayRuntime.dispatch(OverlayEvent.Stop); shutdown() },
                    onFailure = { error -> fail("Pembaruan overlay gagal. Coba posisi di bawah status bar.", error) },
                )
                ContextCompat.registerReceiver(this, screenReceiver, IntentFilter().apply {
                    addAction(Intent.ACTION_SCREEN_OFF)
                    addAction(Intent.ACTION_SCREEN_ON)
                    addAction(Intent.ACTION_USER_PRESENT)
                // These protected broadcasts can originate from a system app with a different UID.
                }, ContextCompat.RECEIVER_EXPORTED)
                receiverRegistered = true
                getSystemService(AppOpsManager::class.java).startWatchingMode(
                    AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW, packageName, permissionListener,
                )
                appOpsRegistered = true
                observing = true
                scope.launch {
                    try {
                        CalibrationStore(this@OverlayService).calibration.collect {
                            calibration = it
                            refresh()
                            if (!stopping) OverlayRuntime.dispatch(OverlayEvent.Shown)
                        }
                    } catch (error: IOException) {
                        fail("Pengaturan posisi tidak dapat dibaca. Coba buka ulang aplikasi.", error)
                    }
                }
            }
        } catch (error: RuntimeException) {
            fail("PocoIsland gagal menyiapkan overlay. Coba buka ulang aplikasi.", error)
        }
        return START_NOT_STICKY
    }

    private fun refresh() {
        if (stopping) return
        if (!Settings.canDrawOverlays(this)) {
            fail("Izin overlay dicabut. Layanan dihentikan.")
            return
        }
        try {
            val unlocked = !getSystemService(KeyguardManager::class.java).isKeyguardLocked
            val screenOn = getSystemService(PowerManager::class.java).isInteractive
            debug("Overlay visibility: screenOn=$screenOn unlocked=$unlocked")
            if (unlocked && screenOn) host?.show(calibration) else host?.hide()
        } catch (error: RuntimeException) {
            fail("Overlay tidak dapat ditampilkan. Coba posisi di bawah status bar.", error)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refresh()
    }

    private fun notification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Layanan overlay", NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stop = PendingIntent.getService(this, 1, Intent(this, OverlayService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_island)
            .setContentTitle("PocoIsland aktif")
            .setContentText("Ketuk pulau atau gunakan Berhenti untuk menutup overlay.")
            .setContentIntent(open)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .addAction(Notification.Action.Builder(null, "Berhenti", stop).build())
            .build()
    }

    private fun fail(message: String, error: Throwable? = null) {
        if (error != null && applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            Log.e("PocoIsland", message, error)
        }
        OverlayRuntime.dispatch(OverlayEvent.Failed(message))
        shutdown()
    }

    private fun debug(message: String) {
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) Log.d("PocoIsland", message)
    }

    private fun shutdown() {
        stopping = true
        cleanup()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun cleanup() {
        mainHandler.removeCallbacksAndMessages(null)
        host?.hide()
        host = null
        scope.cancel()
        if (receiverRegistered) {
            unregisterReceiver(screenReceiver)
            receiverRegistered = false
        }
        if (appOpsRegistered) {
            getSystemService(AppOpsManager::class.java).stopWatchingMode(permissionListener)
            appOpsRegistered = false
        }
    }

    override fun onDestroy() {
        stopping = true
        cleanup()
        OverlayRuntime.dispatch(OverlayEvent.Destroyed)
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.pocoisland.app.START"
        private const val ACTION_STOP = "com.pocoisland.app.STOP"
        private const val CHANNEL_ID = "overlay"
        private const val NOTIFICATION_ID = 1
    }
}
