# CodeAtlas · 全栈开发手册

**一个完全离线的全栈开发手册 App：17 个技术栈、52 个主题、52 道自测题、6 个开发者工具，全部装进一个 Jetpack Compose 应用里。**

<p>
  <a href="https://github.com/yanglichuan/CodeAtlas/actions/workflows/android.yml"><img src="https://github.com/yanglichuan/CodeAtlas/actions/workflows/android.yml/badge.svg" alt="Android CI"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-2024.10-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose">
  <img src="https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white" alt="minSdk 26">
  <img src="https://img.shields.io/badge/tests-40%20passed-34D399" alt="tests">
  <img src="https://img.shields.io/badge/network-not%20required-22D3EE" alt="offline">
  <img src="https://img.shields.io/badge/license-MIT-blue" alt="license">
</p>

<p align="center">
  <img src="docs/screenshots/01-home.png" width="300" alt="CodeAtlas 首页">
</p>

## 这是什么

CodeAtlas 把「查手册 → 看示例 → 做自测 → 攒成就」串成一条完整的学习闭环。它不是把网页套个壳，而是一份**内置在安装包里**的结构化知识图谱：

- **内容离线**：`assets/handbook.json` 随包分发，地铁里、飞机上、面试前十分钟都能翻。
- **覆盖广**：Kotlin / Java / Python / JavaScript / TypeScript / Go / Rust / C / C++ / C# / Swift / Dart / PHP / Ruby / SQL / Bash，外加 Git、HTTP、Docker、算法复杂度四篇工程素养。
- **可练手**：每个主题都带语法高亮代码块、要点清单和一道自测题；另有 10 题一轮的闪电测验。
- **有反馈**：XP、等级、连续学习天数、12 个成就徽章，进度用 DataStore 持久化，杀进程也不丢。
- **能干活**：内置 Base64、SHA 哈希、JSON 格式化、正则调试、时间戳转换、颜色对比度六个离线小工具。

## 截图

| 首页仪表盘 | 语言图谱 | 全栈手册 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-home.png" width="240"> | <img src="docs/screenshots/02-home-atlas.png" width="240"> | <img src="docs/screenshots/03-handbook.png" width="240"> |
| **语言详情（3/3 完成）** | **主题正文** | **代码 + 自测** |
| <img src="docs/screenshots/04-language.png" width="240"> | <img src="docs/screenshots/05-topic.png" width="240"> | <img src="docs/screenshots/06-topic-quiz.png" width="240"> |
| **闪电测验** | **答题反馈** | **答题解析** |
| <img src="docs/screenshots/07-quiz.png" width="240"> | <img src="docs/screenshots/08-quiz-question.png" width="240"> | <img src="docs/screenshots/09-quiz-answer.png" width="240"> |
| **Base64 工具** | **SHA-256 摘要** | **成就墙** |
| <img src="docs/screenshots/10-tools-base64.png" width="240"> | <img src="docs/screenshots/11-tools-hash.png" width="240"> | <img src="docs/screenshots/12-profile.png" width="240"> |
| **收藏夹与设置** | | |
| <img src="docs/screenshots/13-profile-settings.png" width="240"> | | |

> 截图来自 Pixel 6 / Android 11 模拟器实机运行，非设计稿。

## 功能

### 学习闭环

| 模块 | 说明 |
| --- | --- |
| 仪表盘 | 等级环、XP 进度、连续天数、今日推荐、语言图谱横向卡片、测验入口 |
| 手册 | 全量搜索（标题 / 摘要 / 要点 / 语言名）、全部 / 语言 / 工程 / 已完成筛选、双列卡片 |
| 语言详情 | 品牌色 Hero、预计时长、完成度、主题列表（完成态 + 收藏态） |
| 主题正文 | 摘要、编号要点、带行号与复制按钮的语法高亮代码块、内联自测 |
| 闪电测验 | 10 题随机抽题、优先覆盖不同主题、COMBO 连击、即时解析、成绩持久化 |
| 工具台 | Base64 / URL 编解码、MD5 / SHA-1 / SHA-256、JSON 格式化、正则分组匹配、Unix 时间戳、HEX ↔ RGB 与 WCAG 对比度 |
| 我的 | 等级与段位、四项统计、12 个成就、收藏夹、主题模式、触感开关、清空进度 |

### 细节

- **语法高亮**：手写零依赖 tokenizer，识别注释、字符串、数字、关键字、函数调用与类型名，支持 17 种语言的方言差异（`#` / `//` / `--` 注释、SQL 关键字大小写不敏感）。
- **渐进式主题**：深色 / 浅色 / 跟随系统三档，深色是默认的「赛博终端」配色；状态栏、导航栏同步切换。
- **动效**：进度环与进度条使用 `animateFloatAsState`，页面切换有淡入 + 轻微位移，Tab 选中色渐变。
- **无网络权限**：`AndroidManifest.xml` 里没有 `INTERNET`，从架构上保证内容与数据都不出设备。

## 技术栈

