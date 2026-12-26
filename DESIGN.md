---
version: alpha
name: "MaiAn BP (脉安)"
colors:
  primary: "#00665C"
  on-primary: "#FFFFFF"
  primary-container: "#C8EFE8"
  on-primary-container: "#002B26"
  secondary-container: "#DDEBE7"
  on-secondary-container: "#122622"
  surface-canvas: "#F6F7F6"
  surface-card: "#FFFFFF"
  surface-subtle: "#ECEFEF"
  surface-high: "#E1E6E4"
  on-surface: "#141A18"
  on-surface-muted: "#4F5A56"
  outline: "#6E7975"
  outline-subtle: "#DDE2DF"
  error-container: "#FDE7E9"
  on-error-container: "#7A121C"
  bp-normal: "#0E6B42"
  bp-normal-bg: "#E2F4EA"
  bp-elevated: "#7D4E00"
  bp-elevated-bg: "#FEF2D6"
  bp-high: "#943A06"
  bp-high-bg: "#FFE8D8"
  bp-critical: "#941625"
  bp-critical-bg: "#FDE0E3"
  bp-low: "#0E4C85"
  bp-low-bg: "#E0EEFD"
  chart-sbp: "#00665C"
  chart-dbp: "#2E5E96"
  chart-hr: "#BA3544"
  dark:
    primary: "#7DD4C6"
    on-primary: "#003731"
    primary-container: "#0A4A43"
    on-primary-container: "#B2F0E5"
    secondary-container: "#273734"
    on-secondary-container: "#D2E6E1"
    surface-canvas: "#0E1211"
    surface-card: "#161B19"
    surface-subtle: "#1E2523"
    surface-high: "#29312E"
    on-surface: "#E4EAE8"
    on-surface-muted: "#9AA6A2"
    outline: "#7D8985"
    outline-subtle: "#262E2B"
    error-container: "#4F1218"
    on-error-container: "#FFD5D8"
    bp-normal: "#7CE0AC"
    bp-normal-bg: "#123424"
    bp-elevated: "#FFD375"
    bp-elevated-bg: "#38290A"
    bp-high: "#FFB385"
    bp-high-bg: "#3F1E0C"
    bp-critical: "#FFA4AE"
    bp-critical-bg: "#45151C"
    bp-low: "#8FC8FF"
    bp-low-bg: "#112D48"
    chart-sbp: "#7DD4C6"
    chart-dbp: "#93C0F5"
    chart-hr: "#FF8C97"
typography:
  display-bp:
    fontFamily: "system-ui, PingFang SC, Roboto, sans-serif"
    fontSize: "48px"
    fontWeight: 700
    lineHeight: 1.0
    letterSpacing: "-0.03em"
    fontFeature: "tnum"
  display-bp-sub:
    fontFamily: "system-ui, PingFang SC, Roboto, sans-serif"
    fontSize: "36px"
    fontWeight: 500
    lineHeight: 1.0
    letterSpacing: "-0.02em"
    fontFeature: "tnum"
  headline-lg:
    fontFamily: "system-ui, PingFang SC, Roboto, sans-serif"
    fontSize: "28px"
    fontWeight: 600
    lineHeight: 1.15
    letterSpacing: "-0.02em"
    fontFeature: "tnum"
  headline-sm:
    fontFamily: "system-ui, PingFang SC, Roboto, sans-serif"
    fontSize: "22px"
    fontWeight: 600
    lineHeight: 1.25
    letterSpacing: "-0.015em"
  title-md:
    fontFamily: "system-ui, PingFang SC, Roboto, sans-serif"
    fontSize: "16px"
    fontWeight: 600
    lineHeight: 1.35
    letterSpacing: "0em"
  body-md:
    fontFamily: "system-ui, PingFang SC, Roboto, sans-serif"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: 1.45
    letterSpacing: "0em"
  label-md:
    fontFamily: "system-ui, PingFang SC, Roboto, sans-serif"
    fontSize: "13px"
    fontWeight: 500
    lineHeight: 1.3
    letterSpacing: "0.01em"
  label-sm:
    fontFamily: "system-ui, PingFang SC, Roboto, sans-serif"
    fontSize: "12px"
    fontWeight: 500
    lineHeight: 1.3
    letterSpacing: "0.01em"
spacing:
  xs: "4px"
  sm: "8px"
  md: "12px"
  lg: "16px"
  xl: "20px"
  2xl: "24px"
  3xl: "32px"
rounded:
  sm: "12px"
  md: "16px"
  lg: "24px"
  xl: "28px"
  full: "9999px"
