# 设计模式矩阵

共 11 处：框架 6 处，业务 5 处。每处必须能回答：问题、稳定什么/允许什么变化、角色、关键方法、为什么这样设计、替代方案与代价、测试证据。

## 1. 总表

| ID | 层 | 模式/思想 | 真实问题 | 关键类/接口 | 关键方法 | 为什么这样设计 | 替代方案与代价 | 证据 |
|---|---|---|---|---|---|---|---|---|
| P01 | 框架 | 工厂思想（非 GoF 工厂方法） | 创建事先未知的 Bean 类型 | `DefaultBeanFactory`、`BeanDefinition`、`ReflectionUtils` | `createBean` | 用反射按 `BeanDefinition` 创建，core 不写死任何 demo 类 | 写死 if/else 或每个 demo 建工厂：新增 Bean 就要改 core，违反开闭 | T01、T04、T14 |
| P02 | 框架 | 策略 | singleton 与 prototype 的规则不同 | `Scope`、`SingletonScope`、`PrototypeScope` | `Scope#get` | 把“是否复用实例”封装成可替换策略，工厂不堆 if/else | 工厂内按 `ScopeType` 分支：规则扩散，新增作用域要改工厂 | T02、T03 |
| P03 | 框架 | 外观 | 使用方不应操作多个容器子系统 | `MiniApplicationContext` | `register/start/getBean/close` | 统一入口，内部委托 registry、factory、scope、lifecycle、metrics | 调用方自己组装：重复代码，顺序易错 | T01、T14、T18 |
| P04 | 框架 | 代理 | 不改业务方法即可增加日志/计时 | `ProxyFactory`、`MethodInvocation`、JDK `Proxy` | `createProxy`、`invoke` | 对外只暴露业务接口，代理在调用前后插入增强 | 在每个业务方法手写日志：侵入、重复、易漏 | T09、T10、T11 |
| P05 | 框架 | 责任链 | 多种增强按固定顺序执行 | `MethodInterceptor`、`LoggingInterceptor`、`TimingInterceptor`、`ReflectiveMethodInvocation` | `intercept`、`proceed` | 日志外层、计时内层；`finally` 保证异常路径退出 | 嵌套 if/前后手写：顺序难证明，异常路径易漏 | T09、T10 |
| P06 | 框架 | 装饰器 | 无侵入统计 Bean 获取 | `BeanFactory`、`DefaultBeanFactory`、`MetricsBeanFactory`、`BeanAccessStats` | `getBean` | 同接口组合，原工厂逻辑不变，只叠加统计 | 改 `DefaultBeanFactory` 加计数器：职责混杂，难替换 | T12、T13 |
| P07 | 业务 | 策略 | 学生/教师借期不同 | `BorrowPolicy`、`StudentPolicy`、`TeacherPolicy`、`BorrowPolicyRouter` | `loanDays`、`select` | 每次请求按身份动态选策略，规则独立可测 | `if (type == STUDENT)`：新增身份要改多处 | T15、L01、L02 |
| P08 | 业务 | 状态 | 图书状态限制允许操作 | `Book`、`BookState`、`AvailableState`、`BorrowedState`、`MaintenanceState` | `Book#borrow/returnBook`、`BookState#borrow/returnBook` | 状态对象承担行为与迁移；基类默认拒绝非法动作 | 枚举 + switch：行为散落，新增状态要改所有 switch | T15、L03、L04、L05 |
| P09 | 业务 | 模板方法 | 借阅流程固定，个别步骤允许替换 | `AbstractBorrowWorkflow`、`BorrowWorkflow`、`ReturnWorkflow` | `final execute`、抽象 `doExecute`、钩子 `afterCommitted` | 固定“校验→操作→提交后”骨架；借阅覆盖钩子发布事件，归还不发布 | 一个 `LibraryService.borrow()` 写死：借/还重复；只有一个子类则是假模板 | T15、T16 |
| P10 | 业务 | 观察者 | 借阅成功后通知与审计解耦 | `BorrowSucceededEvent`、`BorrowEventPublisher`、`BorrowEventListener`、`NoticeListener`、`AuditListener` | `publish`、`onBorrowSucceeded` | 保存成功后发布一次；两个监听器各自响应；单监听器失败记录后继续 | 工作流直接调通知、审计：新增响应要改主流程 | T16、L01、L02 |
| P11 | 业务 | 适配器 | 第三方短信接口与 `NoticeSender` 不兼容 | `SmsNoticeAdapter`、`LegacySmsClient`、`NoticeSender` | `send`、`pushText` | 适配器组合旧客户端，在 `send` 内转换参数；`false` 转 `NotificationException` | 改 `LegacySmsClient` 或让工作流依赖旧接口：污染业务/违反不可修改约束 | T17、L07、L08 |

## 2. 框架 6 处的稳定与变化

- P01 稳定“创建流程”，允许“Bean 类型”变化；新增 demo 不需要改 core。
- P02 稳定“获取入口”，允许“作用域规则”变化；新增作用域只加策略。
- P03 稳定“使用入口”，允许“内部组件组合”变化；调用方不感知 registry/factory/scope。
- P04 稳定“业务接口”，允许“增强逻辑”变化；业务类不写日志/计时。
- P05 稳定“拦截顺序”，允许“拦截器实现”变化；顺序由链固定，不由业务决定。
- P06 稳定“BeanFactory 获取语义”，允许“统计/监控”叠加；不修改原工厂。

## 3. 业务 5 处的稳定与变化

- P07 稳定“借阅流程”，允许“身份规则”变化；新增身份只加策略。
- P08 稳定“图书对外操作”，允许“状态行为”变化；新增状态只加状态类。
- P09 稳定“借/还骨架”，允许“提交后动作”变化；借阅发布事件，归还默认空钩子。
- P10 稳定“成功事件”，允许“响应方”变化；新增审计/统计只加监听器。
- P11 稳定“业务通知接口”，允许“第三方通道”变化；换短信不改工作流和监听器主体。

## 4. 必须能辨析的边界

- `singleton` 作用域不是 GoF Singleton；`prototype` 不是 GoF Prototype。这里说的是容器管理对象的复用规则。
- 枚举 + switch 不是 State；State 的关键是行为由状态对象承担、迁移由状态决定。
- 固定流程没有真实扩展点，不是 Template Method；`AbstractBorrowWorkflow` 必须至少有一个子类覆盖 `afterCommitted`。
- 顺序调用两个函数不是 Chain；Chain 的关键是统一节点契约、顺序执行、可中断/继续。
- Decorator 与 Proxy 结构相似但意图不同：前者叠加职责，后者控制访问/增强。
- Adapter 与 Bridge 不同：前者转换已有接口，后者分离两个独立变化维度。
