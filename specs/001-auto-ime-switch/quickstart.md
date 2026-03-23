# 快速入门：Auto IME Switch Plugin

**功能分支**: 001-auto-ime-switch
**目标平台**: IntelliJ IDEA, PyCharm, WebStorm (2024-2025)
**操作系统**: Windows, macOS, Linux

---

## 项目概述

IntelliJ IDEA 插件，自动根据光标前的字符类型切换输入法：
- 光标前是中文字符 → 切换到中文输入法
- 光标前是英文字符 → 切换到英文输入法

---

## 技术栈

| 组件 | 技术 |
|------|------|
| 语言 | Kotlin |
| 构建工具 | Gradle + IntelliJ Platform Gradle Plugin |
| 目标平台 | IntelliJ Platform (2024-2025) |
| 平台特定代码 | JNA (Windows/Linux), JNI (macOS) |

---

## 项目结构

```
AutoIME/
├── src/
│   └── main/
│       ├── kotlin/
│       │   └── com/autoime/
│       │       ├── AutoIMEPlugin.kt          # 插件入口
│       │       ├── ime/
│       │       │   ├── ImeSwitcher.kt        # IME切换接口
│       │       │   ├── WindowsImeSwitcher.kt # Windows实现
│       │       │   ├── MacOSImeSwitcher.kt   # macOS实现
│       │       │   └── LinuxImeSwitcher.kt   # Linux实现
│       │       ├── detection/
│       │       │   ├── CaretListener.kt       # 光标监听
│       │       │   ├── CharacterClassifier.kt # 字符分类
│       │       │   └── InputContext.kt        # 输入上下文
│       │       └── settings/
│       │           ├── AutoIMESettingsConfig.kt      # 设置持久化
│       │           └── AutoIMESettingsConfigurable.kt # 设置页面
│       └── resources/
│           └── META-INF/
│               └── plugin.xml                # 插件配置
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 核心组件

### 1. 字符分类 (CharacterClassifier)

```kotlin
object CharacterClassifier {
    fun classify(char: Char): CharacterType {
        return when {
            isChinese(char) -> CharacterType.CHINESE
            isAsciiLetter(char) -> CharacterType.ENGLISH
            else -> CharacterType.OTHER
        }
    }

    private fun isChinese(char: Char): Boolean =
        char in '\u4E00'..'\u9FFF'

    private fun isAsciiLetter(char: Char): Boolean =
        char in 'A'..'Z' || char in 'a'..'z'
}
```

### 2. 光标监听器 (CaretListener)

```kotlin
class AutoIMECaretListener(private val imeSwitcher: ImeSwitcher) : CaretListener {
    override fun caretPositionChanged(event: CaretEvent) {
        val editor = event.editor
        val offset = editor.caretModel.offset

        if (offset <= 0) {
            imeSwitcher.switchToEnglish()
            return
        }

        val charBefore = editor.document.charsSequence[offset - 1]
        val charType = CharacterClassifier.classify(charBefore)

        when (charType) {
            CharacterType.CHINESE -> imeSwitcher.switchToChinese()
            CharacterType.ENGLISH -> imeSwitcher.switchToEnglish()
            CharacterType.OTHER -> { /* 保持当前状态 */ }
        }
    }
}
```

### 3. IME切换器接口

```kotlin
interface ImeSwitcher {
    fun switchToChinese()
    fun switchToEnglish()
    fun getCurrentMode(): IMEMode
}
```

---

## 开发环境设置

### 前置要求

- JDK 17+
- IntelliJ IDEA 2024+ (用于插件开发)
- Gradle 8+

### 构建命令

```bash
# 清理并构建
./gradlew clean build

# 运行插件 (开发模式)
./gradlew runIde

# 运行测试
./gradlew test
```

---

## 测试策略

| 测试类型 | 范围 |
|----------|------|
| 单元测试 | CharacterClassifier, ImeSwitcher接口 |
| 集成测试 | CaretListener与Editor的交互 |
| 手动测试 | 各平台IME实际切换 |

---

## 下一步

1. 查看 [spec.md](./spec.md) 了解完整需求
2. 查看 [data-model.md](./data-model.md) 了解数据模型
3. 查看 [research.md](./research.md) 了解技术研究
4. 运行 `/speckit.tasks` 生成实现任务
