# 行为规范

本文件定义 MiniSpring 与两个 demo 的可观察行为。命名允许等价调整，语义不得改变。

## 1. 容器状态与注册

| 状态 | 允许动作 | 说明 |
|---|---|---|
| `NEW` | `register(...)`、`start()` | `register` 只保存 `BeanDefinition`，不创建对象 |
| `RUNNING` | `getBean(...)`、`close()` | 首次外部 `getBean` 或解析依赖时才创建 |
| `CLOSED` | 无 | `getBean` 必须拒绝；`close` 可重复调用 |

规则：

- Bean 名称唯一；重复注册立即抛出清晰异常，不得覆盖。
- `register` 在 `RUNNING` 或 `CLOSED` 状态调用必须拒绝。
- `start()` 只切换状态，不预创建 singleton。
- `close()` 可重复调用，实际清理只发生一次；关闭后 `getBean` 抛 `ContainerClosedException`。
- 没有注册的类不会因为出现在构造器参数里就被自动发现；缺失依赖必须报错，不得静默 `new`。

## 2. 查找规则

- 按名称：精确匹配；找不到抛 `BeanNotFoundException`。
- 按类型：按“注册实现类可赋值”匹配；零候选抛缺失，多候选抛 `AmbiguousBeanException`。
- `@Qualifier("name")`：按已注册 Bean 精确名称选择；名称不存在、或名称存在但类型不兼容，都必须明确报错。
- 对外获取增强 Bean 时使用业务接口类型；按具体实现类请求已代理 Bean 时，抛出清晰的类型错误，不要求代理可转实现类。

## 3. 创建与构造器注入

- 每个注册 Bean 必须是具体类，且恰好有一个 `public` 构造器（可为无参）；零个或多个 `public` 构造器都抛 `InvalidBeanDefinitionException`。
- 解析构造器每个参数：先按类型查找候选；多候选必须用 `@Qualifier`；名字匹配但类型不兼容必须报错。
- 缺失依赖不得注入 `null`；不支持值类型、可选依赖、集合注入。
- 检测 `A -> B -> A` 等构造器循环依赖，错误信息展示完整路径；不自动解决。
- 创建失败的对象不得进入 singleton 缓存；创建中的依赖链标记必须复位，避免污染下一次请求。
- 构造完成后执行 `@Init`；`@Init` 必须是 `public`、无参、`void`，否则明确报错。

## 4. 作用域

| 作用域 | 行为 |
|---|---|
| `SINGLETON` | 同一容器、同一名称成功创建后，多次请求返回同一个最终对外对象；若增强则是同一个代理 |
| `PROTOTYPE` | 每次请求创建新的目标对象，完成注入与初始化；每次都是新的对外对象 |

补充：

- singleton 注入到 prototype 时，只注入创建当时获得的 singleton 对象，不随业务调用刷新。
- prototype 不由容器自动销毁；`@Destroy` 只作用于成功初始化的 singleton 目标。
- 容器必须同时保存 singleton 的原始目标（用于销毁）与对外对象（可能是代理）。

## 5. 生命周期

- 每个实际目标对象最多执行一次 `@Init`。
- 每个成功初始化的 singleton 目标最多执行一次 `@Destroy`。
- 销毁按“成功初始化完成顺序”的逆序执行。
- 某个销毁方法抛异常后，继续清理其他 singleton，最后汇总报告；不能因一个异常跳过剩余对象。
- `close()` 重复调用不重复执行销毁。
- `@Init/@Destroy` 方法必须是 `public`、无参、`void`；不满足时给出明确错误。

## 6. JDK 代理与拦截器

- 只有实现接口的类才支持 `@Monitored` 增强；需要增强却无接口时抛 `ProxyCreationException`。
- `@Monitored` 标在实现类的 `public` 方法上；框架通过接口方法找到对应实现方法，决定是否增强。未标注方法不运行日志、计时拦截器。
- 对外获取与注入增强 Bean 时使用业务接口类型；不要求 JDK 代理可转换为具体实现类。
- 固定顺序：日志外层、计时内层。正常轨迹：

```text
log-enter -> timer-start -> target -> timer-end -> log-exit
```

- 业务方法抛运行时异常时，原异常原样向调用者传播；`timer-end` 与 `log-exit` 仍执行（`finally` 语义）。
- 每次代理调用创建新的 `MethodInvocation`；`proceed()` 按链顺序推进，业务目标只执行一次。
- 不增强 `Object` 的 `equals/hashCode/toString`；不做类代理、事务、复杂切点。
- 目标内部的 `this.otherMethod()` 不经过代理，不要求增强；此限制写入已知限制。

