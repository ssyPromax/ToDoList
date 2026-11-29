package com.dswork.list.notify

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * 国产 ROM 的自启动/后台限制无法通过 API 查询，只能尽量跳转到系统里的对应页面。
 * 找不到厂商页面时退回到「应用详情」，用户仍可在那里找到权限开关。
 */
object RomSettings {

    private val AUTO_START_PAGES = listOf(
        // 小米 / 红米
        ComponentName(
            "com.miui.securitycenter",
            "com.miui.permcenter.autostart.AutoStartManagementActivity",
        ),
        // 华为
        ComponentName(
            "com.huawei.systemmanager",
            "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
        ),
        // 荣耀
        ComponentName(
            "com.honor.systemmanager",
            "com.honor.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
        ),
        // OPPO / 一加 / realme（新色 OS）
        ComponentName(
            "com.oplus.safecenter",
            "com.oplus.safecenter.permission.startup.StartupAppListActivity",
        ),
        // OPPO（旧 ColorOS）
        ComponentName(
            "com.coloros.safecenter",
            "com.coloros.safecenter.permission.startup.StartupAppListActivity",
        ),
        // vivo
        ComponentName(
            "com.vivo.permissionmanager",
            "com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
        ),
        // 魅族
        ComponentName(
            "com.meizu.safe",
            "com.meizu.safe.permission.SmartBGActivity",
        ),
    )

    /** 打开厂商的「自启动管理」；没有对应页面就打开应用详情。 */
    fun openAutoStartSettings(context: Context) {
        for (component in AUTO_START_PAGES) {
            val intent = Intent().setComponent(component)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (context.packageManager.resolveActivity(intent, 0) != null) {
                val started = runCatching { context.startActivity(intent) }.isSuccess
                if (started) return
            }
        }
        openAppDetails(context)
    }

    fun openAppDetails(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure { openAppDetails(context) }
    }

    /** 通知权限 + 渠道是否可用。 */
    fun notificationsEnabled(context: Context): Boolean =
        NotificationManagerCompat.from(context.applicationContext).areNotificationsEnabled()

    /** 常见的国产系统（用于文案，不做判断）。 */
    fun isLikelyChineseRom(): Boolean {
        val brand = (android.os.Build.BRAND + " " + android.os.Build.MANUFACTURER).lowercase()
        return listOf("xiaomi", "redmi", "huawei", "honor", "oppo", "vivo", "oneplus", "realme", "meizu")
            .any { brand.contains(it) }
    }
}
