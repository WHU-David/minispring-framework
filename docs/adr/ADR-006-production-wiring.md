# ADR-006 生产装配：无参 MiniApplicationContext 如何接各子系统

- 状态：已接受（2026-12-11 落地）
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

任务书示例要求直接 `new MiniApplicationContext()`，`01-architecture` §4.1 也把无参构造列入公开 API 基线。生产入口、两个 demo 和 T14/T18 的 AOP 验证都需要这条装配路径；测试另需注入记录型 `TraceSink`，因此保留一个测试装配构造器。

## 决策

`MiniApplicationContext()` 只做接线，不承载查找、创建或注入逻辑。每个 Context 持有独立的 scope、lifecycle 与 proxy 组件；`MetricsBeanFactory` 只在最外层包装一次。另提供 `MiniApplicationContext(TraceSink)`，复用同一套接线供测试注入记录型轨迹。

```java
public MiniApplicationContext() {
    this(new SystemLoggerTraceSink());
}

public MiniApplicationContext(TraceSink trace) {
    var singletons = new SingletonScope();
    var lifecycle = new DefaultLifecycleManager();
    var proxies = new ProxyFactory(trace);
    Map<ScopeType, Scope> scopes = Map.of(
            SINGLETON, singletons,
            PROTOTYPE, new PrototypeScope());

    var base = new DefaultBeanFactory(registry, scopes,
            (target, definition) -> lifecycle.initializeAndExpose(target, definition,
                    () -> proxies.expose(target, definition)));
    var metrics = new MetricsBeanFactory(base);
    this.external = metrics;
    this.stats = metrics::snapshot;
    this.cleanup = () -> {
        try {
            lifecycle.close();
        } finally {
            singletons.clear();
        }
    };
}
```

关键约束：

- `LifecycleManager.initializeAndExpose` 先执行 `@Init`，再暴露对象；只有暴露成功后，singleton 的原始目标才进入销毁队列。这样代理对象不会被误当成销毁目标。
- `MetricsBeanFactory` 只装饰最外层 `BeanFactory`；递归构造器依赖在 `DefaultBeanFactory` 内部解析，不计入外部统计。
- `cleanup` 先逆序销毁 singleton，再清空 scope 缓存；重复 `close()` 由 Context 状态机保证不重复执行。
- `MiniApplicationContext(TraceSink)` 保留为测试装配缝；生产装配与测试装配共用同一段接线。
- 构造器不创建 Bean；仍然在 `start()` 后首次 `getBean` 时懒创建。

## 替代方案

- **各 demo 自己拼装协作者**：拒绝。业务模块会依赖容器内部实现，违反 `01` §2 的依赖方向。
- **静态工厂 `MiniSpringContextFactory.create()`**：可行，但任务书示例就是 `new MiniApplicationContext()`，多一层入口没有收益。
- **在 Context 里直接 new 计数器**：拒绝。统计必须可替换，装饰器是唯一入口。

## 后果

- 任务书示例命令可编译、可运行；V01/T14/T18 解锁。
- `VenueApplication`、`LibraryApplication` 只负责注册、seed、启动和调用接口，不再拼装容器。
- `LibraryApplication` 默认走短信适配器，传 `email` 参数可切换邮件渠道；两条路径共用同一套 `LibraryConfig` 和工作流。
- 证据：`VenueIntegrationTest`（T14）、`LibraryAssemblyTest` 与 `LibraryAopIntegrationTest`（T18）、`MetricsProxyTest`（T13b）、`ScopeLifecycleTest#t08_defaultContext...`。
