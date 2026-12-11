package app.lawnchair.hyperos.widget

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.RemoteViews
import com.android.launcher3.R

/** Builds the HyperOS style control center widget. */
object HyperosControlCenter {

    fun build(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.hyperos_widget_control_center)

        views.setOnClickPendingIntent(
            R.id.hyperos_tile_wifi,
            panelIntent(context, Settings.Panel.ACTION_INTERNET_CONNECTIVITY),
        )
        views.setOnClickPendingIntent(
            R.id.hyperos_tile_bluetooth,
            panelIntent(context, Settings.ACTION_BLUETOOTH_SETTINGS),
        )
        views.setOnClickPendingIntent(
            R.id.hyperos_tile_torch,
            activityIntent(context, Intent(context, HyperosTorchActivity::class.java)),
        )
        views.setOnClickPendingIntent(
            R.id.hyperos_tile_settings,
            activityIntent(
                context,
                Intent().setComponent(
                    ComponentName(
                        context.packageName,
                        "app.lawnchair.ui.preferences.PreferenceActivity",
                    ),
                ),
            ),
        )
        return views
    }

    private fun panelIntent(context: Context, action: String): PendingIntent {
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(
            context,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun activityIntent(context: Context, intent: Intent): PendingIntent {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(
            context,
            intent.component?.className?.hashCode() ?: intent.action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
