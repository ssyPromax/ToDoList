# List

一个极简的安卓待办 / 日程 App：上面是今天起 7 天的日程卡片，下面是当天的事项清单。支持深浅色切换、按时间排序、勾选划掉、点按修改/删除/改时间，数据本地持久化，离线可用。

仓库地址：<https://github.com/ssyPromax/ToDoList>

| 浅色 | 深色 |
| --- | --- |
| ![浅色](screenshots/01_home_light.png) | ![深色](screenshots/02_home_dark.png) |

## 功能

**1. 顶部栏**
- 左侧是应用图标 + 名字 `List`；
- 右侧依次是：主题开关（浅色显示月亮 🌙，深色显示太阳 ☀️）、**通知提醒**铃铛、三点菜单（**关于**）；主题切换即时生效并记住选择（未手动切换时跟随系统深色模式）。

**2. 今天 + 后六天的日程**
- 一排横向滑动的方块卡片，每张写清**星期**（周四）和**几月几号**（11月26日），今天/明天/后天用右上角小胶囊额外标注；卡片内还有当天事项预览（最多两条 + 剩余条数）和「N 项 · 完成 M」统计；
- 整页是**同一个纵向滚动容器**：日期卡片、当天清单、未完成汇总一起滚动，向下翻时卡片会跟着收起；卡片行内的左右滑动仍然独立；
- 选中的卡片以反色高亮，选中后卡片行会自动把该卡片滚到可见位置；
- 点击任意卡片，下方清单立刻切换到那天的事项。
- 卡片行最右边还有一张「**日历**」卡片：点开是完整月历，可以给任意日期添加/查看计划；
  有计划的日期下方显示绿点，可左右翻月、可一键「回今天」，点日期即切换下方清单。

**3. 当天待办事项**
- 每项前有勾选框，勾选后整条变灰并加删除线；
- 每条事项都带**完整时间信息**：`11月28日周六 8:00`（几月几号 + 星期 + 小时分钟），跨天也一眼看清；
- 点击事项可打开编辑弹窗：改文字、改具体时间（**小时 / 分钟两条滑动条**，带大号时间预览）、删除整条；
- 列表严格按时间升序排列；
- 右上角绿色 `+` 按钮新建事项，默认时间取「下一个整点」，也总是添加到当前选中的那一天；
- 空列表有占位提示。

**4. 未完成待办事项（汇总）**
- 选中日期的清单下方固定有「未完成待办事项」分区，汇总**所有未完成**的事项（不限日期，日历里给任意日期添加的计划也会出现在这里），按日期 + 时间排序，并显示总条数；
- 直接在汇总区勾选即可完成，条目会立刻从汇总中移除、源日期里的状态同步更新；
- 全部做完时显示「这几天没有未完成的事项」。

**5. 通知提醒**
- 顶栏铃铛 → 通知提醒设置：一个总开关 + 「提前 24 小时 / 提前 30 分钟 / 提前 N 小时（自定义）」三个开关；
- 第三个提前量可自己定：**首次安装默认不提醒**，那一行显示「自定义时间」；
- 点「自定义时间 / 提前 N 小时」那一行弹出 1–24 小时滑动条，确定后显示「提前 N 小时」并立即按新小时数重排提醒；
- 只对**未完成**的事项发送；在截止时间的对应提前量各提醒一次，通知内容包含事项标题和「几月几号 周X 时间」；
- **到点提醒**：事项到达设定时间的那一刻也会再弹一次通知（标题「待办提醒 · 到时间了」），不受上面三个提前量开关影响；
- 打开总开关时按需申请 Android 13+ 通知权限；没有精确闹钟权限时会退化为普通闹钟（±10 分钟窗口）；
- 事项增删改、勾选完成、删除后立即重排所有提醒；重启手机后由 `BOOT_COMPLETED` 自动恢复。
- **收不到提醒时的引导**：首次开启通知、或点设置里的「自启动与通知权限」，会弹出引导窗（显示通知权限状态 + 跳转系统自启动/应用详情 + 「不再提示」）；国产系统需要允许「自启动 / 后台运行」才能准时收到。

**6. 版本更新推送 / 应用内更新**
- App 启动时以及每天一次的后台检查会读取 GitHub Release 最新版本（12 小时节流，同一个版本只提醒一次）；
- 发现新版本时推送通知「List 有新版本 vX.Y.Z」，点按或点「立即更新」进入更新流程；
- 「关于」里也提供**立即更新**按钮：应用内下载 Release 里的 APK → 校验包名 / versionCode / 签名 → 用 FileProvider 打开系统安装器，用户点「更新」即覆盖安装，本地数据保留（首次更新需允许一次「安装未知应用」）；
- 可在「通知提醒 → 版本更新」里单独关闭更新推送（默认开启），与待办提醒总开关互不影响。

