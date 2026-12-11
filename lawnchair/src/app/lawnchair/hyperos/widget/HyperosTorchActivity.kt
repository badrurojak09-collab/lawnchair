package app.lawnchair.hyperos.widget

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.widget.Toast
import com.android.launcher3.R

/** Turns the flashlight on or off from the control center widget. */
class HyperosTorchActivity : Activity() {

    private val prefs by lazy { getSharedPreferences(PREFS, MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            toggleTorch()
            finish()
        } else {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), REQUEST_CAMERA)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        val granted = grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        if (granted) {
            toggleTorch()
        } else {
            Toast.makeText(this, R.string.hyperos_widget_torch_permission, Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    private fun toggleTorch() {
        val cameraManager = getSystemService(CameraManager::class.java)
        val cameraId = cameraManager?.cameraIdList?.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return
        val turnOn = !prefs.getBoolean(PREF_TORCH_ON, false)
        try {
            cameraManager.setTorchMode(cameraId, turnOn)
            prefs.edit().putBoolean(PREF_TORCH_ON, turnOn).apply()
        } catch (e: Exception) {
            Toast.makeText(this, R.string.hyperos_widget_torch_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private companion object {
        const val REQUEST_CAMERA = 1
        const val PREFS = "hyperos_widgets"
        const val PREF_TORCH_ON = "torch_on"
    }
}
