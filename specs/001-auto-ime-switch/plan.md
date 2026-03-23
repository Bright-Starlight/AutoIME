# Implementation Plan: Auto IME Switch for IntelliJ IDEA

**Branch**: `001-auto-ime-switch` | **Date**: 2026-03-23 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-auto-ime-switch/spec.md`

## Summary

开发一个 IntelliJ IDEA 插件，根据光标前的字符类型自动切换输入法。当光标前是中文字符时自动切换到中文输入法，当光标前是英文字符时自动切换到英文输入法。

主要技术方案：
- 使用 `CaretListener` 检测光标位置变化
- 通过平台特定代码（JNA/JNI）实现跨平台IME切换
- 使用 `ConfigurableBase` + `PersistentStateComponent` 实现设置UI和持久化

## Technical Context

**Language/Version**: Kotlin (JVM 17+) |
**Primary Dependencies**: IntelliJ Platform SDK, JNA (Windows/Linux), JNI (macOS) |
**Storage**: IDE Settings XML (auto-ime-switch-settings.xml) |
**Testing**: IntelliJ plugin tests (JUnit) |
**Target Platform**: Windows, macOS, Linux |
**Project Type**: IntelliJ Platform Plugin (Desktop Application) |
**Performance Goals**: IME切换在200ms内完成 |
**Constraints**: 支持 IntelliJ IDEA/PyCharm/WebStorm 2024-2025 |
**Scale/Scope**: 单用户桌面插件 |

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| 检查项 | 状态 | 说明 |
|--------|------|------|
| 语言规范 (VIII) | ✅ 通过 | 规格文档使用中文编写 |

## Project Structure

### Documentation (this feature)

```text
specs/001-auto-ime-switch/
├── plan.md              # 本文件
├── research.md          # Phase 0 输出
├── data-model.md        # Phase 1 输出
├── quickstart.md        # Phase 1 输出
├── contracts/           # N/A (桌面插件无外部接口)
└── tasks.md             # Phase 2 输出 (/speckit.tasks)
```

### Source Code (repository root)

```text
AutoIME/
├── src/main/kotlin/com/autoime/
│   ├── AutoIMEPlugin.kt              # 插件入口
│   ├── ime/
│   │   ├── ImeSwitcher.kt            # IME切换接口
│   │   ├── WindowsImeSwitcher.kt      # Windows实现 (JNA)
│   │   ├── MacOSImeSwitcher.kt        # macOS实现 (JNI)
│   │   └── LinuxImeSwitcher.kt       # Linux实现 (JNA)
│   ├── detection/
│   │   ├── CaretListener.kt           # 光标监听
│   │   ├── CharacterClassifier.kt     # 字符分类
│   │   └── InputContext.kt           # 输入上下文
│   └── settings/
│       ├── AutoIMESettingsConfig.kt   # 设置持久化
│       └── AutoIMESettingsConfigurable.kt # 设置页面
├── src/main/resources/META-INF/
│   └── plugin.xml                    # 插件配置
├── build.gradle.kts                  # Gradle构建配置
└── settings.gradle.kts
```

**Structure Decision**: 单项目结构，Kotlin + Gradle，平台特定实现通过接口抽象

## Complexity Tracking

> 无复杂度违规

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| - | - | - |

## Research Findings Summary

### 1. 光标位置检测
- **方案**: `CaretListener` + `EditorFactory.getEventMulticaster().addCaretListener()`
- **字符获取**: `Document.getCharsSequence().charAt(offset - 1)`
- **拒绝替代**: DocumentListener (无法检测光标移动), 键盘轮询 (不可靠)

### 2. 跨平台IME切换
- **关键发现**: IntelliJ Platform 不暴露IME切换API，需要原生代码
- **Windows**: JNA + Imm32 API
- **macOS**: JNI + Carbon TIS API
- **Linux**: JNA + XKB 或 IBus D-Bus
- **架构**: ImeSwitcher 接口 + 平台特定实现

### 3. 设置UI
- **方案**: `ConfigurableBase` + `PersistentStateComponent`
- **持久化**: `@State` + `@Storage` 注解，XML存储

## Phase 0 & 1 完成

- [x] research.md - 已创建
- [x] data-model.md - 已创建
- [x] quickstart.md - 已创建
- [x] contracts/ - 不适用（桌面插件）
- [x] Agent context - 已更新
- [x] Constitution check - 通过

---

## 下一步

运行 `/speckit.tasks` 生成实现任务列表。
