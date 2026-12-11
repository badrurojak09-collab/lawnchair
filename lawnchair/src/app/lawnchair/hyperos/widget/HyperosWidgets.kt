package app.lawnchair.hyperos.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.widget.RemoteViews
import com.android.launcher3.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val TICK_INTERVAL_MS = 60_000L

/** Shared update logic for the HyperOS style widgets. */
object HyperosWidgets {

    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        update(context, manager, HyperosClockWidgetProvider::class.java, clockViews(context))
        update(context, manager, HyperosBatteryWidgetProvider::class.java, batteryViews(context))
        update(context, manager, HyperosCalendarWidgetProvider::class.java, calendarViews(context))
    }

    private fun update(
        context: Context,
        manager: AppWidgetManager,
        provider: Class<*>,
        views: RemoteViews,
    ) {
        val ids = manager.getAppWidgetIds(ComponentName(context, provider))
        ids.forEach { manager.updateAppWidget(it, views) }
    }

    fun scheduleTick(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, HyperosWidgetTickReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setInexactRepeating(
            AlarmManager.ELAPSED_REALTIME,
            android.os.SystemClock.elapsedRealtime() + TICK_INTERVAL_MS,
            TICK_INTERVAL_MS,
            pending,
        )
    }

    private fun clockViews(context: Context): RemoteViews {
        val now = Calendar.getInstance().time
        val views = RemoteViews(context.packageName, R.layout.hyperos_widget_clock)
        views.setTextViewText(
            R.id.hyperos_clock_time,
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
        )
        views.setTextViewText(
            R.id.hyperos_clock_date,
            SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now),
        )
        return views
    }

    private fun batteryViews(context: Context): RemoteViews {
        val battery = context.getSystemService(BatteryManager::class.java)
        val level = battery
            ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.coerceIn(0, 100)
            ?: 0
        val charging = battery?.isCharging == true

        val views = RemoteViews(context.packageName, R.layout.hyperos_widget_battery)
        views.setTextViewText(R.id.hyperos_battery_percent, "$level%")
        views.setTextViewText(
            R.id.hyperos_battery_status,
            context.getString(
                if (charging) R.string.hyperos_widget_battery_charging
                else R.string.hyperos_widget_battery_status,
            ),
        )
        views.setProgressBar(R.id.hyperos_battery_bar, 100, level, false)
        return views
    }

    private fun calendarViews(context: Context): RemoteViews {
        val now = Calendar.getInstance()
        val views = RemoteViews(context.packageName, R.layout.hyperos_widget_calendar)
        views.setTextViewText(
            R.id.hyperos_calendar_day,
            now.get(Calendar.DAY_OF_MONTH).toString(),
        )
        views.setTextViewText(
            R.id.hyperos_calendar_weekday,
            SimpleDateFormat("EEEE", Locale.getDefault()).format(now.time),
        )
        views.setTextViewText(
            R.id.hyperos_calendar_month,
            SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(now.time),
        )
        return views
    }
}

abstract class HyperosWidgetProvider : AppWidgetProvider() {
    final override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        HyperosWidgets.refresh(context)
        HyperosWidgets.scheduleTick(context)
    }
}

class HyperosClockWidgetProvider : HyperosWidgetProvider()

class HyperosBatteryWidgetProvider : HyperosWidgetProvider()

class HyperosCalendarWidgetProvider : HyperosWidgetProvider()

class HyperosControlCenterWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val views = HyperosControlCenter.build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }
}

class HyperosWidgetTickReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        HyperosWidgets.refresh(context)
    }
}
