package app.lawnchair.gestures.handlers

import android.content.Context
import android.content.Intent
import app.lawnchair.LawnchairLauncher
import app.lawnchair.hyperos.panel.HyperosPanelActivity

/** Opens the HyperOS style control center instead of the system quick settings. */
class HyperosControlCenterHandler(context: Context) : GestureHandler(context) {
    override suspend fun onTrigger(launcher: LawnchairLauncher) {
        val intent = Intent(context, HyperosPanelActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        context.startActivity(intent)
    }
}