| 层 | 选型 |
| --- | --- |
| 语言 / UI | Kotlin 2.0.21、Jetpack Compose（BOM 2024.10.01）、Material 3 |
| 架构 | 单 Activity + Navigation Compose、MVVM、手动依赖注入（`AppContainer`） |
| 状态 | `StateFlow` + `collectAsStateWithLifecycle`、`stateIn(WhileSubscribed)` |
| 持久化 | DataStore Preferences，整份进度序列化为单个 JSON 字段，写入在 `edit {}` 内原子完成 |
| 序列化 | kotlinx.serialization（内容与进度共用） |
| 异步 | Coroutines 1.9.0，IO 调度读取 assets |
| 测试 | JUnit4 + coroutines-test，40 个用例覆盖工具函数、学习规则、高亮器、题库与内容完整性 |
| 构建 | AGP 8.7.3 / Gradle 8.11.1 / JDK 17，`minSdk 26`、`targetSdk 35` |

## 架构

```text
app/src/main/java/com/codeatlas/app/
├── MainActivity.kt                 # 边到边、主题同步、全局触感开关
├── MainApplication.kt              # 持有 AppContainer
├── core/
│   ├── common/                     # CodeHighlighter、DispatcherProvider、ViewModel 工厂
│   ├── di/AppContainer.kt          # 手动 DI 契约与默认实现
│   └── tools/DevTools.kt           # 纯函数工具箱（可 JVM 单测）
├── domain/
│   ├── model/                      # Handbook / ProgressState / LearningRules / Achievements
│   ├── repository/                 # HandbookRepository、ProgressRepository 接口
│   └── usecase/QuizBuilder.kt      # 抽题策略
├── data/
│   ├── handbook/                   # assets 读取 + 内存缓存
│   └── progress/                   # DataStore 实现，原子更新
└── ui/
    ├── components/                 # NeonBackdrop、GlowCard、CodeBlock、ProgressRing、底部导航…
    ├── navigation/                 # 类型安全路由 + NavHost
    ├── screens/{home,handbook,quiz,tools,profile}/
    └── theme/                      # 双主题色板、排版、代码配色
```

数据流只有一个方向：`Repository` 暴露 `Flow` → `ViewModel` 组合成 UI State → Compose 渲染；用户操作回到 ViewModel，再落到 Repository。没有全局可变单例，也没有在 Composable 里写业务逻辑。

## 快速开始

环境：JDK 17、Android SDK 35、一台 API 26+ 的设备或模拟器。

```bash
git clone https://github.com/yanglichuan/CodeAtlas.git
cd CodeAtlas

./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 或直接跑测试
./gradlew :app:testDebugUnitTest
```

Release 构建默认开启 R8 与资源压缩（使用 debug 签名，方便本地验证）：

```bash
./gradlew :app:assembleRelease
```

## 测试

```text
DevToolsTest            14  编解码往返、非法输入、SHA-256 已知向量、正则分组与上限、
                            JSON 格式化、时间戳（含毫秒归一）、颜色与对比度
LearningRulesTest        9  等级 / 段位 / 百分比 / 连续天数（同日、次日、断签、空历史）
CodeHighlighterTest      5  文本保真、未闭合字符串、多行、SQL 关键字、空输入
QuizBuilderTest          5  题量、去重优先、上限、答案合法性、空内容
HandbookContentTest      4  语言与主题数量、ID 唯一、每题有代码与解析、品牌色合法
ThemeModeTest / AppResultTest  3
```

`HandbookContentTest` 直接读取 `app/src/main/assets/handbook.json`，所以内容改动一旦破坏结构（重复 ID、答案越界、空代码），CI 会立刻失败。

## 内容格式

```json
{
  "id": "kotlin-nullsafe",
  "title": "空安全与 Elvis",
  "level": "基础",
  "minutes": 8,
  "summary": "Kotlin 把可空性写进类型系统，编译期就能拦住大部分空指针。",
  "points": ["String? 与 String 是不同类型…"],
  "code": { "lang": "kotlin", "content": "val name = user.name ?: \"匿名\"" },
  "quiz": [
    {
      "q": "下列哪种写法在 user.name 为 null 时会抛异常？",
      "options": ["user.name?.length", "user.name!!.length"],
      "answer": 1,
      "explain": "!! 断言非空，一旦为 null 会立即抛出异常。"
    }
  ]
}
```

新增语言只需往 `languages` 数组里加一个对象，UI、搜索、测验、进度统计都会自动接入——没有硬编码的语言列表。

## 设计说明

- **色板**：深色 `#05080F` 画布 + 青色 `#22D3EE` / 紫色 `#A855F7` 双强调色；每门语言有自己的品牌色，用在徽章、进度条与 Hero 光晕上。
- **字体**：正文用系统无衬线，代码与数字用等宽字体，让「工程感」贯穿始终。
- **布局**：单列滚动 + 双列卡片网格；详情页固定底部操作条，正文可滚动，主操作永远在拇指区。
- **无图资源**：所有视觉由 Compose Canvas 绘制（渐变光晕、网格背景、进度环），Release APK 经 R8 后仅 **1.3 MB**。

## Roadmap

- [ ] 学习路径：按「后端 / 前端 / 移动端 / 系统」生成推荐顺序
- [ ] 间隔重复：根据答错记录安排复习提醒（WorkManager）
- [ ] 代码片段收藏夹与导出 Markdown
- [ ] 平板双栏布局与动态配色（Material You）
- [ ] 更多主题：Kubernetes、消息队列、分布式共识

## License

[MIT](LICENSE) © 2026 yanglichuan

内容为学习用途整理，代码示例遵循各语言社区惯例；如有错误欢迎提 Issue 或 PR。
