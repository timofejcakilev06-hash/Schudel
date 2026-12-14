package com.rabota.schedule

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ScheduleWidget : AppWidgetProvider() {
    private val days = arrayOf("ВОСКРЕСЕНЬЕ", "ПОНЕДЕЛЬНИК", "ВТОРНИК", "СРЕДА", "ЧЕТВЕРГ", "ПЯТНИЦА", "СУББОТА")
    private val subjects = mapOf(
        1 to listOf("РОВ", "Русский язык", "Математика", "Биология", "Физическая культура", "Иностранный язык"),
        2 to listOf("История", "Математика", "Физическая культура", "География", "Русский язык", "Литература"),
        3 to listOf("Математика", "Русский язык", "История", "ИЗО", "Иностранный язык", "Русский язык"),
        4 to listOf("Русский язык", "Музыка", "Технология", "Технология", "Литература", "Математика"),
        5 to listOf("История", "Математика", "Русский язык", "Литература", "Иностранный язык")
    )
    private val starts = listOf("08:30", "09:25", "10:20", "11:20", "12:15", "13:05")
    private val ends = listOf("09:10", "10:05", "11:00", "12:00", "12:55", "13:45")

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val dow = LocalDate.now().dayOfWeek.value
            views.setTextViewText(R.id.widget_day, "SCHEDULE • " + days[dow])
            val lessons = subjects[dow]
            if (lessons == null) {
                views.setTextViewText(R.id.widget_status, "Выходной 🎉")
                views.setTextViewText(R.id.widget_lessons, "Сегодня уроков нет")
            } else {
                val now = LocalTime.now()
                val current = starts.indices.firstOrNull { now >= LocalTime.parse(starts[it]) && now < LocalTime.parse(ends[it]) }
                val next = starts.indices.firstOrNull { now < LocalTime.parse(starts[it]) }
                val status = when {
                    current != null -> "Сейчас: ${lessons[current]}"
                    next != null -> "Далее: ${lessons[next]}"
                    else -> "Уроки закончились"
                }
                views.setTextViewText(R.id.widget_status, status)
                val count = minOf(lessons.size, 6)
                val lines = (0 until count).joinToString("\n") { i ->
                    val mark = if (current == i) "  • СЕЙЧАС" else ""
                    "${i + 1}. ${lessons[i]}  ${starts[i]}–${ends[i]}$mark"
                }
                views.setTextViewText(R.id.widget_lessons, lines)
            }
            val intent = Intent(context, MainActivity::class.java)
            val pi = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_status, pi)
            manager.updateAppWidget(id, views)
        }
    }
}
