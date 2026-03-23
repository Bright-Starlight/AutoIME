# Tasks: Auto IME Switch for IntelliJ IDEA

**输入**: 来自 `/specs/001-auto-ime-switch/` 的设计文档
**前置条件**: plan.md, spec.md, research.md, data-model.md

## 路径约定

基于 plan.md 的项目结构：

```text
AutoIME/
├── src/main/kotlin/com/autoime/
│   ├── AutoIMEPlugin.kt
│   ├── ime/
│   │   ├── ImeSwitcher.kt
│   │   ├── WindowsImeSwitcher.kt
│   │   ├── MacOSImeSwitcher.kt
│   │   └── LinuxImeSwitcher.kt
│   ├── detection/
│   │   ├── CaretListener.kt
│   │   ├── CharacterClassifier.kt
│   │   └── InputContext.kt
│   └── settings/
│       ├── AutoIMESettingsConfig.kt
│       └── AutoIMESettingsConfigurable.kt
├── src/main/resources/META-INF/
│   └── plugin.xml
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Phase 1: 初始化 (项目初始化)

**目的**: 创建项目结构并初始化 Gradle 构建

- [x] T001 创建目录结构（按 plan.md）: `src/main/kotlin/com/autoime/`, `src/main/resources/META-INF/`
- [x] T002 [P] 创建 `build.gradle.kts`，包含 IntelliJ Platform Gradle Plugin、Kotlin JVM 17+、JNA 依赖
- [x] T003 [P] 创建 `settings.gradle.kts` 和插件配置
- [x] T004 创建 `src/main/resources/META-INF/plugin.xml`，包含插件元数据和扩展注册

**检查点**: 项目结构就绪，Gradle 构建成功

---

## Phase 2: 基础 (阻塞前置条件)

**目的**: 所有用户故事依赖的核心基础设施

**⚠️ 关键**: 此阶段完成前不得开始任何用户故事工作

### 实体定义

- [x] T005 [P] 在 `src/main/kotlin/com/autoime/detection/CharacterClassifier.kt` 中创建 `CharacterType` 枚举 (CHINESE, ENGLISH, OTHER)
- [x] T006 [P] 在 `src/main/kotlin/com/autoime/ime/ImeSwitcher.kt` 中创建 `IMEMode` 枚举 (CHINESE, ENGLISH)
- [x] T007 [P] 在 `src/main/kotlin/com/autoime/detection/InputContext.kt` 中创建 `InputContext` 类，包含 charBeforeCursor、charType、offset、timestamp
- [x] T008 在 `src/main/kotlin/com/autoime/ime/ImeSwitcher.kt` 中创建 `ImeSwitcher` 接口，包含 switchToChinese()、switchToEnglish()、getCurrentMode()

### 字符分类 (FR-002)

- [x] T009 [P] [US1] [US2] 在 `src/main/kotlin/com/autoime/detection/CharacterClassifier.kt` 中实现 `CharacterClassifier.classify(char)`
  - CHINESE: U+4E00 到 U+9FFF (CJK 统一表意文字)
  - ENGLISH: A-Z, a-z (ASCII 字母)
  - OTHER: 其他所有字符
- [x] T009b [P] [US1] [US2] 为 `CharacterClassifier` 添加单元测试，验证中文字符、英文字符、数字、符号的正确分类

### 核心插件基础设施

- [x] T010 在 `src/main/kotlin/com/autoime/AutoIMEPlugin.kt` 中创建 `AutoIMEPlugin` 类
  - 实现插件入口处理器
  - 通过 EditorFactory.getEventMulticaster() 注册 CaretListener
  - 处理插件生命周期（初始化、销毁）

**检查点**: 基础就绪 - 所有用户故事可以继续

---

## Phase 3: 用户故事 1 - 中文输入法自动切换 (优先级: P1) 🎯 MVP

**目标**: 当光标前是中文字符时，系统自动激活中文输入法

**独立测试**: 将光标置于中文字符后，验证50毫秒内激活中文IME

### 核心实现

- [x] T011 [P] [US1] 在 `src/main/kotlin/com/autoime/ime/WindowsImeSwitcher.kt` 中创建 `WindowsImeSwitcher`（使用 JNA + Imm32）
- [x] T012 [P] [US1] 在 `src/main/kotlin/com/autoime/ime/MacOSImeSwitcher.kt` 中创建 `MacOSImeSwitcher`（使用 JNI + Carbon TIS）
- [x] T013 [P] [US1] 在 `src/main/kotlin/com/autoime/ime/LinuxImeSwitcher.kt` 中创建 `LinuxImeSwitcher`（使用 JNA + XKB）

### 检测与决策逻辑

- [x] T014 [US1] 在 `src/main/kotlin/com/autoime/detection/CaretListener.kt` 中实现 `AutoIMECaretListener.caretPositionChanged()`
  - 通过 Document.getCharsSequence().charAt(offset - 1) 获取光标前的字符
  - 处理 offset == 0（文档开头 → 默认英文）
  - 调用 CharacterClassifier.classify()
- [x] T015 [US1] 在 `CaretListener` 中实现 IME 决策逻辑：当 charType 为 CHINESE 时 → 调用 imeSwitcher.switchToChinese()

### 边界情况 (US1)

- [x] T016 [US1] 处理"混合内容" - 当光标位于标点符号后，查看前一个有意义的字符（假设4）
- [x] T017 [US1] 处理"基于选区的光标" - 检测选区边缘的字符

**检查点**: 中文IME切换工作正常，已在三个平台上测试

---

## Phase 4: 用户故事 2 - 英文输入法自动切换 (优先级: P1)

**目标**: 当光标前是英文字母时，系统自动激活英文输入法

**独立测试**: 将光标置于英文字母后，验证50毫秒内激活英文IME

### 实现

- [x] T018 [US2] 扩展 `AutoIMECaretListener` 处理 ENGLISH 字符类型 → 调用 imeSwitcher.switchToEnglish()

### 边界情况 (US2)

- [x] T019 [US2] 处理"文档开头时的光标" - offset == 0 时默认为英文
- [x] T020 [US2] 处理"不可编辑区域" - 在只读文件或差异视图中跳过IME切换

**检查点**: 英文IME切换正常工作，US1 和 US2 一起运行

---

## Phase 5: 用户故事 3 - 启用/禁用开关 (优先级: P2)

**目标**: 用户可以通过IDE设置界面开启或关闭自动切换功能

**独立测试**: 关闭功能验证无自动切换；开启功能验证自动切换恢复

### 设置UI

- [x] T021 [P] [US3] 在 `src/main/kotlin/com/autoime/settings/AutoIMESettingsConfigurable.kt` 中创建 `AutoIMESettingsConfigurable`
  - 扩展 `ConfigurableBase<AutoIMESettingsConfig>`
  - 创建带启用/禁用复选框的UI
- [x] T022 [P] [US3] 在 `plugin.xml` 中的 extensions 下注册 `configurable`

### 设置集成

- [x] T023 [US3] 修改 `AutoIMECaretListener`，在切换前检查 `AutoIMESettingsConfig.isEnabled()`
- [x] T024 [US3] 当 IME 切换失败时通过 `ImeSwitcher` 添加 IDE 通知 (FR-010)

**检查点**: 启用/禁用开关通过 IDE Preferences 工作正常

---

## Phase 6: 用户故事 4 - 偏好设置持久化 (优先级: P2)

**目标**: 用户偏好设置在IDE重启后被记住

**独立测试**: 禁用功能，重启IDE，验证功能保持禁用状态

### 持久化实现

- [x] T025 [P] [US4] 在 `src/main/kotlin/com/autoime/settings/AutoIMESettingsConfig.kt` 中创建 `AutoIMESettingsConfig`
  - 实现 `PersistentStateComponent<AutoIMESettingsConfig>`
  - 使用 `@State(name = "AutoIMESettings", storages = @Storage("auto-ime-switch-settings.xml"))`
  - 字段: enabled (Boolean, 默认 true)
- [x] T026 [P] [US4] 在 `plugin.xml` 中注册 `applicationService`

### 验证

- [ ] T027 [US4] 验证设置在IDE重启后正确持久化 (SC-005: 100% 持久化)

**检查点**: 所有设置正确持久化

---

## Phase 7: 收尾与跨领域问题

**目的**: 影响多个用户故事的改进

- [x] T028 [P] 使用正确的插件元数据更新 `plugin.xml`: 名称、版本、供应商、描述
- [x] T029 [P] 添加 `switchDelayMs` 设置（data-model: UserPreferences）用于可配置延迟
- [ ] T030 处理"多个IDE窗口" - 设置独立应用于每个IDE实例
- [ ] T031 性能验证 - 确保IME切换在50毫秒内完成，输入延迟不超过5毫秒 (SC-002, SC-003, FR-008)
  - **明确验收标准**: 切换延迟必须可测量且 <5ms (FR-008)
  - **测试方法**: 记录光标移动时间戳和IME切换完成时间戳，计算差值
- [ ] T031b [P] 添加集成测试验证 IME 切换实际生效 - 在光标移动后检测输入法状态变化
- [x] T031c [P] [FR-007] 添加跨IDE版本验证任务 - 确保插件在 IntelliJ IDEA、PyCharm、WebStorm 2024 和 2025 版本上正确安装
  - 验证 `plugin.xml` 中的 `idea-version` 元素覆盖 2024-2025
  - 使用 IntelliJ Platform Gradle Plugin 的 `runIde` 任务测试
- [x] T031d [P] 添加防抖机制 - 实现光标移动事件的节流/防抖，避免快速移动时频繁切换 (FR-008)
  - 实现防抖窗口（如 16ms，约一帧）
  - 确保 IME 切换不会导致输入闪烁或延迟
- [x] T031e [P] 添加切换事件日志 - 记录每次 IME 切换的时间戳、原因、结果，用于 SC-001 (90%免手动切换) 验证
  - 日志应包含: timestamp, source (CARET_MOVE/TEXT_CHANGE), targetMode, success
- [x] T032 [P] 为 JUnit 测试创建基本 Gradle 测试任务配置

---

## 依赖关系与执行顺序

### 阶段依赖

| 阶段 | 依赖 | 阻塞 |
|------|------|------|
| Phase 1: 初始化 | 无 | Phase 2 |
| Phase 2: 基础 | Phase 1 | 所有用户故事 |
| Phase 3-6: 用户故事 | Phase 2 | 最终阶段 |
| Phase 7: 收尾 | 所有US完成 | - |

### 用户故事依赖

| 故事 | 优先级 | 依赖 | 可并行 |
|------|--------|------|--------|
| US1: 中文切换 | P1 | 基础 | US2 (同一基础) |
| US2: 英文切换 | P1 | 基础 | US1 |
| US3: 启用/禁用 | P2 | 基础 | US1, US2, US4 |
| US4: 持久化 | P2 | 基础 | US1, US2, US3 |

### 每个用户故事内部

- 基础实体 (T005-T008) 先于故事特定实现
- 平台特定实现 (T011-T013) 可并行运行
- 边界情况处理在核心逻辑之后

---

## 并行机会

### 基础阶段内（全部可并行）

```bash
T005: 创建 CharacterType 枚举
T006: 创建 IMEMode 枚举
T007: 创建 InputContext 类
T008: 创建 ImeSwitcher 接口
```

### US1 内（平台实现可并行）

```bash
T011: WindowsImeSwitcher (Windows)
T012: MacOSImeSwitcher (macOS)
T013: LinuxImeSwitcher (Linux)
```

### US3-US4 内（设置可并行）

```bash
T021: AutoIMESettingsConfigurable (UI)
T022: plugin.xml 注册
T025: AutoIMESettingsConfig (持久化)
T026: plugin.xml 服务注册
```

---

## 实施策略

### MVP 优先（仅 US1）

1. 完成 Phase 1: 初始化
2. 完成 Phase 2: 基础
3. 完成 Phase 3: 用户故事 1（仅中文切换）
4. **停止并验证**: 在 Windows/macOS/Linux 上测试
5. 如果就绪则部署/演示

### 增量交付

1. 初始化 + 基础 → 基础就绪
2. 添加 US1 → 测试 → 部署 (MVP - 中文切换)
3. 添加 US2 → 测试 → 部署（中文 + 英文切换）
4. 添加 US3 → 测试 → 部署（带启用/禁用）
5. 添加 US4 → 测试 → 部署（完全持久化）

---

## 总结

| 指标 | 数量 |
|------|------|
| 总任务数 | 38 |
| Phase 1 (初始化) | 4 |
| Phase 2 (基础) | 6 |
| Phase 3 (US1 - 中文) | 7 |
| Phase 4 (US2 - 英文) | 3 |
| Phase 5 (US3 - 开关) | 4 |
| Phase 6 (US4 - 持久化) | 3 |
| Phase 7 (收尾) | 11 |
| 可并行 [P] | 24 |

### 建议 MVP 范围

**仅用户故事 1** (Phase 1 + 2 + 3)
- 17 个任务
- 提供核心中文自动切换功能
- 可独立测试和部署
