package com.dswork.list.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.dswork.list.data.NotificationPrefs
import com.dswork.list.notify.NotificationScheduler
import com.dswork.list.notify.RomSettings
import com.dswork.list.ui.theme.LocalListPalette
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * 通知提醒设置：总开关 + 三个提前量（24 小时 / 30 分钟 / 自定义 N 小时）。
 * 打开总开关时会请求 Android 13+ 的通知权限。
 */
@Composable
fun NotificationSettingsDialog(
    prefs: NotificationPrefs,
    onDismiss: () -> Unit,
    onChanged: () -> Unit,
    onOpenGuide: () -> Unit,
) {
    val palette = LocalListPalette.current
    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }
    var editingCustomHours by remember { mutableStateOf(false) }
    var testScheduled by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            prefs.updateEnabled(true)
            onChanged()
            onOpenGuide()
        } else {
            permissionDenied = true
        }
    }

    fun enableMaster(next: Boolean) {
        if (!next) {
            prefs.updateEnabled(false)
            onChanged()
            return
        }
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            permissionDenied = false
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            prefs.updateEnabled(true)
            onChanged()
            onOpenGuide()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        title = {
            Text(
                text = "通知提醒",
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                SettingSwitchRow(
                    title = "开启通知",
                    subtitle = "仅提醒未完成的事项",
                    checked = prefs.enabled,
                    onCheckedChange = { enableMaster(it) },
                )
                Spacer(Modifier.height(10.dp))
                Column {
                    Text(
                        text = "提醒时间",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                    SettingSwitchRow(
                        title = "提前 24 小时",
                        subtitle = "例如明天 9:00 的事项，今天 9:00 提醒",
                        checked = prefs.before24h,
                        enabled = prefs.enabled,
                        onCheckedChange = {
                            prefs.updateBefore24h(it)
                            onChanged()
                        },
                    )
                    SettingSwitchRow(
                        title = "提前 30 分钟",
                        subtitle = "即将开始时，提前半小时再提醒一次",
                        checked = prefs.before30m,
                        enabled = prefs.enabled,
                        onCheckedChange = {
                            prefs.updateBefore30m(it)
                            onChanged()
                        },
                    )
                    val customReady = prefs.customHoursSet
                    SettingSwitchRow(
                        title = if (customReady) "提前 ${prefs.customHours} 小时" else "自定义时间",
                        subtitle = if (customReady) {
                            "点按自定义提前的小时数（1–24）"
                        } else {
                            "默认不提醒，点按设置提前的小时数（1–24）"
                        },
                        checked = customReady && prefs.customEnabled,
                        enabled = prefs.enabled && customReady,
                        onCheckedChange = {
                            prefs.updateCustomEnabled(it)
                            onChanged()
                        },
                        onTitleClick = { editingCustomHours = true },
                    )
                    Text(
                        text = "事项到时间时会再提醒一次（不受上面三个开关影响）",
                        fontSize = 11.5.sp,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Column {
                    Text(
                        text = "版本更新",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                    SettingSwitchRow(
                        title = "有新版本时通知我",
                        subtitle = "每天自动检查一次 GitHub Release",
                        checked = prefs.updateNotifyEnabled,
                        onCheckedChange = { prefs.updateUpdateNotify(it) },
                    )
                }
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenGuide() }
                        .padding(vertical = 6.dp),
                ) {
                    Text(
                        text = "自启动与通知权限",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.accent,
                    )
                    Text(
                        text = "收不到提醒时点这里：开启自启动、允许后台运行、检查通知权限",
                        fontSize = 11.5.sp,
                        color = palette.textSecondary,
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "提醒可靠性",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
                val scheduleInfo = NotificationScheduler.scheduleInfo(context)
                val nextText = if (scheduleInfo.nextAt > 0L) {
                    Instant.ofEpochMilli(scheduleInfo.nextAt)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("M月d日 HH:mm"))
                } else {
                    "暂无（提醒关着或没有未完成事项）"
                }
                Text(
                    text = "下一条提醒：$nextText · 已排 ${scheduleInfo.count} 条",
                    fontSize = 11.5.sp,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
                Text(
                    text = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                        "精确闹钟：系统无需额外授权"
                    } else if (RomSettings.canScheduleExactAlarms(context)) {
                        "精确闹钟：已允许"
                    } else {
                        "精确闹钟：未允许，提醒可能被推迟"
                    },
                    fontSize = 11.5.sp,
                    color = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        !RomSettings.canScheduleExactAlarms(context)
                    ) palette.danger else palette.textSecondary,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    !RomSettings.canScheduleExactAlarms(context)
                ) {
                    TextButton(onClick = { RomSettings.openExactAlarmSettings(context) }) {
                        Text("去允许精确闹钟", fontSize = 12.sp, color = palette.accent)
                    }
                }
                if (!RomSettings.isIgnoringBatteryOptimizations(context)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "电池优化：未忽略，省电模式会推迟",
                            fontSize = 11.5.sp,
                            color = palette.danger,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = {
                            RomSettings.requestIgnoreBatteryOptimizations(context)
                        }) {
                            Text("去忽略", fontSize = 12.sp, color = palette.accent)
                        }
                    }
                } else {
                    Text(
                        text = "电池优化：已忽略",
                        fontSize = 11.5.sp,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
                TextButton(
                    onClick = {
                        NotificationScheduler.scheduleTestReminder(context)
                        testScheduled = true
                    },
                ) {
                    Text("发送测试提醒（10 秒后）", fontSize = 12.sp, color = palette.accent)
                }
                if (testScheduled) {
                    Text(
                        text = "已安排，10 秒内会收到一条测试通知；收不到就检查通知权限和系统限制。",
                        fontSize = 11.5.sp,
                        color = palette.accent,
                    )
                }
                if (permissionDenied) {
                    Text(
                        text = "通知权限被拒绝，请到系统设置 → 应用 → List → 通知中开启。",
                        fontSize = 12.sp,
                        color = palette.danger,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
                if (prefs.enabled && !androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                    Text(
                        text = "系统通知已关闭，请到系统设置里开启 List 的通知。",
                        fontSize = 12.sp,
                        color = palette.danger,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("完成", color = palette.textSecondary)
            }
        },
    )

    if (editingCustomHours) {
        CustomHoursDialog(
            current = prefs.customHours,
            onDismiss = { editingCustomHours = false },
            onConfirm = { hours ->
                prefs.updateCustomHours(hours)
                editingCustomHours = false
                onChanged()
            },
        )
    }
}

/** 自定义「提前 N 小时」：1–24 小时滑动条。 */
@Composable
private fun CustomHoursDialog(
    current: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val palette = LocalListPalette.current
    var hours by remember { mutableStateOf(current) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        title = {
            Text(
                text = "自定义提前时间",
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
            )
        },
        text = {
            Column {
                Text(
                    text = "提前 $hours 小时提醒",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
                Slider(
                    value = hours.toFloat(),
                    onValueChange = { hours = it.roundToInt().coerceIn(NotificationPrefs.MIN_CUSTOM_HOURS, NotificationPrefs.MAX_CUSTOM_HOURS) },
                    valueRange = NotificationPrefs.MIN_CUSTOM_HOURS.toFloat()..NotificationPrefs.MAX_CUSTOM_HOURS.toFloat(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "范围 1–24 小时，只对未完成的事项生效",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(hours) }) {
                Text("确定", color = palette.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = palette.textSecondary)
            }
        },
    )
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onTitleClick: (() -> Unit)? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalListPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .then(if (onTitleClick != null) Modifier.clickable(onClick = onTitleClick) else Modifier),
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (enabled) palette.textPrimary else palette.textSecondary,
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = palette.textSecondary,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.card,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.border,
                disabledCheckedTrackColor = palette.accent.copy(alpha = 0.35f),
            ),
        )
    }
}