**7. 关于 / 检查更新**
- 三点菜单 → 关于：应用图标、版本号、简介、**GitHub 仓库地址**（可点击跳转浏览器）；
- **检查更新**按钮会读取 GitHub Releases 上最新的 release 版本号：一致时提示「已是最新版本」，有新版时显示版本号并给出「前往下载新版本」入口，网络异常/无发布时给出对应提示；
- 版本检查优先走 `releases/latest` 的网页重定向（不消耗 GitHub API 限额），失败再回退到 REST API，避免匿名 60 次/小时限流导致误报。

**8. 数据**
- 使用 `SharedPreferences + JSON` 本地保存，不联网（只有「检查更新」会访问 GitHub API），进程被杀后数据仍在；
- 通知提醒完全本地（AlarmManager + 通知渠道），除系统通知/重启权限外不申请敏感权限。

## 截图

| 通知提醒设置（浅色） | 通知提醒设置（深色） | 到点提醒 |
| --- | --- | --- |
| ![通知设置](screenshots/12_notification_settings.png) | ![通知设置-深色](screenshots/14_notification_settings_dark.png) | ![通知](screenshots/13_notification.png) |

| 自定义提前小时数 |
| --- |
| ![自定义小时](screenshots/18_custom_hours.png) |

| 日历（浅色） | 日历（深色） |
| --- | --- |
| ![日历](screenshots/20_calendar.png) | ![日历-深色](screenshots/21_calendar_dark.png) |

| 未完成汇总（含日历里的远日期） |
| --- |
| ![未完成汇总](screenshots/23_unfinished_all_dates.png) |

| 自定义提前时间（未设置时） |
| --- |
| ![自定义时间默认](screenshots/22_custom_time_default.png) |

| 自启动 / 通知权限引导 |
| --- |
| ![权限引导](screenshots/19_permission_guide.png) |

| 提醒可靠性 | 发送测试提醒 |
| --- | --- |
| ![提醒可靠性](screenshots/24_reminder_reliability.png) | ![测试提醒](screenshots/25_test_reminder.png) |

| 到点提醒 |
| --- |
| ![到点提醒](screenshots/26_due_reminder.png) |

| 版本更新推送 |
| --- |
| ![版本更新推送](screenshots/15_update_push.png) |

| 应用内更新（关于页） | 系统安装器 |
| --- | --- |
| ![立即更新](screenshots/16_update_prompt.png) | ![安装器](screenshots/17_installer.png) |

| 三点菜单 | 关于 |
| --- | --- |
| ![菜单](screenshots/07_menu.png) | ![关于](screenshots/09_about.png) |

| 检查更新 · 已是最新 | 检查更新 · 发现新版本 |
| --- | --- |
| ![已最新](screenshots/09_about.png) | ![有新版本](screenshots/10_update_check.png) |

| 编辑事项 | 时间选择（浅色） | 时间选择（深色） |
| --- | --- | --- |
| ![编辑](screenshots/03_edit_dialog.png) | ![时间-浅色](screenshots/04_time_picker_light.png) | ![时间-深色](screenshots/05_time_picker_dark.png) |

启动器图标（`TO / DO`，天空照片 + 1/128 虚化 + 5% 白蒙版，字色 `#2E2620`，等宽字母按列对齐）：

![应用图标](screenshots/app_icon_512.png)

## 应用图标

由 `photo-wash-icon` 技能生成（默认等宽字体 + 列对齐：`T` 正对 `D`、`O` 正对 `O`，不再左右错位）：

```bash
python tools/make_icons.py
```

`tools/make_icons.py` 是对技能脚本的薄封装，固定参数为 `TO / DO`、虚化 1/128、白蒙版 5%（alpha 13）、4% 行距；产出 `mipmap-mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi/ic_launcher.png`（48/72/96/144/192 px）。界面顶栏图标与启动器图标共用同一个 `@mipmap/ic_launcher` 资源。原始照片只保留在本地 `tools/assets/`（未提交仓库），仓库里只有生成后的图标。

## 技术栈

| 项 | 值 |
| --- | --- |
| 语言 / UI | Kotlin 2.4.21 + Jetpack Compose（Material 3） |
| 构建 | AGP 9.5.3 / Gradle 9.6.0 / JDK 17 字节码 |
| SDK | compileSdk 37.2、targetSdk 37、minSdk 26（Android 8.0+） |
| 依赖 | Compose BOM 2026.11.01 + activity-compose + core-ktx（无第三方网络库） |
| 版本 | versionCode 15 / versionName 1.6.3 |

## 目录结构

