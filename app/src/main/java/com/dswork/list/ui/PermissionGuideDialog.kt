package com.dswork.list.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dswork.list.ui.theme.LocalListPalette

/**
 * 自启动 / 通知权限引导：国产系统会清理后台导致提醒收不到，
 * 这里一键跳到系统对应的设置页，并提供「不再提示」。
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
                    text = "小米、华为、荣耀、OPPO、vivo 等系统默认会限制后台，App 被清理后就收不到提醒。请确认下面两项：",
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
                StatusRow(
                    label = "自启动 / 后台运行",
                    value = "无法自动检测，请手动允许",
                    good = null,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "自启动通常藏在「设置 → 应用 → List → 权限 / 电池 → 自启动、后台运行、允许后台活动」，打开后才能按时收到提醒。",
                    fontSize = 11.5.sp,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(6.dp))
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
