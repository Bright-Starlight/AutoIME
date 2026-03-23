# 研究文档：Auto IME Switch Plugin

**创建日期**: 2026-03-23
**功能分支**: 001-auto-ime-switch

---

## 1. 光标位置检测 (Editor Caret Listener)

### 决策
使用 `com.intellij.openapi.editor.event.CaretListener` 通过 `EditorFactory.getEventMulticaster().addCaretListener()` 检测光标位置变化，通过 `Document.getCharsSequence().charAt(offset - 1)` 获取光标前的字符。

### 理由
IntelliJ Platform 提供专门的 `CaretListener` 接口用于跟踪光标移动。这是官方支持的机制，与 IntelliJ 插件生命周期完美集成。`DocumentListener` 只能检测文本变化而非光标位置变化，键盘监听/轮询无法捕获鼠标点击或方向键导致的光标移动。

### 考虑的替代方案

| 替代方案 | 拒绝原因 |
|----------|----------|
| DocumentListener | 只能检测文本变化，无法区分在当前位置打字和光标移动到新位置 |
| KeyboardListener / 键盘事件轮询 | 会错过鼠标点击、方向键或IDE导航功能导致的光标移动 |
| EditorMouseListener | 只能捕获基于鼠标的光标移动，错过基于键盘的导航 |
| EditorFactoryListener | 更广泛的生命周期钩子，不是专门为光标位置跟踪设计的 |

### 代码示例

```java
public class AutoIMECaretListener implements CaretListener {
    @Override
    public void caretPositionChanged(@NotNull CaretEvent e) {
        Editor editor = e.getEditor();
        int offset = editor.getCaretModel().getOffset();

        if (offset > 0) {
            Document document = editor.getDocument();
            char charBefore = document.getCharsSequence().charAt(offset - 1);

            if (isChineseCharacter(charBefore)) {
                switchToChineseIME();
            } else if (isAsciiLetter(charBefore)) {
                switchToEnglishIME();
            }
        } else {
            // 文档开头 - 默认英文
            switchToEnglishIME();
        }
    }

    private boolean isChineseCharacter(char c) {
        return c >= 0x4E00 && c <= 0x9FFF; // CJK统一表意文字范围
    }

    private boolean isAsciiLetter(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }
}
```

---

## 2. 跨平台输入法切换

### 决策
由于不存在跨所有三个平台的统一库，采用平台特定实现 + 公共接口抽象的方式：
- Windows: JNA + Imm32 API
- macOS: JNI + Carbon TIS API
- Linux: JNA + XKB 或 IBus D-Bus

### 理由
没有通用的IME切换库覆盖所有平台。JNA为Java/Kotlin（IntelliJ插件生态系统）提供了最佳平衡，避免了原生代码编译同时支持直接访问平台API。Windows Imm32和Linux XKB通过JNA支持良好；macOS由于更严格的API需要JNI但可控。

### 关键发现
规格文档中的**假设5**（"插件将使用IntelliJ平台提供的标准输入法切换机制"）**在技术上不准确**。IntelliJ Platform 不暴露主动切换IME之间的API——它只处理活动IME的输入事件。插件需要在原生层面使用平台特定代码来控制每个操作系统上的IME状态。

### 考虑的替代方案

| 替代方案 | 平台 | 描述 |
|----------|------|------|
| Java AWT InputContext | 全部（有限） | AWT的InputContext可以请求输入法但不能保证特定IME选择，在Linux上不可靠 |
| 第三方库 (如 JNativeHook) | 全部 | 捕获键盘事件但不控制IME状态，不能解决主动IME切换 |
| IntelliJ Platform抽象 | 全部 | IntelliJ的插件框架不暴露IME切换API，需要平台特定代码 |
| 运行时.exec模拟键盘快捷键 | 全部 | 不可靠，用户配置的快捷键可能不同，操作系统可能因安全原因忽略合成事件 |

### 架构建议

```
ImeSwitcher (接口)
├── WindowsImeSwitcher (使用 JNA + Imm32)
├── MacOSImeSwitcher (使用 JNI + Carbon TIS API)
└── LinuxImeSwitcher (使用 JNA + XKB 或 IBus D-Bus)
```

---

## 3. 插件设置界面

### 决策
使用 `ConfigurableBase` + `PersistentStateComponent` 实现 IntelliJ 插件设置UI和持久化。

### 理由
`ConfigurableBase` 提供了更简单、类型安全的方式来创建设置页面，比原始 `Configurable` 接口减少样板代码。`PersistentStateComponent` 是官方IntelliJ平台机制，用于通过XML存储在会话之间持久化用户偏好设置，自动处理序列化/反序列化。这种组合遵循IntelliJ官方插件开发模式。

### 考虑的替代方案

| 替代方案 | 优点 | 缺点 |
|----------|------|------|
| 原始 Configurable 接口 | 对UI和状态管理有完全控制 | 更多样板代码，需要手动状态管理 |
| Configurable.Composite | 允许嵌套多个相关配置 | 对于简单的单页设置过于复杂 |
| Registry-based settings | - | 不适合插件用户偏好设置，用于IDE内部设置 |

### 代码示例

```java
// 设置持久化组件
@State(name = "AutoIMESettings", storages = @Storage("auto-ime-switch-settings.xml"))
public class AutoIMESettingsConfig implements PersistentStateComponent<AutoIMESettingsConfig> {
    private boolean enabled = true;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public AutoIMESettingsConfig getState() { return this; }

    @Override
    public void loadState(@NotNull AutoIMESettingsConfig state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}

// 配置页面
public class AutoIMESettingsConfigurable extends ConfigurableBase<AutoIMESettingsConfig> {
    public AutoIMESettingsConfigurable() {
        super("auto-ime-switch", "Auto IME Switch", null);
    }

    @Override
    protected AutoIMESettingsConfig createSettings() {
        return AutoIMESettingsConfig.getInstance();
    }
}
```

---

## 总结

| 技术领域 | 决策 | 关键技术 |
|----------|------|----------|
| 光标检测 | CaretListener + Document API | `CaretListener`, `EditorFactory` |
| IME切换 | 平台特定实现 | Windows: JNA+Imm32, macOS: JNI+TIS, Linux: JNA+XKB |
| 设置UI | ConfigurableBase + PersistentStateComponent | `ConfigurableBase`, `@State`, `@Storage` |
| 字符分类 | Unicode范围检测 | CJK: 0x4E00-0x9FFF, ASCII: A-Z/a-z |
