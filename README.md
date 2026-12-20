# XPluginInstrumentDriveModeZh

> 小鹏 **D55** 仪表盘「动力模式」中文化 Xposed 模块 —— 让仪表顶部的 `NORMAL` / `SPORT` / `ECO` 变成 **标准 / 运动 / 经济**。

![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)
![Platform](https://img.shields.io/badge/platform-Android%207.0%2B-3ddc84.svg)
![Framework](https://img.shields.io/badge/Xposed-LSPosed-ff69b4.svg)
![Scope](https://img.shields.io/badge/scope-com.xiaopeng.instrument-important.svg)

本项目只做一件事：在仪表盘进程 `com.xiaopeng.instrument` 内，把动力模式文案替换为中文。
**不修改车控逻辑、不改动系统分区、不联网**，卸载后立即恢复原样。

---

## ✨ 功能特性

- 仪表顶部动力模式文案由英文切换为中文，覆盖 D55 全部常见模式
- 只 hook 一个方法（`CommonView#updateDrivingMode`），作用域严格限定在仪表进程
- 未识别的文案原样保留，不影响仪表正常显示
- 全链路异常兜底：Hook 内部任何异常都被捕获并记录，不会把仪表进程带崩
- 支持 Logcat + 滚动文件双通道日志，方便定位车机软件版本差异

## 📸 效果展示

| 经济模式 | 标准模式 | 运动模式 |
| :---: | :---: | :---: |
| <img src="docs/images/second_001.png" width="260" /> | <img src="docs/images/second_002.png" width="260" /> | <img src="docs/images/second_003.png" width="260" /> |

| 单踏板模式 | 舒适模式 |
| :---: | :---: |
| <img src="docs/images/second_004.png" width="390" /> | <img src="docs/images/second_005.png" width="390" /> |

## 🔄 文案映射表

| 仪表原文 | 显示为 |
| --- | --- |
| `NORMAL` / `STANDARD` | 标准 |
| `ECO` / `ECONOMIC` | 经济 |
| `SPORT` | 运动 |
| `SPORT+` | 运动+ |
| `COMFORT` | 舒适 |
| `ADAPTIVE` | 自适应 |
| `OFFROAD` | 越野 |
| `BOOST` | 超增压 |
| `TUNING` / `GEEK` | 极客 |
| `X-PEDAL` | 单踏板 |
| `SNOW` | 雪地 |
| `MUD` | 泥地 |
| `SAND` | 沙地 |
| 其它 | 保持原文，并打印一条日志 |

> 映射表位于 `modules/instrument` 的 `ImplDriveModeTextManager`，新增车型文案只需加一行 `when` 分支。

## 🧩 工作原理

```mermaid
flowchart LR
    A["仪表进程 Application.onCreate"] --> B["按包名装载模块 + 初始化 Koin"]
    B --> C["Hook CommonView#updateDrivingMode(int)"]
    C --> D["afterHook 读取 mDrivingModeIv.text"]
    D --> E{"命中映射表?"}
    E -- 是 --> F["写回中文文案"]
    E -- 否 --> G["保持原文 + 记录日志"]
```

1. `assets/xposed_init` 声明入口 `XposedMain`
2. Hook `Application#onCreate`，仅当包名为 `com.xiaopeng.instrument` 时才继续装载（其它进程直接放行）
3. 在 `com.xiaopeng.instrument.widget.CommonView#updateDrivingMode` 的 **after** 阶段读取字段 `mDrivingModeIv`（`TextView`），替换其 `text`
4. 只改 `TextView` 的显示文本，不触碰任何业务数据与状态

## 📱 适配与兼容性

| 项目 | 说明 |
| --- | --- |
| 适配车型 | 小鹏 D55 |
| 仪表包名 | `com.xiaopeng.instrument` |
| Hook 目标 | `com.xiaopeng.instrument.widget.CommonView#updateDrivingMode(int)` |
| 目标字段 | `mDrivingModeIv` (`TextView`) |
| 运行环境 | 已 Root 并安装 LSPosed（Xposed API 82，`xposedminversion 54+`） |
| 模块 minSdk | 24（Android 7.0） |

> [!NOTE]
> 车机软件版本升级后，若类名或字段名发生变化，模块会自动跳过并打印日志，**不会导致仪表异常**。
> 遇到失效请附上 `[XPluginDriveModeZh]` 的日志反馈。

## 🚀 安装与使用

1. 从 [Releases](../../releases) 下载最新的 `XPluginInstrumentDriveModeZh-*.apk`，或自行构建
2. 安装到车机：

   ```bash
   adb install -r XPluginInstrumentDriveModeZh-1.0.0-20260101.apk
   ```

3. 打开 **LSPosed** → 模块 → 启用「动力模式中文」
4. **作用域只勾选**「仪表盘」（`com.xiaopeng.instrument`）
5. 重启车机（或结束仪表进程让模块重新装载）
6. 切换动力模式，仪表顶部文案应为中文

> 本模块没有 Activity，安装后不会出现桌面图标，请在 LSPosed 模块列表中查看。

## 🔨 从源码构建

**环境要求**

- JDK 21
- Android SDK Platform 37（`compileSdk = 37`）
- Gradle Wrapper 9.9.3（随仓库提供）
- AGP 9.5.3 / Kotlin 2.5.0

**调试构建**

```bash
./gradlew :app:assembleDebug
```

输出：`app/build/outputs/apk/debug/XPluginInstrumentDriveModeZh-<versionName>-<versionCode>-debug.apk`

**发布构建**

发布包需要签名密码，二者任选其一：

- 在根目录 `local.properties` 中配置（该文件不入库）：

  ```properties
  build.release.name=1.0.0
  build.release.code=1
  build.release.password=你的签名密码
  ```

- 或使用环境变量：`BUILD_RELEASE_NAME` / `BUILD_RELEASE_CODE` / `BUILD_RELEASE_PASSWORD`

```bash
./gradlew :app:assembleRelease
```

> 未配置版本号时，`versionCode` 默认取当天日期（`yyyyMMdd`），`versionName` 默认 `1.0.0`。
> 缺失 release 密码时构建会 **直接失败**，避免走到签名步骤才报错。
> 仓库内置 `app/app.jks` 仅供 debug 签名使用。

## 🗂 项目结构

```
.
├── app/                       # Xposed 入口、Koin 依赖注入、日志框架
│   └── src/main/
│       ├── assets/xposed_init # 模块入口类声明
│       ├── res/values/strings.xml
│       └── keepRules/         # R8 规则与混淆字典
├── modules/instrument/        # 仪表进程内的 Hook 实现与文案映射
├── buildSrc/                  # 版本号/签名密码等构建属性逻辑
├── docs/images/               # README 截图
└── gradle/libs.versions.toml  # 版本目录
```

### 核心类一览

| 类 | 职责 |
| --- | --- |
| `XposedMain` | 模块入口，按包名分发到具体模块 |
| `InstrumentApplicationOnCreateCompletableOnSubscribe` | 仪表进程的模块装载与 Koin 注册 |
| `CommonViewUpdateDrivingModeCompletableOnSubscribe` | Hook `updateDrivingMode` 并替换文案 |
| `ImplDriveModeTextManager` | 英文 → 中文映射表 |
| `LoggerManagerInitOnSubscribe` | Logback 日志初始化（Logcat + 文件） |

## 🧾 日志排查

- **Logcat**：过滤关键字 `[XPluginDriveModeZh]`

  ```bash
  adb logcat | grep XPluginDriveModeZh
  ```

- **文件日志**（需 root）：

  ```
  /data/cache/xplugin/com.xiaopeng.instrument/logs/drive_mode
  ```

- 未命中映射表时会打印：`ImplDriveModeTextManager:translate value=null text=XXX`
  —— 把这条日志里的原文加进映射表即可。

## ❓ FAQ

**Q：装上后仪表还是英文？**
A：确认三件事：模块已启用、作用域勾选了 `com.xiaopeng.instrument`、仪表进程已重启（模块只在 `Application.onCreate` 装载一次）。

**Q：会不会影响 OTA / 车机保修？**
A：模块不修改系统分区，仅以 Xposed 模块方式在运行时注入；关闭或卸载模块后行为完全恢复。是否影响保修请以厂商政策为准。

**Q：能否支持其它小鹏车型？**
A：先抓 `[XPluginDriveModeZh]` 日志确认包名、类名与字段名，再调整 `CommonViewUpdateDrivingModeCompletableOnSubscribe` 中的 Hook 目标即可。

**Q：文案想改成别的（比如英文缩写）？**
A：直接改 `ImplDriveModeTextManager` 里的映射表，重新构建安装。

## ⚠️ 免责声明

- 本项目为个人兴趣开发，**与厂商无关，非官方产品**
- 仅用于学习与研究 Android Hook 技术
- 修改车机存在风险，请自行评估并承担后果；**严禁在行驶过程中操作**
- 请遵守当地法律法规及车辆软件许可协议，不得用于商业分发

## 📄 License

```
Copyright 2026 OpenXpeng

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0
```

详见 [LICENSE](LICENSE)。
