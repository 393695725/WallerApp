# WallerApp（账户记录）

个人记账 Android 应用：记录账户收支与账户间转账，按账户与时间范围汇总统计。

- 包名：`com.wallerapp`
- 版本：`1.0.0`（versionCode 1）
- SDK：minSdk 21 / targetSdk 33 / compileSdk 33
- 语言与构建：Java 8，Gradle 7.4.2（AGP），单模块（root-module）
- 技术栈：AndroidX（AppCompat / Material / RecyclerView / Navigation）、Room 2.5.2（本地 SQLite）、ViewModel + LiveData、MPAndroidChart v3.1.0、ViewBinding

## 页面与功能

底部导航共 5 个页面：记录、所有记录、统计、设置、关于。

### 记录（Record）

| 区块 | 功能 |
|---|---|
| 增量记录 | 录入一笔收入或支出：年月、账户、分类、金额、备注 |
| 资产转移 | 从一个账户转入另一个账户：年月、转出账户、转入账户、金额、备注；两端账户不能相同 |
| 全量记录 | 录入某账户某月末的实际余额，系统与当前计算余额比对，差额自动记为收入或支出；当月已有全量记录会被替换 |
| 最近记录 | 展示最近 10 条流水 |

- 金额输入单位为元，数据库以分存储。
- 日期选择器按「年 + 月」选择（`YearMonthPicker`）。

### 所有记录（All Records）

- 表格列：年月、账户、类型、金额、操作；表格可横向滚动。
- 筛选：按账户、按类型（全部 / 收入 / 支出 / 转账）。
- 排序：从新到旧、从早到晚、金额大到小、金额小到大。
  - 时间排序先按业务年月 `ym`（降序或升序），同一业务月内再按录入时间 `createdAt`（时分秒）排序，`id` 作为同毫秒兜底。
- 分页：每页 10 / 20 / 50 / 100 条，显示总条数与页码。
- 编辑：收入/支出记录可修改金额、类型、账户、年月、分类、备注。
- 删除：带确认弹窗。
- 转账记录展示为「转账」，金额蓝色，分类行显示「→ 转入账户」；不提供编辑入口（可删除后重新添加）。

### 统计（Stats）

- 顶部汇总三张卡片（总收入 / 总支出 / 净资产）始终展示**全部时间**数据。
- 其下一行为**筛选范围**汇总（标注「非全部」），展示当前时间范围的总收入 / 总支出 / 净资产。
- 时间范围：近 3 个月（默认）、近 6 个月、近 12 个月、近 24 个月、自定义（1–12 个月）、全部；选择会持久化。
- 图表按下述顺序展示：

| 顺序 | 模块 | 说明 |
|---|---|---|
| 1 | 资产趋势图 | 折线 / 柱状可切换；X 轴始终按当前时间范围；Y 轴数值按「跟随范围」开关取范围累计或全量累计 |
| 2 | 收入支出图 | 柱状 / 折线可切换；支持全部 / 仅收入 / 仅支出筛选；始终跟随时间范围 |
| 3 | 收支构成 | 环形饼图，按分类展示收入构成或支出构成（可切换） |
| 4 | 账户分布图 | 环形饼图，展示余额为正的账户分布 |
| 5 | 每个账户金额 | 列表展示每个账户的余额与占比 |
| 6 | 年度净资产 | 列表展示每年的净增减 |

- 「跟随范围」开关：资产趋势、收支构成、账户分布、每个账户金额、年度净资产各一个；默认不勾选（显示全部时间），开关状态持久化。
- 图表点击数据点显示金额气泡（饼图气泡固定在右上角并带指引线）。
- 深色模式下图表文字颜色自动适配。

### 设置（Settings）

- 账户管理：新增、重命名、删除、上移/下移排序。
- 分类管理：新增、重命名、删除；分类类型分为通用 / 仅收入 / 仅支出。
- 深色模式开关。

### 关于（About）

版本与作者信息，文案位于 `res/values/about.xml`。

## 数据模型（Room）

数据库名 `waller_db`，当前版本 `2`（v1→v2 新增 `toAccountId` 列，使用 `MIGRATION_1_2` 迁移）。

| 表 | 字段 |
|---|---|
| `accounts` | `id`、`name`、`sortOrder` |
| `categories` | `id`、`name`、`type` |
| `flow_records` | `id`、`accountId`、`ym`（`yyyy-MM`）、`type`（1 收入 / 2 支出 / 3 转账）、`amount`（分）、`source`（1 增量 / 2 全量 / 3 转账）、`toAccountId`（转账目标账户，可空）、`categoryId`（可空）、`note`、`createdAt`（毫秒时间戳） |

计算口径：

- **账户余额**：由流水推导，等于该账户所有流水的 `signedAmountFor(accountId)` 之和；转账对转出账户计 `-amount`、对转入账户计 `+amount`、对其它账户计 0。
- **增量记录**：直接写入一笔流水。
- **全量记录**：差额 = 录入余额 − 当前计算余额，差额为正记收入、为负记支出。
- **资产转移**：一笔流水同时体现两端账户变动，**不计入总收入/总支出，也不影响净资产**。
- **净资产**：总收入 − 总支出（转账不参与）。
- `createdAt` 以毫秒精度记录录入时间（含时分秒）；列表显示只显示业务年月 `ym`。

## 工程结构

```
src/main/java/com/wallerapp/
├── MainActivity.java              底部导航 + NavHost
├── data/
│   ├── AppDatabase.java           Room 数据库与迁移
│   ├── entity/                    Account / Category / FlowRecord
│   └── dao/                       AccountDao / CategoryDao / FlowRecordDao
├── model/                         StatsResult / StatsBundle
├── viewmodel/                     Record / AllRecords / Stats / Account / Category
├── ui/
│   ├── record/                    RecordFragment（录入：增量/转账/全量）
│   ├── allrecords/                AllRecordsFragment（分页列表、筛选、编辑、删除）
│   ├── stats/                     StatsFragment、AmountMarkerView（图表）
│   ├── settings/                  SettingsFragment（账户/分类/深色模式）
│   └── about/                     AboutFragment
├── adapter/                       RecordAdapter / RecentAdapter / AccountAdapter / CategoryAdapter
└── util/                          DateUtil / MoneyUtil / StatsUtil / ThemeUtil / YearMonthPicker
```

## 持久化偏好

统计页使用 `SharedPreferences`（文件 `stats_prefs`）保存：

- 时间范围选择（spinner 位置）
- 自定义月数
- 5 个「跟随范围」开关状态（`follow_trend`、`follow_cat`、`follow_acc_pie`、`follow_acc_list`、`follow_yearly`）

## 构建与运行

用 Android Studio 直接打开项目根目录同步运行；或使用 Gradle：

## 📄 许可证

MIT License - 详见LICENSE文件

## 📞 联系方式

如有问题或建议，请通过以下方式联系：
- 项目地址：[GitHub Repository]
- 问题反馈：[Issue Tracker]