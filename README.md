# 脉安 BP（MaiAn BP）

极简、离线优先的原生 Android（Kotlin + Jetpack Compose + Material 3）家庭血压记录应用，视觉与组件严格遵循根目录 [DESIGN.md](DESIGN.md)（参考 [google-labs-code/design.md](https://github.com/google-labs-code/design.md) 规范）。

## 核心特性

- **极简 Material 3 界面**：80–90% 中性画布、`1px` 细描边 Level-1 卡片、等宽数字（`tnum`）、**8 套莫奈色彩体系预设主题**（青瓷 / 蔚蓝 / 紫鸢 / 绯樱 / 琥珀 / 松烟 / 青岚 / 藕荷）及深浅色 / Android 12+ 动态取色。
- **极速数字键盘录入**：无滑块、无冗余长表单；内置 **触感震动反馈**（按键/退格/自动跳格/保存确认/异常拒绝）；输完高压 3 位自动跳低压、低压 2 位（首位非 `1`）自动跳心率，实时显示血压分级与脉压差。
- **混合双轨拍照识数（Hybrid OCR）**：
  - **离线默认**：三阶段纯 Kotlin 端侧流水线（无 OpenCV 依赖）—— 自动 EXIF 转正与暗屏反色 + 形态学七段码断笔桥接 → **PaddleOCR PP-OCRv4 Mobile** 检测文本行（4.53 MB）→ **DigitNet v2**（MIT，41 KB，基于 BP Log 15 万血压计七段数码管样本训练）逐位数字识别 + **PP-OCRv4 rec**（10.35 MB）兜底标签与印刷字体，基于 **ONNX Runtime Android 1.32.0**（兼容 16 KB 页大小）。
  - **大模型 API 兜底**：支持 OpenAI 兼容多模态接口（Gemini / 通义千问 VL / OpenAI 等），API Key 通过 Android Keystore AES-GCM 加密存储；本地置信度低时自动切换或一键点击「AI 精识」。
  - 识别结果一律进入数字键盘核对页确认后再入库。
- **趋势图表与医学标准**：支持《中国高血压防治指南 2024（家庭自测 `135/85` / 诊室 `140/90`）》与 `AHA/ACC (130/80)` 切换；提供可点击双折线趋势图（含脉压带、目标虚线、心率叠加）、分级分布占比与晨间/晚间均值对比。
- **按时间段导出（方便询问 AI）**：支持 `7天 / 30天 / 90天 / 全部 / 自定义起止日期`，导出：
  - **AI 分析包（Markdown）**：含统计摘要、明细表与提问模板，支持一键复制或系统分享粘贴给 Gemini / ChatGPT / Claude；
  - **CSV**（UTF-8 BOM，Excel 直开）；
  - **JSON**（结构化数据）；
  - **PDF 复诊单**（原生 `PdfDocument` 生成带矢量折线图的 A4 报告）。
- **早晚测量提醒**：基于 WorkManager 的每日定时提醒，点击通知直达录入页。

## 包体说明（`arm64-v8a`）

- Release APK 约 **61.4 MB**（已针对 Android 15+ 16 KB 页大小做 `.so` 未压缩对齐）：
  - `assets/ocr/`（标准 PP-OCRv4 Mobile 模型 + 字典）：**13.7 MB** 压缩 / **14.9 MB** 原始
  - `libonnxruntime.so`（未压缩 16 KB 对齐）：**34.6 MB**
  - Compose / CameraX / Room / 图标等：**~13 MB**

## 本地构建

```powershell
.\gradlew.bat testDebugUnitTest assembleRelease
```

默认仅构建 `arm64-v8a` ABI。如需自定义签名，可在项目根目录添加 `keystore.properties`（已被 `.gitignore` 忽略）。

## 致谢与协议

- 离线文本检测/识别模型：PaddleOCR PP-OCRv4 Mobile（Apache-2.0）。
- 离线七段数码管单字识别模型：`digitnet-v2.onnx`（MIT，源自 [BP Log / Chakib Belgaid](https://github.com/chakib-belgaid/bp-tracker)，详见 `app/src/main/assets/ocr/LICENSE-BP-LOG.txt`）。

## 免责声明

本应用数据仅保存在本机 Room 数据库（主动启用大模型 API 识别时，当前照片将发送至你配置的接口）。血压分级与 AI 导出提示词仅作日常健康记录参考，不能替代医生面诊与诊断。
