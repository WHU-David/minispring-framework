# B 作用域、生命周期与代理

- Owner：B
- 状态：已完成并合入 main（2026-12-11，合并时为 44 tests 基线；接入生产 Context 后最终全量为 49 tests）。
- 目标：完成对象创建之后的作用域、生命周期与接口代理增强。

## 范围内

- `ScopeType`、`Scope`、`SingletonScope`、`PrototypeScope`：身份与复用规则。
- `LifecycleManager`：`@Init` 一次、`@Destroy` 逆序一次、异常继续并汇总。
- `ProxyFactory`、`MethodInvocation`、`ReflectiveMethodInvocation`：JDK 接口代理、每次调用新上下文、`proceed()` 推进、目标只执行一次。
- `LoggingInterceptor`、`TimingInterceptor`：日志外、计时内，异常路径 `finally`。
- `TraceSink`：测试可记录轨迹。

## 范围外

- 注册、查找、构造器解析、Context：A 负责。
- 统计：D 负责。
- 类代理、事务、复杂切点、`Object` 方法增强。

## 验收

- T02、T03、T08–T11；F04（关闭后获取）、F05（无接口却标 `@Monitored`）。
- 轨迹必须为 `log-enter → timer-start → target → timer-end → log-exit`，异常路径仍退出。
- 文档：`02` 生命周期与 AOP、`05` P02/P04/P05、AOP 时序、`08` §4.3/§4.4。

## 依赖

- 依赖 A 的 `BeanDefinition`、`BeanFactory`、异常族。
- 向 A 提供 `Scope`、`LifecycleManager`；向 D 提供 `ProxyFactory` 行为与测试支持需求。

## Context 装配交接

- 每个 Context 各创建一个 `SingletonScope`、`PrototypeScope`、`DefaultLifecycleManager` 和 `ProxyFactory`。
- 在 `initializeAndExpose` 协作者中调用 `lifecycle.initializeAndExpose(target, definition, () -> proxies.expose(target, definition))`。该方法先初始化原始目标，成功暴露后再登记 singleton 目标。
- 清理协作者用 `try` 调 `lifecycle.close()`，用 `finally` 调 `singletons.clear()`。`SystemLoggerTraceSink` 输出耗时，测试可传入记录轨迹的 `TraceSink`。
- `minispring-tests` 通过 `new MiniApplicationContext(trace)` 复用生产装配并注入记录型 `TraceSink`，不再维护重复的测试接线。

## 风险

- `method.invoke(proxy, ...)` 递归、漏 `return`、`InvocationTargetException` 未拆 cause。
- 自调用不增强是已知限制，不要用类代理绕过。
