# 钝器开工 / BluntForge

> 允许第一版粗糙，先干了再说。

一款专注计时与计划管理的 Android 应用，帮助记录每天的「开工」时间、管理待办任务、回顾每日产出。

## 功能

- ⏱ **专注计时** — 开始任务、计时、暂停、完成一条龙，支持复工
- 🏷️ **标签系统** — 按文件夹组织标签，完成时标记所属类别
- 📋 **计划清单** — 多文件夹管理任务列表，支持置顶、完成、移动、删除
- 📊 **每日回顾** — 按标签统计每日投入时间，查看最快/最长任务
- 🌐 **多语言** — 中文、English、日本語、한국어
- 🎨 **多主题** — 6 种背景主题（温暖纸色、鼠尾草绿、雾蓝、深蓝灰、午夜蓝、低饱和蓝绿）
- 🔥 **连续打卡** — 每日任务完成自动累计 streak

## 技术栈

- **语言**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **数据库**: Room (KSP)
- **导航**: Navigation Compose (状态驱动)
- **最低 SDK**: 27
- **目标 SDK**: 35

## 构建

```bash
./gradlew assembleDebug
```

APK 输出位置：`app/build/outputs/apk/debug/app-debug.apk`

## 项目结构

```
com.bluntforge.app/
├── BluntForgeApp.kt          # Application，初始化数据库和预设数据
├── MainActivity.kt           # 单 Activity，edge-to-edge 布局
├── data/
│   ├── AppDatabase.kt        # Room 数据库（5 张表）
│   ├── SeedData.kt           # 首次启动预设标签和文件夹
│   ├── dao/                  # 5 个 DAO 接口
│   └── models/               # 5 个 Room Entity
├── manager/
│   └── LocalizationManager   # 语言、字体、主题状态管理
└── ui/
    ├── navigation/           # 状态驱动的路由
    ├── screens/              # 所有界面 Composable
    └── theme/                # 主题色、字体、Typography
```

## 其他

iOS 版本：[blunt-begin](https://github.com/Revali2016/blunt-begin)
