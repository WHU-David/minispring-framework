# ADR-004 不实现自动扫描，只保留接入设计

- 状态：接受
- 日期：2026-12-04

## 背景

任务书把 `@Component` 目录扫描列为选做；即使不实现，也必须在设计文档解释“发现类 → 注册定义 → 创建并管理对象”为什么分开。

## 决策

不实现 `ComponentScanner`、不定义 `@Component`、不提供 `scan(...)`。只在 `01-architecture` 与 `03-scope-and-acceptance` 说明未来接入方式：

```text
扫描类 -> 生成 BeanDefinition -> 同一个 BeanDefinitionRegistry
      -> 复用 BeanFactory / Scope / DI / Lifecycle / AOP
```

扫描器不得直接 `new`、不得执行 `@Init`、不得生成代理；`minispring-core` 不得反向依赖业务模块。

## 替代方案

- 实现完整扫描：超出基础范围，增加类路径、包名、重名和模块边界问题。
- 完全不提扫描：不满足任务书 3.2 的设计说明要求。

## 后果

- 基础交付更小、更可控；已知限制明确。
- 答辩能解释扩展点，而不是把“没做”说成“不会”。
- 相关证据：`03-scope-and-acceptance` §2、`01-architecture` §6；DOCX 已知限制。
