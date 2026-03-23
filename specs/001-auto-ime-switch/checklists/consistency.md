# 功能一致性检查清单：Auto IME Switch

**Purpose**: 验证功能需求在不同章节和平台之间的一致性
**Created**: 2026-03-23
**Feature**: [spec.md](../spec.md)

## 功能需求一致性

- [ ] CHK001 - FR-003（中文切换）和FR-004（英文切换）的行为定义是否对称一致？[Consistency, Spec §FR-003/FR-004]
- [ ] CHK002 - FR-005（设置界面）和FR-006（持久化）是否明确关联？[Consistency, Spec §FR-005/FR-006]
- [ ] CHK003 - FR-009（操作系统支持）与FR-007（IDE版本支持）是否在范围定义上保持一致？[Consistency, Spec §FR-007/FR-009]
- [ ] CHK004 - FR-008（不干扰打字）与SC-003（无延迟）是否存在潜在的时序冲突？[Consistency, Spec §FR-008/SC-003]

## 用户故事与需求映射

- [ ] CHK005 - 用户故事1（中文切换）是否完整覆盖FR-001、FR-002、FR-003？[Traceability, Spec §US1/FR-001~003]
- [ ] CHK006 - 用户故事2（英文切换）是否完整覆盖FR-001、FR-002、FR-004？[Traceability, Spec §US2/FR-001~002/FR-004]
- [ ] CHK007 - 用户故事3（启用/禁用）是否完整覆盖FR-005？[Traceability, Spec §US3/FR-005]
- [ ] CHK008 - 用户故事4（持久化）是否完整覆盖FR-006？[Traceability, Spec §US4/FR-006]
- [ ] CHK009 - 所有8条FR是否都有对应的用户故事？[Completeness, Traceability]

## 验收场景与需求一致性

- [x] CHK010 - 验收场景中的"100毫秒"时延要求是否与SC-002一致？→ 已澄清：SC-002更新为<50ms，需同步更新用户故事中的100ms描述 [Resolved]
- [ ] CHK011 - 边界情况中"默认英文"是否与FR-004的逻辑一致（英文字符触发英文IME）？[Consistency, Spec §边界/US2]
- [ ] CHK012 - "不可编辑区域不切换"的边界情况是否与FR-003/FR-004的触发条件一致？[Consistency, Spec §边界/FR-003]

## 跨平台行为一致性

- [ ] CHK013 - FR-009要求"三个平台正常运行"，是否意味着IME切换行为在三个平台上完全一致？[Ambiguity, Spec §FR-009]
- [x] CHK014 - 假设5提到"IntelliJ平台标准机制"，但research发现平台不暴露IME API——是否存在假设与实现方案的矛盾？→ 已澄清：使用JNA/JNI实现平台特定IME切换，融入IntelliJ插件架构 [Resolved]
- [ ] CHK015 - Windows/macOS/Linux的IME切换机制不同，是否需要针对每个平台定义独立的成功标准？[Gap, Spec §SC]

## 成功标准与功能需求对齐

- [ ] CHK016 - SC-001（90%无需手动切换）是否可从FR-003/FR-004推导？[Traceability, Spec §SC-001/FR-003~004]
- [x] CHK017 - SC-002（200ms）的性能目标是否与FR-008（不干扰打字）存在潜在矛盾？→ 已澄清：目标<50ms，用户无感知 [Resolved]
- [ ] CHK018 - SC-005（100%持久化）是否与FR-006的表述一致？[Consistency, Spec §SC-005/FR-006]

## 边界情况与功能覆盖

- [ ] CHK019 - "快速光标移动"边界情况是否暗示存在FR-008未明确的最大检测频率？[Gap, Spec §边界/FR-008]
- [ ] CHK020 - "多个IDE窗口"边界情况是否与设置持久化（FR-006）的行为存在潜在冲突？[Consistency, Spec §边界/FR-006]

## 术语一致性

- [ ] CHK021 - "输入法"在规格文档中是否始终指IME（Input Method Editor）而非键盘布局？[Consistency, Terminology]
- [ ] CHK022 - "光标位置前"在边界情况中是否与FR-001的"光标位置前的字符"定义一致？[Consistency, Spec §边界/FR-001]

## Notes

- 检查清单主题：功能一致性
- 深度：标准
- 时机：需求评审
- 已有requirements.md检查清单专注于完整性，本清单专注于一致性验证
