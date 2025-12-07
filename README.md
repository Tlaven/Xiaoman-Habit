---

# 🌱 小满 — 习惯追踪 APP

**一款使用 Jetpack Compose 构建的现代化 Android 习惯打卡应用**

“**积微成著，小满则安**。”
小满是一款帮助你培养好习惯的简洁习惯追踪 App，支持每日打卡、连续天数统计、日历视图、趋势图表等功能。

---

# 📱 功能特性

### ✅ **习惯管理**

* 创建 / 编辑 / 删除习惯
* 支持每日打卡
* 自动记录连续天数（Streak）

### 🗓 **日历视图**

* 以月历方式展示每个习惯的打卡情况
* 可快速查看历史完成情况

### 📊 **统计图表**

* 使用 **vico** 绘制趋势折线图
* 展示本月「每日习惯完成率」
* 使用 StateFlow + Compose 实时更新

### 🧩（开发中）

* 📌 **桌面小组件（Glance）**
* 🔔 **提醒通知（AlarmManager）**

---

# 🧭 App 截图（占位）

> 你可以在未来加入应用截图，这里我先留出结构。

```
📱 截图（TODO）
- 主页（习惯列表）
- 日历页
- 统计图表页
```

---

# 🧰 技术栈

### **语言**

* Kotlin

### **UI 框架**

* Jetpack Compose
* Material 3
* Vico（图表）

### **架构 & 状态管理**

* MVVM
* ViewModel
* StateFlow + Flow
* Coroutines

### **数据层（本地存储）**

* Room 2.6.1
* 自定义版本迁移（从旧结构 upgraded 至新版 Habit + CheckIn 表）

### **Android 系统组件**

* Glance（桌面小组件）开发中
* AlarmManager（通知）开发中

---

# 📂 项目结构（Project Structure）

```
com.xiaoman.habit/
│
├── MainActivity.kt                    ← 应用入口 + 主题 + Navigation + BottomBar
│
├── data/
│   ├── entities.kt                    ← Habit、CheckIn、HabitWithCheckIns 实体
│   ├── HabitDao.kt                    ← 数据库 DAO（含 Flow 监听）
│   ├── AppDatabase.kt                 ← Room 数据库 + 1→2 迁移（旧 checkedDates → 新打卡表）
│   └── DatabaseProvider.kt            ← 应用级单例数据库
│
├── ui/
│   ├── navigation/
│   │   └── BottomNavScreen.kt         ← 底部导航（打卡 / 日历 / 统计）
│   │
│   ├── screen/
│   │   ├── HomeScreen.kt              ← 习惯列表 + 打卡 + 长按编辑
│   │   ├── CalendarScreen.kt          ← 日历视图
│   │   └── StatsScreen.kt             ← 图表统计（vico 折线图）
│   │
│   ├── viewmodel/
│   │   ├── HomeViewModel.kt           ← 首页逻辑（StateFlow 单向数据流）
│   │   ├── CalendarViewModel.kt
│   │   ├── StatsViewModel.kt
│   │   └── 对应 Factory 文件
│   │
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt 
│       └── Type.kt
│
└── res/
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

* 多习惯多日期
* 流式监听习惯完成情况
* 连续天数（Streak）自动计算
* 月度完成率统计

### 📌 **统计图表（vico）**

StatsScreen 使用：

* ChartEntryModelProducer
* LineChart.LineSpec
* AxisValueFormatter（格式化百分比与日期）

绘制本月每日完成率折线图。

---

# ▶️ 如何运行

1. 使用 Android Studio（Giraffe+）
2. 克隆仓库：

   ```bash
   git clone https://github.com/你的用户名/小满.git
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
* [ ] 桌面小组件（Glance）
* [ ] 提醒通知（AlarmManager）
* [ ] Dark Mode 自定义
* [ ] 多语言（中文 / 英文）

---

只需要告诉我即可！
