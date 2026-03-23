# 数据模型：Auto IME Switch Plugin

**功能分支**: 001-auto-ime-switch
**创建日期**: 2026-03-23

---

## 实体定义

### 1. 输入上下文 (InputContext)

表示输入法检测的上下文信息。

| 字段 | 类型 | 描述 | 验证规则 |
|------|------|------|----------|
| charBeforeCursor | Char | 光标前的字符 | 非空 |
| charType | CharacterType | 字符分类 | 枚举值: CHINESE, ENGLISH, OTHER |
| offset | Int | 光标在文档中的偏移量 | >= 0 |
| timestamp | Long | 检测时间戳 | > 0 |

**CharacterType 枚举**:
- `CHINESE`: CJK统一表意文字 (U+4E00 - U+9FFF)
- `ENGLISH`: ASCII字母 (A-Z, a-z)
- `OTHER`: 其他所有字符

---

### 2. IME状态 (IMEState)

表示当前的输入法状态。

| 字段 | 类型 | 描述 |
|------|------|------|
| mode | IMEMode | 当前输入法模式 |
| lastSwitchTime | Long | 上次切换时间戳 |

**IMEMode 枚举**:
- `CHINESE`: 中文输入法模式
- `ENGLISH`: 英文输入法模式

---

### 3. 用户偏好 (UserPreferences)

存储用户设置，在会话之间持久化。

| 字段 | 类型 | 描述 | 默认值 |
|------|------|------|--------|
| enabled | Boolean | 功能是否启用 | true |
| switchDelayMs | Int | 切换延迟（毫秒） | 100 |
| lastUpdated | Long | 最后更新时间戳 | - |

---

### 4. IME切换请求 (IMESwitchRequest)

从检测到切换决策的内部请求。

| 字段 | 类型 | 描述 |
|------|------|------|
| targetMode | IMEMode | 目标IME模式 |
| source | IMESwitchSource | 切换来源 |
| timestamp | Long | 请求时间戳 |

**IMESwitchSource 枚举**:
- `CARET_MOVE`: 光标移动触发
- `TEXT_CHANGE`: 文本变化触发
- `MANUAL`: 用户手动触发

---

## 状态转换

### IMEState 状态图

```
[ENGLISH] --(检测到中文字符)--> [CHINESE]
[CHINESE] --(检测到英文字符)--> [ENGLISH]
[Any]     --(光标在文档开头)--> [ENGLISH]
[Any]     --(功能被禁用)-------> [保持当前状态]
```

---

## 验证规则

来自功能需求：

| 需求ID | 规则描述 |
|--------|----------|
| FR-001 | 系统必须检测活动编辑器中光标位置前的字符 |
| FR-002 | 系统必须将检测到的字符分类为中文或英文 |
| FR-006 | 用户偏好设置必须在IDE会话之间持久化 |

---

## 数据流

```
[CaretListener]
    │
    ▼
[InputContextBuilder] ──► [InputContext]
    │                         │
    ▼                         ▼
[CharacterClassifier] ──► [IMEState]
    │                         │
    ▼                         ▼
[IMEDecisionMaker] ──► [IMESwitchRequest]
    │
    ▼
[ImeSwitcher (平台特定)]
    │
    ├── WindowsImeSwitcher
    ├── MacOSImeSwitcher
    └── LinuxImeSwitcher
```
