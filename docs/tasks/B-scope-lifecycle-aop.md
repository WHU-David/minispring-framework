# B-scope-lifecycle-aop

- Owner：B
- 状态：未开始
- 目标：完成对象创建后的作用域、生命周期与接口代理增强。

## 范围内

- `ScopeType`、`Scope`、`SingletonScope`、`PrototypeScope`：身份与复用规则。
- `LifecycleManager`：`@Init` 一次、`@Destroy` 逆序一次、异常继续并汇总。
- `ProxyFactory`、`MethodInvocation`、`ReflectiveMethodInvocation`：JDK 接口代理、每次调用新上下文、`proceed()` 顺序推进、目标只执行一次。
- `LoggingInterceptor`、`TimingInterceptor`：日志外、计时内；异常路径 `finally`。
- `TraceSink`：测试可记录轨迹。

## 范围外

- 注册/查找/构造器解析/Context：A 负责。
- Metrics 统计：D 负责。
- 类代理、事务、复杂切点、Object 方法增强。

## 验收

- T02、T03、T08–T11。
- F04 关闭后获取（独立测试 A 的 Context 关闭语义）、F05 无接口却标 `@Monitored`。
- 文档：`02` 生命周期/AOP、`05` P02/P04/P05、AOP 时序。
- 轨迹必须为 `log-enter -> timer-start -> target -> timer-end -> log-exit`；异常路径仍退出。

## 依赖与交接

- 依赖 A 的 `BeanDefinition`、`BeanFactory`、异常族。
- 向 A 提供 `Scope`、`LifecycleManager`；向 D 提供 `ProxyFactory` 行为与测试支持需求。

## 风险

- `method.invoke(proxy, ...)` 递归、漏 `return`、`InvocationTargetException` 未拆 cause。
- 自调用不增强是已知限制，不要试图用类代理绕过。

## 答辩提纲

- 正常：一次 `reserve` 如何穿过日志/计时到目标。
- 异常：目标抛异常时两层 `finally` 与 cause 还原。
- 取舍：为什么只做接口代理，不做类代理。
