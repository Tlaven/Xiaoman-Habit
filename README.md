# 🌱 小满 — 习惯追踪 APP

**一款使用 Jetpack Compose 构建的现代化 Android 习惯打卡应用**

“**积微成著，小满则安**。”  
小满是一款帮助你培养好习惯的简洁习惯追踪 App，支持每日打卡、连续天数统计、日历视图、趋势图表等功能。

# 📱 功能特性

### ✅ **习惯管理**
- 创建 / 编辑 / 删除习惯
- 支持每日打卡
- 自动记录连续天数（Streak）

### 🗓 **日历视图**
- 以月历方式展示每个习惯的打卡情况
- 可快速查看历史完成情况，支持点击日期跳转到打卡页

### 📊 **统计图表**
- 使用 **vico** 绘制趋势折线图
- 展示本月「每日习惯完成率」
- 使用 StateFlow + Compose 实时更新

### 🧩 **桌面小组件**
- 使用 Glance 实现，支持显示今日打卡完成情况（完成数 / 总习惯数）
- 点击小组件跳转到 App 主页

### 🚧 **开发中**
- 🔔 **提醒通知（AlarmManager）**

---

# 🧭 App 截图示例

<img src="screenshots/cover_screenshot.png" alt="应用图标与封面" width="240"/>

<img src="screenshots/home_screen.png" alt="主页（习惯列表）" width="240"/>

---

# 🧰 技术栈

### **语言**
- Kotlin

### **UI 框架**
- Jetpack Compose
- Material 3
- Vico（图表）
- Glance（桌面小组件）

### **架构 & 状态管理**
- MVVM
- ViewModel
- StateFlow + Flow
- Coroutines

### **数据层（本地存储）**
- Room 2.6.1
- 自定义版本迁移（从旧结构 upgraded 至新版 Habit + CheckIn 表）

### **Android 系统组件**
- Glance（桌面小组件）
- AlarmManager（通知）开发中

---

# 📂 项目结构（Project Structure）

```
com.xiaoman.habit/
│
├── MainActivity.kt                    ← 应用入口 + 主题 + Navigation + BottomBar
│
├── data/                              ← 数据层（Room数据库）
│   ├── entities.kt                    ← Habit、CheckIn、HabitWithCheckIns 实体
│   ├── HabitDao.kt                    ← 所有数据库操作（含Flow实时监听）
│   ├── AppDatabase.kt                 ← Room数据库 + 1→2版本迁移（旧checkedDates→新表）
│   └── DatabaseProvider.kt            ← 应用级单例数据库提供者
│
├── ui/
│   ├── navigation/
│   │   └── BottomNavScreen.kt         ← 底部三个Tab（打卡 / 日历 / 统计）
│   │
│   ├── screen/                        ← 纯UI层（只负责展示，无业务逻辑）
│   │   ├── HomeScreen.kt              ← 首页：习惯列表、打卡、添加、长按编辑/删除
│   │   ├── CalendarScreen.kt          ← 日历视图：月切换 + 每日完成率热力图（真实数据）
│   │   └── StatsScreen.kt             ← 统计页：本月完成趋势折线图（真实数据）
│   │
│   ├── viewmodel/                     ← 业务逻辑层（全部使用StateFlow单向数据流）
│   │   ├── HomeViewModel.kt           ← 首页逻辑 + Factory
│   │   ├── CalendarViewModel.kt       ← 日历逻辑 + Factory
│   │   ├── StatsViewModel.kt          ← 统计逻辑 + Factory
│   │
│   └── theme/
│       ├── Color.kt                   ← 颜色定义
│       ├── Theme.kt                   ← Material3 + 动态颜色 + 深色模式自动适配
│       └── Type.kt                    ← 排版样式
│
└── widget/                            ← 桌面小组件（Glance）
    ├── TodayHabitsWidget.kt           ← 小组件 UI 与数据更新逻辑
    └── TodayHabitsWidgetReceiver.kt   ← 小组件接收器（周期更新）
    └── res/                               ← 资源文件夹（图标、字符串等，系统自动生成，可添加自定义图标）
```

---

# 🧠 核心架构说明

### 📌 **单向数据流（UDF）**
所有页面均通过：
```
ViewModel → StateFlow → Compose UI
```
实现 UI 的实时更新。

### 📌 **Room 数据库设计**
采用双表结构：
```
Habit(id, name, createTime, …)
CheckIn(id, habitId, date)
```
支持：
- 多习惯多日期
- 流式监听习惯完成情况
- 连续天数（Streak）自动计算
- 月度完成率统计
- 绘制本月每日完成率曲线图

---

# ▶️ 如何运行

1. 使用 Android Studio（Giraffe+）
2. 克隆仓库：
   ```bash
   git clone https://github.com/Tlaven/Xiaoman.git
   ```
3. 打开项目
4. 自动安装依赖（Compose、Room、vico 等）
5. 运行即可

---

# 🛠 Roadmap

* [x] 习惯 CRUD
* [x] 打卡与连续天数
* [x] 日历视图
* [x] 统计图表（vico）
* [x] 桌面小组件（Glance）
* [ ] 提醒通知（AlarmManager）
* [ ] Dark Mode 自定义
* [ ] 多语言（中文 / 英文）

---

# ⚠️ 已知问题
- 小组件数据更新可能需手动刷新（未来可添加广播监听）。
- 无网络依赖，一切本地运行。

```