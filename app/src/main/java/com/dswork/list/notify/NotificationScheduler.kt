package com.dswork.list.notify

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.dswork.list.data.NotificationPrefs
import com.dswork.list.data.Todo
import java.time.ZoneId

/**
 * 用 AlarmManager 为每个「未完成事项 × 开启的提前量」安排本地通知。
 * 同一份数据每次变化都全量重排：先取消上一轮登记过的 alarm，再按当前数据排新的。
 */
object NotificationScheduler {

    const val CHANNEL_ID = "todo_reminders"
    const val CHANNEL_NAME = "待办提醒"

    private const val SCHEDULE_PREFS = "notify_scheduled"
    private const val KEY_CODES = "codes"
    private const val KEY_NEXT_AT = "next_at"
    private const val KEY_COUNT = "count"
    private const val KEY_EXACT = "exact"
    private const val DUE_REMINDER_INDEX = 3

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "在事项截止前 24 小时 / 12 小时 / 30 分钟提醒"
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    /** 根据当前事项与开关，重新安排全部提醒。 */
    fun sync(context: Context, todos: List<Todo>, prefs: NotificationPrefs) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val schedulePrefs = appContext.getSharedPreferences(SCHEDULE_PREFS, Context.MODE_PRIVATE)

        // 1. 取消上一轮登记的提醒
        schedulePrefs.getStringSet(KEY_CODES, emptySet()).orEmpty().forEach { raw ->
            val code = raw.toIntOrNull() ?: return@forEach
            alarmManager.cancel(reminderIntent(appContext, code, 0L, 0L))
        }
        schedulePrefs.edit().putStringSet(KEY_CODES, emptySet()).apply()
        val infoEditor = schedulePrefs.edit()
            .putLong(KEY_NEXT_AT, 0L)
            .putInt(KEY_COUNT, 0)
            .putBoolean(KEY_EXACT, false)
        infoEditor.apply()

        if (!prefs.enabled) return

        ensureChannel(appContext)
        // 提前量可以全关，但「到点提醒」仍要排，所以这里不提前 return
        val offsets = prefs.enabledOffsets

        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        val codes = mutableSetOf<String>()
        var earliest = Long.MAX_VALUE
        var scheduledCount = 0
        var usedExact = false

        todos.forEach { todo ->
            if (todo.done) return@forEach
            val dueMillis = todo.date
                .atTime(todo.minutes / 60, todo.minutes % 60)
                .atZone(zone)
                .toInstant()
                .toEpochMilli()

            offsets.forEachIndexed { index, offset ->
                val triggerAt = dueMillis - offset
                if (triggerAt <= now + 5_000) return@forEachIndexed
                val code = codeFor(todo.id, index)
                val pending = reminderIntent(appContext, code, todo.id, offset)
                if (scheduleAt(appContext, alarmManager, triggerAt, pending)) {
                    codes.add(code.toString())
                    scheduledCount += 1
                    if (triggerAt < earliest) earliest = triggerAt
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        alarmManager.canScheduleExactAlarms()
                    ) {
                        usedExact = true
                    }
                }
            }

            // 到点提醒：事项到时间时再响一次，不受上面三个提前量开关影响
            if (dueMillis > now + 5_000) {
                val dueCode = codeFor(todo.id, DUE_REMINDER_INDEX)
                val pending = reminderIntent(appContext, dueCode, todo.id, 0L)
                if (scheduleAt(appContext, alarmManager, dueMillis, pending)) {
                    codes.add(dueCode.toString())
                    scheduledCount += 1
                    if (dueMillis < earliest) earliest = dueMillis
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        alarmManager.canScheduleExactAlarms()
                    ) {
                        usedExact = true
                    }
                }
            }
        }

        schedulePrefs.edit()
            .putStringSet(KEY_CODES, codes)
            .putLong(KEY_NEXT_AT, if (earliest == Long.MAX_VALUE) 0L else earliest)
            .putInt(KEY_COUNT, scheduledCount)
            .putBoolean(KEY_EXACT, usedExact)
            .apply()
    }

    /** 最近一次 sync 的结果，用于设置页显示「下一条提醒 / 已排程条数」。 */
    data class ScheduleInfo(val nextAt: Long, val count: Int, val exact: Boolean)

    fun scheduleInfo(context: Context): ScheduleInfo {
        val prefs = context.applicationContext
            .getSharedPreferences(SCHEDULE_PREFS, Context.MODE_PRIVATE)
        return ScheduleInfo(
            nextAt = prefs.getLong(KEY_NEXT_AT, 0L),
            count = prefs.getInt(KEY_COUNT, 0),
            exact = prefs.getBoolean(KEY_EXACT, false),
        )
    }

    /** 10 秒后走同一条通道弹测试通知，用来确认权限/通道/闹钟都正常。 */
    fun scheduleTestReminder(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        ensureChannel(appContext)
        val intent = Intent(appContext, TestReminderReceiver::class.java).apply {
            data = Uri.parse("list://test-reminder/99001")
        }
        val pending = PendingIntent.getBroadcast(
            appContext,
            99001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerAt = System.currentTimeMillis() + 10_000L
        val canExact = RomSettings.canScheduleExactAlarms(appContext)
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                alarmManager.setWindow(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    2L * 60 * 1000,
                    pending,
                )
            }
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    /** 取消某条事项的全部提醒（删除/完成时无需单独调用，sync 会全量重排）。 */
    fun cancelAll(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val schedulePrefs = appContext.getSharedPreferences(SCHEDULE_PREFS, Context.MODE_PRIVATE)
        schedulePrefs.getStringSet(KEY_CODES, emptySet()).orEmpty().forEach { raw ->
            val code = raw.toIntOrNull() ?: return@forEach
            alarmManager.cancel(reminderIntent(appContext, code, 0L, 0L))
        }
        schedulePrefs.edit().putStringSet(KEY_CODES, emptySet()).apply()
    }

    /** 排一个闹钟；有精确权限用精确闹钟，否则退化为窗口/普通闹钟。 */
    private fun scheduleAt(
        context: Context,
        alarmManager: AlarmManager,
        triggerAt: Long,
        pending: PendingIntent,
    ): Boolean {
        return try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pending,
                )
            } else {
                alarmManager.setWindow(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    10L * 60 * 1000,
                    pending,
                )
            }
            true
        } catch (e: SecurityException) {
            runCatching { alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pending) }
                .isSuccess
        }
    }

    private fun codeFor(todoId: Long, offsetIndex: Int): Int =
        ((todoId and 0x0FFFFFFF) * 4 + offsetIndex).toInt()

    private fun reminderIntent(
        context: Context,
        code: Int,
        todoId: Long,
        offsetMillis: Long,
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            data = Uri.parse("list://reminder/$code")
            putExtra(ReminderReceiver.EXTRA_TODO_ID, todoId)
            putExtra(ReminderReceiver.EXTRA_OFFSET_MS, offsetMillis)
        }
        return PendingIntent.getBroadcast(
            context,
            code,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
