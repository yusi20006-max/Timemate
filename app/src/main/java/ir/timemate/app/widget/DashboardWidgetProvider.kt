package ir.timemate.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import ir.timemate.app.MainActivity
import ir.timemate.app.R
import ir.timemate.app.prayer.*
import ir.timemate.app.util.PersianCalendarUtils
import java.time.ZoneId
import java.time.ZonedDateTime

class DashboardWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { render(context, manager, it) }
        DashboardUpdateJob.schedule(context)
    }

    override fun onDisabled(context: Context) {
        DashboardUpdateJob.cancel(context)
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: android.os.Bundle) {
        render(context, manager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action in listOf(Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED)) {
            updateAll(context)
        }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context, DashboardWidgetProvider::class.java))
                .forEach { render(context, manager, it) }
        }

        private fun render(context: Context, manager: AppWidgetManager, id: Int) {
            try {
            val city = PrayerCities.default
            val zone = runCatching { ZoneId.of(city.timeZoneId) }.getOrDefault(ZoneId.of("Asia/Tehran"))
            val now = ZonedDateTime.now(zone)
            val date = now.toLocalDate()
            val views = RemoteViews(context.packageName, R.layout.widget_dashboard)
            val jalali = PersianCalendarUtils.gregorianToJalali(date.year, date.monthValue, date.dayOfMonth)
            views.setTextViewText(R.id.dashboard_date, jalali.formatFull())
            views.setTextViewText(R.id.dashboard_city, city.title)
            val repo = OfflinePrayerTimesRepository(context)
            val today = repo.load(city, date)
            val next = today?.let { PrayerTimesEngine.nextPrayer(it, repo.load(city, date.plusDays(1)), now) }
            if (next != null) {
                views.setTextViewText(R.id.dashboard_prayer, "${next.event.label} ${next.at.toLocalTime().toString().take(5)}")
                views.setChronometerCountDown(R.id.dashboard_countdown, true)
                views.setChronometer(R.id.dashboard_countdown, SystemClock.elapsedRealtime() + next.remaining.toMillis(), null, true)
                views.setViewVisibility(R.id.dashboard_countdown, android.view.View.VISIBLE)
            } else {
                views.setTextViewText(R.id.dashboard_prayer, "وقت بعدی نامشخص")
                views.setViewVisibility(R.id.dashboard_countdown, android.view.View.GONE)
            }
            views.setTextViewText(R.id.dashboard_weather, DashboardWeather.display(context, city))
            val open = PendingIntent.getActivity(context, id, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.dashboard_root, open)
            manager.updateAppWidget(id, views)
            } catch (e: Exception) {
                android.util.Log.e("DashboardWidget", "Unable to render widget", e)
                val fallback = RemoteViews(context.packageName, R.layout.widget_dashboard)
                fallback.setTextViewText(R.id.dashboard_date, "تقویم")
                fallback.setTextViewText(R.id.dashboard_prayer, "اوقات شرعی در دسترس نیست")
                fallback.setViewVisibility(R.id.dashboard_countdown, android.view.View.GONE)
                fallback.setTextViewText(R.id.dashboard_weather, "آب‌وهوا: ناموجود")
                manager.updateAppWidget(id, fallback)
            }
        }
    }
}
