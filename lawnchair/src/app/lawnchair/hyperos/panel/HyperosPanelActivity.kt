package app.lawnchair.hyperos.panel

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import com.android.launcher3.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * HyperOS style control center. Opens as a translucent panel that slides down from the top.
 * Every toggle either works directly or opens the matching system settings page, because a
 * normal app has no access to the system quick settings tiles.
 */
class HyperosPanelActivity : Activity() {

    private lateinit var scrim: View
    private lateinit var container: View
    private lateinit var brightness: SeekBar
    private var closing = false

    private val prefs by lazy { getSharedPreferences(WIDGET_PREFS, MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.hyperos_control_center_panel)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        scrim = findViewById(R.id.hyperos_panel_scrim)
        container = findViewById(R.id.hyperos_panel_container)
        brightness = findViewById(R.id.hyperos_brightness)

        val now = Date()
        findViewById<TextView>(R.id.hyperos_panel_clock).text =
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        findViewById<TextView>(R.id.hyperos_panel_date).text =
            SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)

        scrim.setOnClickListener { close() }
        findViewById<View>(R.id.hyperos_panel_close).setOnClickListener { close() }
        findViewById<View>(R.id.hyperos_panel_notifications).setOnClickListener {
            openNotificationPanel()
        }

        findViewById<View>(R.id.hyperos_tile_wifi).setOnClickListener {
            startPanel(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        }
        findViewById<View>(R.id.hyperos_tile_data).setOnClickListener {
            startPanel(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        }
        findViewById<View>(R.id.hyperos_tile_bluetooth).setOnClickListener {
            startActivitySafely(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        }
        findViewById<View>(R.id.hyperos_tile_airplane).setOnClickListener {
            startActivitySafely(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
        }
        findViewById<View>(R.id.hyperos_tile_torch).setOnClickListener { toggleTorch() }
        findViewById<View>(R.id.hyperos_tile_rotation).setOnClickListener { toggleRotation() }
        findViewById<View>(R.id.hyperos_tile_dnd).setOnClickListener { toggleDnd() }
        findViewById<View>(R.id.hyperos_tile_settings).setOnClickListener {
            startActivitySafely(
                Intent().setComponent(
                    ComponentName(
                        packageName,
                        "app.lawnchair.ui.preferences.PreferenceActivity",
                    ),
                ),
            )
        }

        brightness.max = MAX_BRIGHTNESS
        brightness.progress = currentBrightness()
        brightness.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar, value: Int, fromUser: Boolean) {
                    if (fromUser) setBrightness(value)
                }

                override fun onStartTrackingTouch(bar: SeekBar) = Unit

                override fun onStopTrackingTouch(bar: SeekBar) = Unit
            },
        )

        container.post {
            container.translationY = -container.height.toFloat()
            scrim.alpha = 0f
            container.animate()
                .translationY(0f)
                .setDuration(ANIM_MS)
                .setInterpolator(DecelerateInterpolator())
                .start()
            scrim.animate().alpha(1f).setDuration(ANIM_MS).start()
        }
    }

    override fun onResume() {
        super.onResume()
        closing = false
        refreshTiles()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        close()
    }

    private fun close() {
        if (closing) return
        closing = true
        container.animate()
            .translationY(-container.height.toFloat())
            .setDuration(ANIM_MS)
            .setInterpolator(DecelerateInterpolator())
            .start()
        scrim.animate().alpha(0f).setDuration(ANIM_MS).withEndAction { finish() }.start()
    }

    private fun refreshTiles() {
        setActive(R.id.hyperos_tile_wifi, wifiEnabled())
        setActive(R.id.hyperos_tile_bluetooth, bluetoothEnabled())
        setActive(
            R.id.hyperos_tile_rotation,
            Settings.System.getInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1,
        )
        setActive(R.id.hyperos_tile_airplane, airplaneEnabled())
        setActive(R.id.hyperos_tile_torch, prefs.getBoolean(PREF_TORCH_ON, false))
        setActive(R.id.hyperos_tile_dnd, dndEnabled())
    }

