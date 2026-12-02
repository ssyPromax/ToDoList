package com.dswork.list.ui

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.dswork.list.notify.RomSettings
import com.dswork.list.ui.theme.LocalListPalette

/**
 * 提醒可靠性引导：通知权限、精确闹钟、电池优化、自启动。
 * 从系统设置返回时会自动刷新状态。
 */
@Composable
fun PermissionGuideDialog(
    notificationsGranted: Boolean,
    onRequestNotifications: () -> Unit,
    onOpenAutoStart: () -> Unit,
    onDismiss: () -> Unit,
    onDismissForever: () -> Unit,
) {
    val palette = LocalListPalette.current
    val context = LocalContext.current

    // 从系统设置返回后自动刷新状态（每秒轻量检测一次，弹窗关闭即停止）
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            tick++
        }
    }

    val exactOk = remember(tick) { RomSettings.canScheduleExactAlarms(context) }
    val batteryOk = remember(tick) { RomSettings.isIgnoringBatteryOptimizations(context) }
    val exactApplicable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        title = {
            Text(
                text = "让提醒准时送达",
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
            )
        },
        text = {
            Column {
                Text(
                    text = "小米、华为、荣耀、OPPO、vivo 等系统会限制后台或推迟闹钟。下面几项都确认后，提醒才稳定：",
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(14.dp))
                StatusRow(
                    label = "通知权限",
                    value = if (notificationsGranted) "已开启" else "未开启",
                    good = notificationsGranted,
                )
                Spacer(Modifier.height(8.dp))
                if (exactApplicable) {
                    StatusRow(
                        label = "精确闹钟",
                        value = if (exactOk) "已允许" else "未允许，提醒可能延迟",
                        good = exactOk,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                StatusRow(
                    label = "电池优化",
                    value = if (batteryOk) "已忽略" else "未忽略，省电模式可能推迟",
                    good = batteryOk,
                )
                Spacer(Modifier.height(8.dp))
                StatusRow(
                    label = "自启动 / 后台运行",
                    value = "无法自动检测，请手动允许",
                    good = null,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "自启动通常在「设置 → 应用 → List → 权限 / 电池 → 自启动、后台运行、允许后台活动」里；小米还需在「安全中心 → 应用管理 → 权限 → 自启动」中放行。",
                    fontSize = 11.5.sp,
                    color = palette.textSecondary,
                )
                if (!exactOk || !batteryOk) {
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        if (!exactOk) {
                            TextButton(onClick = { RomSettings.openExactAlarmSettings(context) }) {
                                Text("允许精确闹钟", fontSize = 12.sp, color = palette.accent)
                            }
                        }
                        if (!batteryOk) {
                            TextButton(onClick = { RomSettings.requestIgnoreBatteryOptimizations(context) }) {
                                Text("忽略电池优化", fontSize = 12.sp, color = palette.accent)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismissForever) {
                        Text("不再提示", fontSize = 12.sp, color = palette.textSecondary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (notificationsGranted) onOpenAutoStart() else onRequestNotifications()
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
            ) {
                Text(if (notificationsGranted) "去设置自启动" else "开启通知权限")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (notificationsGranted) "知道了" else "稍后",
                    color = palette.textSecondary,
                )
            }
        },
    )
}

@Composable
private fun StatusRow(label: String, value: String, good: Boolean?) {
    val palette = LocalListPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            color = when (good) {
                true -> palette.accent
                false -> palette.danger
                null -> palette.textSecondary
            },
        )
    }
}
