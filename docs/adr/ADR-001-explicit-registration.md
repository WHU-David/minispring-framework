# ADR-001 显式注册作为唯一定义来源

- 状态：接受
- 日期：2026-12-04

## 背景

任务书要求所有必做 Bean 由应用调用 `register(...)` 显式注册，且强调“注册不是 new 对象”。自动扫描是选做，不实现也符合要求。

## 决策

`register(String, Class<?>, ScopeType)` 只创建并保存 `BeanDefinition`，不创建实例、不执行注入、不生成代理。对象创建由 `BeanFactory` 在 `start()` 后首次 `getBean` 或解析依赖时完成。

## 替代方案

- 构造器扫描自动注册：隐藏定义来源，初学阶段难以解释“发现/注册/创建”分工。
- 首次 `getBean` 时自动识别类：无法处理名称、作用域和重复注册规则。

## 后果

- 应用装配显式、可测试、可控制。
- 未来扫描器只能作为“新增 BeanDefinition 来源”，必须复用同一个 `BeanDefinitionRegistry`，不得另起创建机制。
- 相关证据：T01、T04、T14；`01-architecture` 第 6 节。
