# A 容器核心与依赖注入

- 状态：已完成（2026-12-11，T01/T04–T07/F01–F03 通过，生产无参 Context 已落地）。
- 目标：完成“定义—创建—注入—上下文—异常”主链路。

## 范围内

- 四个注解、`BeanDefinition`、`BeanDefinitionRegistry`。
- `BeanFactory`、`DefaultBeanFactory`：按名/按类型查找、懒创建、失败不入缓存。
- `ConstructorResolver`：唯一 public 构造器、类型匹配、`@Qualifier`、缺失/歧义/循环依赖路径。
- `MiniApplicationContext`：`register/start/getBean/close/getBeanAccessStats` 外观。
- 异常族与统一错误信息。

## 范围外

- 作用域、生命周期、AOP、统计：B 与 D 负责。
- 字段/Setter/集合注入、扫描、命令队列。

## 验收

- T01、T04–T07；F01–F03（F04 由 B 独立测试、A 修复）。
- 文档：`01`/`02` 对应章节、`05` P01/P03、ADR-001/002、核心结构图与 Bean 创建时序、`08` §1/§2/§4.1/§4.2。
- `mvn clean verify` 真实通过并写入 `04` §5。

## 依赖

- 用 B 的 `ScopeType`、`Scope`、`LifecycleManager` 与 D 的 `MetricsBeanFactory` 完成 Context 装配。
- 向 B/C/D 提供 `BeanFactory` 与 Context 签名（`01` §4.1）。

## 实现结果

- 无参 `MiniApplicationContext()` 已落地；每个 Context 独立装配 `SingletonScope`、`PrototypeScope`、`DefaultLifecycleManager`、`ProxyFactory(SystemLoggerTraceSink)`，最外层只包一次 `MetricsBeanFactory`；`close()` 逆序销毁后清空 scope 缓存。
- `LifecycleManager.initializeAndExpose(target, definition, expose)` 统一初始化与暴露顺序，避免代理对象被当成销毁目标。
- 合并 D 的集成测试后全量 56 tests 通过。
