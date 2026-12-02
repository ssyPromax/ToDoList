package com.dswork.list.notify

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.dswork.list.MainActivity
import com.dswork.list.R

/** 「发送测试提醒」：10 秒后走和真实提醒相同的 AlarmManager/通知通道，验证整条链路。 */
class TestReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        if (!NotificationManagerCompat.from(appContext).areNotificationsEnabled()) return
        NotificationScheduler.ensureChannel(appContext)

        val openApp = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            appContext,
            99001,
            openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(appContext, NotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle("测试提醒 · 通知正常")
            .setContentText("看到这条通知，说明提醒通道可用；真实提醒会按提前时间弹出。")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "看到这条通知，说明通知权限、提醒通道和闹钟都正常；\n真实提醒会按「提前 24 小时 / 30 分钟 / 自定义时间」弹出。"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        runCatching {
            NotificationManagerCompat.from(appContext).notify(99001, notification)
        }
    }
}