components:
  hero-card:
    backgroundColor: "{colors.surface-card}"
    borderColor: "{colors.outline-subtle}"
    rounded: "{rounded.lg}"
    padding: "{spacing.xl}"
  metric-tile:
    backgroundColor: "{colors.surface-card}"
    borderColor: "{colors.outline-subtle}"
    rounded: "{rounded.lg}"
    padding: "{spacing.lg}"
  keypad-key:
    backgroundColor: "{colors.surface-subtle}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.md}"
    height: "52px"
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    rounded: "{rounded.full}"
    height: "48px"
  fab-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    rounded: "{rounded.md}"
    size: "56px"
  fab-secondary:
    backgroundColor: "{colors.surface-card}"
    borderColor: "{colors.outline-subtle}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.md}"
    size: "48px"
  bottom-sheet:
    backgroundColor: "{colors.surface-card}"
    rounded: "{rounded.xl}"
    padding: "{spacing.xl}"
---

## Overview

**脉安 BP** 是一款面向日常家庭自测的原生 Android（Material 3 / Jetpack Compose）血压记录应用。设计哲学为 **“医疗级安静与高信噪比”**（Calm Clinical Clarity）：

- 打开首页 **1 秒内** 看清最新血压、当前状态、近期均值与走势。
- 去掉一切冗余说明文案、装饰性徽章和多余边框，让**数字排版、留白与极克制的语义色**承载信息层级。
- 录入优先服务单手高频操作：**大字数字键盘（自动跳格）** 与 **拍照识别（本地 OCR / 大模型 API 双轨）** 并列为核心入口。

## Colors

严格遵循 **80–90% 中性画布原则**：中性表面色（`{colors.surface-canvas}`、`{colors.surface-card}`、`{colors.surface-subtle}`）占据屏幕绝大部分面积，彩色只用于两处——主操作交互（`{colors.primary}`）与临床分级反馈。

- **主色（医疗翠青 `{colors.primary}`）**：仅用于主保存按钮、主 FAB、激活输入边框、选中指示器与收缩压曲线。禁止大面积铺底装饰卡片。
- **中性层次**：画布采用极淡冷灰绿（`#F6F7F6` / `#0E1211`），内容卡片使用纯净表面（`#FFFFFF` / `#161B19`）配 `1px` 极细边框（`{colors.outline-subtle}`），在浅色与深色模式下都能保持清晰边界而不显脏乱。
- **临床分级语义色**：`bp-normal`（正常）、`bp-elevated`（正常高值）、`bp-high`（轻中度偏高）、`bp-critical`（重度/危象）、`bp-low`（偏低）严格限定在**状态胶囊与列表小圆点**内使用，绝不染红整张卡片。
- **图表系列色**：收缩压使用 `{colors.chart-sbp}`，舒张压使用 `{colors.chart-dbp}`，心率叠加线使用 `{colors.chart-hr}`，确保色盲友好与低视觉疲劳。
- **动态主题**：在 Android 12+ 上可无缝映射 Material You 壁纸种子色，原型内提供「翠青 / 晴空 / 柔莓 / 青苔」四套同构 Token。
- **无障碍对比度**：所有正文与辅助文本对比度均满足 **WCAG AA ≥ 4.5:1**（大号显示数字 ≥ 3:1）。

## Typography

采用系统无衬线字体栈（Android 原生 `Roboto` + 中文系统字体 `Noto Sans SC / PingFang SC`），所有血压、心率、时间、百分比和图表刻度必须启用 **等宽数字（`tabular-nums` / `fontFeature: "tnum"`）**，避免数值变化时产生布局抖动。

- **`display-bp`（48px / Bold）** 与 **`display-bp-sub`（36px / Medium）**：仅用于首页最新读数 Hero 卡片中的收缩压与舒张压，形成唯一视觉锚点。
- **`headline-lg`（28px / SemiBold）**：用于趋势页均值、数字键盘输入格与详情页读数。
- **`headline-sm`（22px / SemiBold）**：用于 Top App Bar 页面标题。
- **`title-md`（16px / SemiBold）**：用于列表行主血压数值与弹窗标题。
- **`body-md`（14px / Regular）**：用于正文、按钮文案与表单输入。
- **`label-md`（13px / Medium） / `label-sm`（12px / Medium）**：用于胶囊标签、底部导航和图表刻度。**12px 为全局最小字号红线**。

## Layout

遵循 **4px 基准、8px 节奏** 的移动单列布局，摒弃复杂多栏堆叠：

