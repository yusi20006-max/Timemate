package ir.timemate.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast

object WidgetGalleryPin {
    val prayerEntries = listOf(
        "اوقات شرعی کلاسیک" to PrayerWidgetClassicProvider::class.java,
        "اوقات شرعی روشن" to PrayerWidgetBrightProvider::class.java,
        "اوقات شرعی مینیمال" to PrayerWidgetMinimalProvider::class.java,
        "اوقات شرعی شیشه‌ای" to PrayerWidgetGlassProvider::class.java,
        "اوقات شرعی فارسی" to PrayerWidgetPersianProvider::class.java
    )

    fun pin(context: Context, provider: Class<*>) {
        val manager = AppWidgetManager.getInstance(context)
        val success = runCatching {
            manager.isRequestPinAppWidgetSupported &&
                manager.requestPinAppWidget(ComponentName(context, provider), null, null)
        }.getOrDefault(false)
        if (!success) Toast.makeText(context, "از فهرست ابزارک‌های صفحه اصلی اضافه کنید", Toast.LENGTH_LONG).show()
    }
}
