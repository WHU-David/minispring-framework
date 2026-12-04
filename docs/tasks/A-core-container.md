# A-core-container

- Owner：A
- 状态：未开始
- 目标：完成容器“定义—创建—注入—上下文—异常”主链路。

## 范围内

- 四个注解、`BeanDefinition`、`BeanDefinitionRegistry`。
- `BeanFactory`、`DefaultBeanFactory`：按名/按类型查找、懒创建、失败不入缓存。
- `ConstructorResolver`：唯一 public 构造器、类型匹配、`@Qualifier`、缺失/歧义/循环依赖路径。
- `MiniApplicationContext`：`register/start/getBean/close/getBeanAccessStats` 外观。
- `util`：反射与命名小工具，不放业务逻辑。
- 异常族与清晰错误信息。

## 范围外

- 作用域策略实现、生命周期、AOP、Metrics：分别由 B/D 实现。
- 字段/Setter/集合注入、扫描、命令队列。

## 验收

- T01、T04–T07。
- F01 重复注册、F02 缺失 Bean、F03 多 public 构造器；F04 由 B 独立测试，A 负责修复。
- 文档：`01`/`02` 对应章节、`05` P01/P03、ADR-001/002、核心结构图、Bean 创建时序。
- `mvn clean verify` 真实通过并写入 `04-test-plan.md`。

## 依赖与交接

- 使用 B 的 `ScopeType`、`Scope`、`LifecycleManager`；使用 D 的 `MetricsBeanFactory` 做 Context 装配。
- 向 B/C/D 提供 `BeanFactory` 与 `MiniApplicationContext` 公共签名（`MiniApplicationContext` 签名见 `01-architecture` §4.1）。

## 风险

- 构造器解析与循环依赖路径容易写乱；先用最小 Bean 做 T04/T07。
- 创建失败缓存清理不彻底；创建标记必须在 `finally` 复位。

## 答辩提纲

- 正常：`register -> start -> getBean -> 构造器依赖 -> @Init`。
- 异常：`A->B->A` 的完整路径与标记复位。
- 取舍：为什么 `register` 只存定义，不创建对象。