    private fun setActive(id: Int, active: Boolean) {
        findViewById<View>(id).setBackgroundResource(
            if (active) R.drawable.hyperos_panel_tile_active else R.drawable.hyperos_panel_tile,
        )
    }

    private fun wifiEnabled(): Boolean = try {
        getSystemService(WifiManager::class.java)?.isWifiEnabled == true
    } catch (_: Exception) {
        false
    }

    private fun bluetoothEnabled(): Boolean = try {
        val adapter = getSystemService(android.bluetooth.BluetoothManager::class.java)?.adapter
        adapter?.isEnabled == true
    } catch (_: Exception) {
        false
    }

    private fun airplaneEnabled(): Boolean =
        Settings.Global.getInt(contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1

    private fun dndEnabled(): Boolean {
        val manager = getSystemService(NotificationManager::class.java)
        return manager?.currentInterruptionFilter?.let {
            it != NotificationManager.INTERRUPTION_FILTER_ALL
        } == true
    }

    private fun toggleRotation() {
        if (!Settings.System.canWrite(this)) {
            requestWriteSettings()
            return
        }
        val current = Settings.System.getInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0)
        Settings.System.putInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, if (current == 1) 0 else 1)
        refreshTiles()
    }

    private fun toggleDnd() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.isNotificationPolicyAccessGranted) {
            val enable = manager.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL
            manager.setInterruptionFilter(
                if (enable) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                else NotificationManager.INTERRUPTION_FILTER_ALL,
            )
            refreshTiles()
        } else {
            toast(R.string.hyperos_panel_dnd_access)
            startActivitySafely(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
    }

    private fun toggleTorch() {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), REQUEST_CAMERA)
            return
        }
        val manager = getSystemService(CameraManager::class.java) ?: return
        val cameraId = manager.cameraIdList.firstOrNull { id ->
            manager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: run {
            toast(R.string.hyperos_panel_torch_failed)
            return
        }
        val turnOn = !prefs.getBoolean(PREF_TORCH_ON, false)
        try {
            manager.setTorchMode(cameraId, turnOn)
            prefs.edit().putBoolean(PREF_TORCH_ON, turnOn).apply()
        } catch (_: Exception) {
            toast(R.string.hyperos_panel_torch_failed)
        }
        refreshTiles()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQUEST_CAMERA) return
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            toggleTorch()
        } else {
            toast(R.string.hyperos_panel_torch_permission)
        }
    }

    private fun currentBrightness(): Int = try {
        Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS)
    } catch (_: Exception) {
        DEFAULT_BRIGHTNESS
    }.coerceIn(0, MAX_BRIGHTNESS)

    private fun setBrightness(value: Int) {
        window.attributes = window.attributes.apply { screenBrightness = value / MAX_BRIGHTNESS.toFloat() }
        if (!Settings.System.canWrite(this)) {
            requestWriteSettings()
            return
        }
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
    }

    private fun requestWriteSettings() {
        toast(R.string.hyperos_panel_write_settings)
        startActivitySafely(
            Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:$packageName"),
            ),
        )
    }

    private fun startPanel(action: String) {
        startActivitySafely(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun startActivitySafely(intent: Intent) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            toast(R.string.hyperos_panel_notifications_unavailable)
        }
    }

    private fun openNotificationPanel() {
        val opened = try {
            val manager = getSystemService("statusbar")
            Class.forName("android.app.StatusBarManager")
                .getMethod("expandNotificationsPanel")
                .apply { isAccessible = true }
                .invoke(manager)
            true
        } catch (_: Exception) {
            false
        }
        if (opened) {
            finish()
        } else {
            toast(R.string.hyperos_panel_notifications_unavailable)
        }
    }

    private fun toast(res: Int) {
        Toast.makeText(this, res, Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val ANIM_MS = 220L
        const val REQUEST_CAMERA = 1
        const val MAX_BRIGHTNESS = 255
        const val DEFAULT_BRIGHTNESS = 128
        const val WIDGET_PREFS = "hyperos_widgets"
        const val PREF_TORCH_ON = "torch_on"
    }
}