```
app/src/main/java/com/dswork/list/
├── MainActivity.kt          # 入口、主题状态、系统栏配色、主界面
├── data/
│   ├── Todo.kt              # 数据模型 + 中文日期文案
│   ├── TodoStore.kt         # SharedPreferences JSON 持久化
│   ├── NotificationPrefs.kt # 通知开关与三个提前量设置
│   └── UpdateChecker.kt     # GitHub Releases 版本检查（HttpURLConnection）
├── notify/
│   ├── NotificationScheduler.kt # AlarmManager 全量重排提醒
│   ├── ReminderReceiver.kt      # 到点弹通知（再次校验未完成）
│   └── BootReceiver.kt          # 重启/应用更新后恢复提醒
└── ui/
    ├── HomeScreen.kt        # 顶栏 / 三点菜单 / 日期卡片 / 事项列表 / 编辑弹窗 / 时间选择器
    ├── NotificationSettingsDialog.kt # 通知设置（总开关 + 三个提前量）
    ├── AboutDialog.kt       # 关于 + 检查更新
    └── theme/Theme.kt       # 深浅两套配色
app/src/main/res/
├── drawable/                # 月亮、太阳、三点、返回、加号、勾、删除、编辑等细线矢量图标
└── mipmap-*/                # 生成的启动器图标
screenshots/                 # 模拟器实拍截图
```

## 构建 / 安装

```bash
# 需要 Android SDK（platform-tools + platform android-37.2 + build-tools 36）
export ANDROID_HOME=~/Android/Sdk        # 或写进 local.properties
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

APK 见 [Releases](https://github.com/ssyPromax/ToDoList/releases)。

## 已验证（Android 16 / API 36 模拟器，1080×2400）

- 启动、深浅色切换、状态栏图标颜色跟随主题；
- 7 天卡片横向滑动、跨月日期（11/30 → 12/1）正确、点击切换日期；
- 事项行日期标签（如 `11月28日周六 8:00`）跨天、跨月均正确；
- 「未完成待办事项」汇总：含选中那天、按日期时间排序、勾选后实时移出并同步源日期状态、计数同步；
- 新建 / 编辑 / 删除事项，改时间后自动重新排序；
- 勾选后划掉并更新「已完成」计数；重启进程后数据、主题均保留；
- 三点菜单（仅「关于」）、关于页与检查更新（GitHub API 返回「无发布 / 已是最新 / 有新版」三种状态均验证）；
- 通知提醒：铃铛 → 设置页开关、Android 13 通知权限申请、开关持久化；v1.3 时实测排出 24h/12h/30m 三个精确闹钟并收到「待办提醒 · 还有 30 分钟」通知；已完成事项不排提醒；
- 自定义提前量：滑块设为 8 小时后，设置页即时显示「提前 8 小时」，`dumpsys alarm` 确认重排为 24h / 8h / 30min 三个精确闹钟；
- 权限引导：开启通知后自动弹出引导窗、「去设置自启动」能跳到系统应用详情、点「不再提示」后重启不再弹、设置里的入口可随时重新打开；
- 提醒可靠性：设置页显示「下一条提醒 / 已排条数」，精确闹钟与电池优化状态实时显示；「发送测试提醒」10 秒内收到「测试提醒 · 通知正常」；Android 12 补充 SCHEDULE_EXACT_ALARM 权限，时间/时区变化后自动重排；
- 到点提醒：把三个提前量全关、只留总开关，事项到点仍会弹出「待办提醒 · 到时间了」（`dumpsys alarm` 确认到点闹钟 window=0、exactAllowReason=policy_permission）；
- 日历：首页卡片行最右出现「日历」卡，点开月历；选 12 月 3 日添加 Meeting 成功，有计划的 12 月 1/2/3 日显示绿点，翻月、「回今天」正常；
- 自定义时间默认值：全新安装时第三行显示「自定义时间」且开关关闭；点按设 8 小时后变成「提前 8 小时」并开启，`dumpsys alarm` 确认排出了 24h / 8h / 30m 三个精确提醒；
- 未完成汇总：在日历里给 12 月 20 日（超出首页 7 天）添加未完成计划后，首页「未完成待办事项」也列出该条并显示日期，计数同步；过去日期的未完成项同样会列出；
- 版本更新推送：临时发布 v1.9.9 后启动 App，实测收到「List 有新版本 v1.9.9」通知，点按可跳转 Release；每日检查闹钟（24h 重复）已注册；临时 Release 验证后已删除；
- 应用内自动更新：临时发布带 APK 的 v1.9.9 后，在「关于」点「立即更新」→ 下载 13 MB 安装包 → 包名/版本/签名校验通过 → 系统安装器弹出 → 点「UPDATE」完成覆盖安装，`dumpsys package` 确认 versionName 变为 1.9.9；临时 Release 验证后已删除；
- 启动器与应用抽屉中的 List 图标正确显示。

---

## 许可证

本项目采用 [GNU General Public License v3.0](LICENSE)（GPL-3.0）。

Copyright (C) 2026 ssyPromax

你可以自由使用、修改和分发本项目的代码；如果你分发修改后的版本，
必须以同样的 GPL-3.0 协议公开源代码。