- **页面水平边距**：统一为 `{spacing.xl}`（`20px`）。
- **区块垂直间距**：一级区块之间为 `{spacing.lg}`（`16px`），卡片内相关元素之间为 `{spacing.md}`（`12px`）或 `{spacing.sm}`（`8px`）。
- **底部留白**：滚动区域底部预留 `112px`，确保最后一条记录不会被右下角双 FAB 遮挡。
- **信息架构**：底部固定 **3 个一级 Tab（概览 / 趋势 / 记录）**，设置收纳于右上角齿轮图标。首页只保留 4 个垂直模块：Hero 最新读数 → 双栏核心指标 → 近 7 日趋势卡片 → 最近 3 条分组列表。

## Elevation & Depth

采用 Material 3 **克制的色调层级 + 极细描边**，拒绝厚重弥散阴影：

- **Level 0（Canvas）**：基础页面底色 `{colors.surface-canvas}`，无阴影、无边框。
- **Level 1（Surface Card）**：Hero 卡片、指标卡片、趋势卡片、分组列表容器统一使用 `{colors.surface-card}` + `1px solid {colors.outline-subtle}`（几乎无阴影：`0 1px 2px rgba(0, 0, 0, 0.03)`）。
- **Level 2（Interactive Chrome）**：底部导航栏使用 `{colors.surface-subtle}` 与顶部 `1px` 分隔线；次级相机 FAB 为 Level 1 描边表面。
- **Level 3（Overlay & Primary FAB）**：主 `+` FAB 与 Modal Bottom Sheet 仅在此层使用明显投影（Sheet 使用 `0 -8px 28px rgba(0, 0, 0, 0.14)` 配合 `rgba(0, 0, 0, 0.42)` 半透明遮罩），引导用户聚焦当前输入任务。

## Shapes

使用严格收敛的 5 档圆角体系，禁止出现 `14px`、`22px` 等散落数值：

- **`rounded.sm`（12px）**：拍照示例缩略图、小型表单输入框。
- **`rounded.md`（16px）**：数字键盘按键、输入值格、双 FAB 按钮、趋势点详情条。
- **`rounded.lg`（24px）**：所有一级内容卡片（Hero、指标 tile、趋势卡、分组列表）。
- **`rounded.xl`（28px）**：Modal Bottom Sheet 顶部两侧圆角。
- **`rounded.full`（9999px）**：分段选择器、搜索栏、状态胶囊、主操作保存按钮、导航激活指示器。

## Components

- **Hero 读数卡片**：纯净 `{colors.surface-card}`，顶部左放单个状态胶囊、右放简短时间；中部放 `display-bp / display-bp-sub` 读数；底部一行精简展示心率、脉压与时段。
- **分组列表卡片**：同一天/月份的多条记录合并在**一张** `rounded.lg` 卡片内，条目间以 `1px solid {colors.outline-subtle}` 细线分隔，禁止每条记录单独浮起成独立阴影盒。
- **数字键盘录入弹窗**：顶部 3 个等宽输入格（高压 / 低压 / 心率），激活态使用 `{colors.primary-container}` 铺底 + `2px solid {colors.primary}` 描边 + 脉冲光标；中间仅保留一行「实时状态胶囊 + 晨/晚/更多」；底部固定 `52px` 高 rounded.md 数字按键，支持自动跳格与物理键盘直输。
- **拍照识别弹窗**：顶部切换「本地 OCR / 大模型 API」；主取景框支持真实上传/拍摄与 3 张 7 段数码管样例测试；识别完成后展示彩色边界框与结果条，**一律通过「填入核对」回到数字键盘确认后再入库**。
- **双 FAB 组合**：主 `+` FAB（`56px`，`{colors.primary}`）在下、次级相机按钮（`48px`，描边 `{colors.surface-card}`）在上，形成清晰的视觉主次。
- **M3 Navigation Bar**：严格 3 项，激活态仅使用 `64×32px` 药丸指示器（`{colors.secondary-container}`），文字为 `label-sm`。

## Do's and Don'ts

- **Do** 让 80% 以上的界面保持中性底色与充足留白，所有数据使用 `tabular-nums`。
- **Do** 每条信息只出现一次，优先用视觉位置与字号代替解释性文字（例如不要同时写“收缩压/舒张压 (mmHg)”和大字数字）。
- **Do** 严格引用 Token 体系内的颜色、圆角、间距和字号，保持浅色与深色模式 WCAG AA ≥ 4.5:1。
- **Do** 将 OCR / 大模型识别结果强制导回人工核对页，绝不静默写入健康数据库。
- **Don't** 在血压录入弹窗中使用滑块（Slider）或密集长表单强迫用户滚动填写。
- **Don't** 在卡片内嵌套卡片、叠加多层投影，或在状态胶囊外再把整张卡片染成红/橙色。
- **Don't** 使用低于 `12px` 的任何文本（包括 SVG 图表坐标刻度）。
- **Don't** 在页面上堆砌与当前任务无关的使用教程、统计说明或多余按钮。
