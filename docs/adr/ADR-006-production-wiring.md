# ADR-006 生产装配：无参 MiniApplicationContext 如何接各子系统

- 状态：提议（待 A 确认并落地；D 起草）
- 日期：2026-12-06
- 关联：`01-architecture` §4.1、`02-behavior-spec` §1、§7；T12–T14、T18；V01

## 背景

任务书第三节的外部调用示例是：

```java
try (MiniApplicationContext ctx = new MiniApplicationContext()) {
    ctx.register("venueStore", VenueStore.class, ScopeType.SINGLETON);
    ...
    ctx.start();
}
```

`01-architecture` §4.1 也把无参构造列入公开 API 基线。但当前 `MiniApplicationContext` 只有一个 6 参协作者构造器
（作用域映射、初始化并暴露函数、工厂装饰函数、统计快照、清理动作），它是给测试用的装配缝，**生产入口尚不存在**。
这意味着：`VenueApplication`/`LibraryApplication` 无法编译，V01、T14、T18 也无法运行。

涉及四个 owner 的交界：作用域与生命周期（B）、代理（B）、统计装饰器（D）、Context 外观（A）。

## 决策

由 **A** 在 `context` 包内补一个无参构造器，把装配固定成下面这一条链；D 只提供 `MetricsBeanFactory`，B 只提供
`Scope`/`LifecycleManager`/`ProxyFactory`。无参构造器只做“接线”，不承载任何查找、创建、注入逻辑。

```java
public MiniApplicationContext() {
    var registry  = new DefaultBeanDefinitionRegistry();
    var lifecycle = new DefaultLifecycleManager();                 // B
    var metrics   = new MetricsBeanFactoryHolder();                 // 见下，D 的 MetricsBeanFactory
    var scopes    = Map.of(ScopeType.SINGLETON, new SingletonScope(),   // B
                           ScopeType.PROTOTYPE, new PrototypeScope());  // B
    var proxies   = new ProxyFactory(...);                          // B
    // 创建后：先 @Init，再按需生成接口代理；对外暴露代理，容器内部保留原始目标
    BiFunction<Object, BeanDefinition, Object> initializeAndExpose = (target, definition) -> {
        lifecycle.initialize(target, definition);
        return proxies.expose(target, definition);                  // 未标 @Monitored 时原样返回
    };
    this.external = new MetricsBeanFactory(new DefaultBeanFactory(registry, scopes, initializeAndExpose));
    this.stats    = metrics::snapshot;
    this.cleanup  = lifecycle::close;
}
```

关键约束：

- 装饰器只在最外层包一次；`DefaultBeanFactory` 保留全部查找/创建/注入逻辑（任务书 4.5）。
- 统计快照在 Context 边界读取；`MetricsBeanFactory` 通过 `snapshot()` 提供不可变记录，`total` 由两个分项相加得到。
- `LifecycleManager.close()` 负责逆序销毁；`close()` 幂等性仍由 Context 的状态机保证。
- 构造器装配不创建任何 Bean；仍然是 `start()` 后首次 `getBean` 才创建。

## 替代方案

- **各 demo 自己拼装协作者**：`VenueApplication` 里 `new DefaultBeanFactory(...)`，把注册表、作用域、代理都搬到业务入口。
  拒绝：业务模块将依赖容器内部实现，违反 `01` §2 的依赖方向，也让 README 的示例命令失去意义。
- **静态工厂 `MiniSpringContextFactory.create()`**：可行，但任务书示例就是 `new MiniApplicationContext()`，多一层入口没有收益。
- **在 Context 里直接 new 计数器**：拒绝，统计必须可替换（测试要能注入只读快照或空实现），装饰器是唯一入口。

## 后果

- 任务书示例命令可编译、可运行；V01/T14/T18 解锁。
- Context 变成唯一的装配点，测试仍可继续用 6 参构造器注入测试协作者（`ContainerTest.context()` 不变）。
- 依赖顺序：D 先交 `MetricsBeanFactory`（已完成），B 交 `SingletonScope`/`PrototypeScope`/`LifecycleManager`/`ProxyFactory`
  后，A 才能落地无参构造器。在 B 交付前，**V01 只能验证到“注册 + Qualifier + 接口查找”这一半**（`VenueWiringTest`），
  代理与 `@Monitored` 轨迹留待 T14。
- 若最终决定由 D 写这段接线代码，owner 仍是 A，必须由 A review 合入，避免“谁写谁拥有”的边界漂移。

## 证据（拟）

- `VenueWiringTest`：已完成，证明注册、`@Qualifier("emailNotice")`、接口类型查找、双渠道歧义正确。
- 待补：T14（回执/记录/通知 + 轨迹）、T18（图书 + 短信适配 + AOP 仍生效）。