## 7. BeanFactory 访问统计

- 统一获取接口为 `BeanFactory`；`DefaultBeanFactory` 保留原有查找、创建、注入逻辑。
- `MetricsBeanFactory` 以组合方式包装 `BeanFactory`，实现相同 `getBean` 操作；不得把 `DefaultBeanFactory` 改成只打印统计的空壳。
- `MiniApplicationContext` 对外 `getBean` 请求通过装饰器访问。
- 统计三项：`totalRequests`、`successfulRequests`、`failedRequests`；满足 `total = success + failed`。
- `getBean(String)` 与 `getBean(Class<T>)` 每次外部调用各计一次；内部委托不得重复计数。
- 只统计应用对 Context 发起的显式 `getBean`；框架内部递归解析构造器依赖不计数。
- `register()`、`start()`、`close()`、读取统计快照不计数。
- 获取失败仍按原规则抛异常；统计不得吞异常、改变作用域或破坏代理。
- `getBeanAccessStats()` 返回不可变快照（`record`）。

## 8. 业务行为

### 场地登记

`reserve(activityId, room, leader)` 按“保存记录 -> 生成回执 -> 发送通知 -> 返回回执”执行：

- 保存内容：`activityId:room`。
- 回执：`场地已登记:activityId:room`。
- 通知接收者：`leader`；通知内容与回执完全相同。
- `getRegisteredCount()` 返回当前记录数。
- `reserve` 实现方法标 `@Monitored`；构造器参数用 `@Qualifier("emailNotice")`。
- 不实现审批、场地冲突、真实邮件、数据库或 UI。

### 图书借阅

| 当前状态 | 借阅 | 归还 |
|---|---|---|
| `AVAILABLE` | 允许；成功后转 `BORROWED`，新增记录，发布事件 | 拒绝 |
| `BORROWED` | 拒绝；状态、记录、事件均不变 | 允许；成功后转 `AVAILABLE` |
| `MAINTENANCE` | 拒绝；状态、记录、事件均不变 | 拒绝 |

借期：`STUDENT=14` 天，`TEACHER=30` 天。借阅成功后同步发布一次 `BorrowSucceededEvent`；通知监听器与审计监听器各收到一次。失败不发布事件。

通知渠道：

- 邮件实现与 `SmsNoticeAdapter` 都实现 `NoticeSender.send(recipient, message)`。
- `SmsNoticeAdapter` 组合不可修改的 `LegacySmsClient`；`send` 内调用 `pushText(recipient, message)`；返回 `false` 映射为 `NotificationException`。
- 切换邮件/短信只改装配，不改 `AbstractBorrowWorkflow`、`LibraryService` 或 `NoticeListener` 主体逻辑。

观察者失败策略（ADR-005）：

- 保存成功后按注册顺序同步通知监听器。
- 单个监听器抛异常时记录失败并继续通知后续监听器；借阅结果仍视为成功，不回滚。
- 审计监听器不能因为通知监听器失败而跳过。

## 9. 异常与常见混淆

异常族以 `MiniSpringException` 为基类，至少覆盖：重复注册、缺失 Bean、歧义、非法定义、创建失败、循环依赖、生命周期失败、代理创建失败、容器已关闭。业务通知失败用 `NotificationException`。

异常口径：容器运行时错误（注册冲突、查找失败、创建失败、生命周期、代理、已关闭）一律继承 `MiniSpringException`；`BeanDefinition` 这类不可变元数据对象在构造时用 `IllegalArgumentException` 拒绝空名称与 `null` 参数，属编程期参数校验，不属于容器运行时错误，两者不冲突。

必须能区分：

- singleton 作用域 ≠ GoF Singleton；prototype 作用域 ≠ GoF Prototype。
- 枚举 + switch ≠ GoF State；状态对象必须承担行为与迁移。
- 固定流程、没有真实扩展点 ≠ Template Method。
- 顺序调用两个函数 ≠ 可扩展的责任链。
- 装饰器与代理结构相似，但意图不同：装饰器叠加职责，代理控制访问/增强。
- 适配器与桥接不同：适配器转换已有接口，桥接分离两个独立变化维度。
- 用了接口 ≠ 完成 DI；`register`/注解不会自动创建对象，`getBean` 才触发创建。
