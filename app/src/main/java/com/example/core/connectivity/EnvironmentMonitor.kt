package com.example.core.connectivity

import android.app.UiModeManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.view.Display
import android.view.KeyEvent
import android.view.Surface
import androidx.car.app.connection.CarConnection
import androidx.lifecycle.Observer
import com.example.core.model.EnvironmentDiagnostics
import com.example.core.model.EnvironmentMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EnvironmentMonitor(private val context: Context) {

    private val _diagnostics = MutableStateFlow(readSnapshot(carConnType = CarConnection.CONNECTION_TYPE_NOT_CONNECTED))
    val diagnostics: StateFlow<EnvironmentDiagnostics> = _diagnostics.asStateFlow()

    private var carConnection: CarConnection? = null
    private val carConnObserver = Observer<Int> { type ->
        val safeType = type ?: CarConnection.CONNECTION_TYPE_NOT_CONNECTED
        _diagnostics.update { current ->
            val snapshot = readSnapshot(carConnType = safeType)
            if (snapshot == current) current else snapshot
        }
    }

    private val displayManager: DisplayManager? =
        context.getSystemService(DisplayManager::class.java)

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refresh()
        override fun onDisplayRemoved(displayId: Int) = refresh()
        override fun onDisplayChanged(displayId: Int) = refresh()
    }

    private var lastCarConnectionType: Int = CarConnection.CONNECTION_TYPE_NOT_CONNECTED

    fun start() {
        runCatching {
            val conn = CarConnection(context.applicationContext)
            carConnection = conn
            conn.type.observeForever(carConnObserver)
        }
        runCatching {
            displayManager?.registerDisplayListener(displayListener, null)
        }
        refresh()
    }

    fun stop() {
        runCatching {
            carConnection?.type?.removeObserver(carConnObserver)
        }
        carConnection = null
        runCatching {
            displayManager?.unregisterDisplayListener(displayListener)
        }
    }

    fun refresh() {
        _diagnostics.value = readSnapshot(lastCarConnectionType)
    }

    fun resolveEnvironmentMode(
        diagnostics: EnvironmentDiagnostics,
        drivingSafeMode: Boolean,
        autoCarModeSwitch: Boolean,
    ): EnvironmentMode {
        if (diagnostics.carConnectionType == CarConnection.CONNECTION_TYPE_PROJECTION ||
            diagnostics.carConnectionType == CarConnection.CONNECTION_TYPE_NATIVE ||
            (autoCarModeSwitch && diagnostics.isCarUiMode)
        ) {
            return EnvironmentMode.ANDROID_AUTO_PROJECTION
        }
        if (drivingSafeMode) return EnvironmentMode.DRIVING_SAFE_MODE
        if (diagnostics.displayCount > 1 && diagnostics.externalDisplayName != null) {
            return EnvironmentMode.EXTERNAL_DISPLAY_DESKTOP
        }
        return EnvironmentMode.STANDALONE_PHONE_DESKTOP
    }

    fun setMusicVolumePercent(percent: Int) {
        val audio = context.getSystemService(AudioManager::class.java) ?: return
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt().coerceIn(0, max)
        runCatching {
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
        refresh()
    }

    fun dispatchMediaKey(keyCode: Int) {
        val audio = context.getSystemService(AudioManager::class.java) ?: return
        val now = SystemClock.uptimeMillis()
        runCatching {
            audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
        refresh()
    }

    private fun readSnapshot(carConnType: Int): EnvironmentDiagnostics {
        lastCarConnectionType = carConnType
        val uiModeManager = context.getSystemService(UiModeManager::class.java)
        val isCarMode = runCatching {
            uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_CAR
        }.getOrDefault(false)

        val displays = runCatching { displayManager?.displays ?: emptyArray() }.getOrDefault(emptyArray())
        val defaultDisplay = runCatching { displayManager?.getDisplay(Display.DEFAULT_DISPLAY) }.getOrNull()
        val rotationDeg = when (defaultDisplay?.rotation ?: Surface.ROTATION_0) {
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }
        val mode = runCatching { defaultDisplay?.mode }.getOrNull()
        val resolution = if (mode != null) "${mode.physicalWidth} × ${mode.physicalHeight}" else "—"
        val externalDisplay = displays.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }

        val batteryIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.takeIf { it > 0 } ?: 100
        val batteryPct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else -1
        val batteryStatus = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = batteryStatus == BatteryManager.BATTERY_STATUS_CHARGING ||
            batteryStatus == BatteryManager.BATTERY_STATUS_FULL

        val cm = context.getSystemService(ConnectivityManager::class.java)
        val caps = runCatching { cm?.getNetworkCapabilities(cm.activeNetwork) }.getOrNull()
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val (netEn, netFa) = when {
            isWifi -> "Wi-Fi Connected" to "وای‌فای متصل"
            isCellular -> "Mobile Data" to "داده موبایل"
            caps != null -> "Connected" to "متصل"
            else -> "Offline" to "آفلاین"
        }

        val btManager = context.getSystemService(BluetoothManager::class.java)
        val btAdapter = runCatching { btManager?.adapter }.getOrNull()
        val btEnabled = runCatching { btAdapter?.isEnabled == true }.getOrDefault(false)
        val (btEn, btFa) = when {
            btAdapter == null -> "Unavailable" to "در دسترس نیست"
            btEnabled -> "Bluetooth On" to "بلوتوث روشن"
            else -> "Bluetooth Off" to "بلوتوث خاموش"
        }

        val audio = context.getSystemService(AudioManager::class.java)
        val volPct = if (audio != null) {
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val cur = audio.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
            ((cur * 100f) / max).toInt()
        } else {
            50
        }
        val musicActive = runCatching { audio?.isMusicActive == true }.getOrDefault(false)

        val (carEn, carFa) = when {
            carConnType == CarConnection.CONNECTION_TYPE_PROJECTION ->
                "Android Auto Projected" to "متصل به اندروید اتو"
            carConnType == CarConnection.CONNECTION_TYPE_NATIVE ->
                "Android Automotive OS" to "سیستم‌عامل خودرویی"
            isCarMode -> "Car UI Mode Active" to "حالت خودرو فعال"
            else -> "Standalone Phone" to "گوشی مستقل"
        }

        return EnvironmentDiagnostics(
            carConnectionType = carConnType,
            carConnectionLabelEn = carEn,
            carConnectionLabelFa = carFa,
            isCarUiMode = isCarMode,
            displayCount = displays.size.coerceAtLeast(1),
            externalDisplayName = externalDisplay?.name?.takeIf { it.isNotBlank() },
            primaryResolution = resolution,
            rotationDegrees = rotationDeg,
            batteryPercent = batteryPct,
            isCharging = charging,
            networkLabelEn = netEn,
            networkLabelFa = netFa,
            isWifiConnected = isWifi,
            bluetoothStateEn = btEn,
            bluetoothStateFa = btFa,
            isBluetoothEnabled = btEnabled,
            musicVolumePercent = volPct,
            isMusicActive = musicActive,
            sdkInt = Build.VERSION.SDK_INT,
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            hasCarAppServiceRegistered = true,
        )
    }
}
