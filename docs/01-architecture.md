# 架构设计

## 1. 目标与边界

MiniSpring 只做四件事：对象定义与注册、构造器依赖装配、作用域与生命周期、基于接口的透明方法增强。业务 demo 只写业务规则，不实现容器机制。

边界与禁止事项见 `03` §1，此处不重复。

## 2. 模块与依赖

| 模块 | 职责 | 允许依赖 |
|---|---|---|
| `minispring-core` | 定义、注册、工厂、构造器注入、作用域、生命周期、JDK 代理、拦截器、统计装饰器 | 仅 JDK |
| `demo-venue` | 场地登记、回执、通知、计数；验证 `@Qualifier` 与接口代理 | `minispring-core` |
| `demo-library` | 借阅/归还、策略、状态、模板方法、事件、短信适配 | `minispring-core` |
| `minispring-tests` | 框架、业务、集成、异常测试 | 三个模块 + JUnit 5 + Mockito |

```text
minispring-tests -> demo-venue   -> minispring-core
                 -> demo-library -> minispring-core
```

`minispring-core` 不得出现任何 `edu.course.demo.*` 引用；两个 demo 不互相依赖，也不建 `demo-common`；两个 demo 各自定义 `NoticeSender`，同名但属不同限界上下文。

## 3. 包职责

### minispring-core

| 包 | 职责 |
|---|---|
| `annotation` | `@Qualifier`、`@Init`、`@Destroy`、`@Monitored` |
| `definition` | `BeanDefinition`、`BeanDefinitionRegistry` |
| `factory` | `BeanFactory`、`DefaultBeanFactory` |
| `injection` | 唯一 public 构造器解析、参数依赖解析、循环依赖检测 |
| `context` | `MiniApplicationContext` 外观 |
| `exception` | 统一异常族与错误信息 |
| `scope` | `Scope`、singleton/prototype |
| `lifecycle` | `@Init/@Destroy`、逆序销毁、异常继续 |
| `aop` | `ProxyFactory`、`MethodInvocation`、JDK 代理、拦截器 |
| `aop.trace` | `TraceSink`、`SystemLoggerTraceSink` |
| `metrics` | `MetricsBeanFactory`、`BeanAccessStats` |

### demo-venue

`api` 放 `VenueOperations`；`service` 放 `VenueService`；`store` 放内存记录；`notice` 放 `NoticeSender` 与邮件实现；`config` 放显式注册；`app` 放入口。`reserve` 标 `@Monitored`，构造器用 `@Qualifier("emailNotice")`。

### demo-library

`api` 放 `LibraryOperations`；`domain` 放 `Book`、`BookStatus`、`BorrowerType`、`BorrowRequest`、`BorrowRecord`；`domain.state` 放三态对象；`policy` 放学生/教师策略与路由；`workflow` 放 `AbstractBorrowWorkflow` 及借/还子类；`store` 放图书与记录；`event` 放成功事件、发布器、监听接口；`listener` 放通知与审计；`notice` 放邮件与 `SmsNoticeAdapter`；`legacy` 放不可修改的 `LegacySmsClient`；`service` 放 `LibraryService`；`config` 放两套装配；`app` 放入口；`exception` 放 `NotificationException`。

### minispring-tests

`support` 放测试 Bean、记录型通知器、故障 Bean；`framework` 放 T01–T13；`business` 放 T15–T17；`integration` 放 T14、T18；`failure` 放 F01–F05。测试不放在 core/demo 内，避免业务模块反向携带测试依赖。

## 4. 关键接口

| 接口/类型 | 作用 |
|---|---|
| `BeanDefinition` | 名称、实现类、作用域的不可变元数据；不持有实例 |
| `BeanDefinitionRegistry` | 保存/查找定义；重名由实现报错 |
| `BeanFactory` | 统一 `getBean(String)` / `getBean(Class<T>)` |
| `MiniApplicationContext` | 对外唯一入口；`AutoCloseable`；暴露 `getBeanAccessStats()` |
| `Scope` | 按作用域创建或复用对象 |
| `LifecycleManager` | 初始化回调、关闭时逆序销毁 |
| `MethodInvocation` / `MethodInterceptor` | 单次代理调用上下文与拦截器契约 |
| `MetricsBeanFactory` | 包装 `BeanFactory`，只统计外部 `getBean` |
| `VenueOperations` / `LibraryOperations` | 两个 demo 的对外业务接口 |
| `NoticeSender` | 两个 demo 各自的边界接口，不共享 |
| `BorrowSucceededEvent` | 借阅成功事实，通知与审计的共同输入 |

### 4.1 公开 API（实现基线）

```text
MiniApplicationContext implements AutoCloseable
  MiniApplicationContext()          // 生产装配，ADR-006
  MiniApplicationContext(TraceSink) // 测试装配，注入记录型轨迹
  void register(String name, Class<?> beanClass, ScopeType scopeType)
  void start()
  Object getBean(String name)
  <T> T getBean(Class<T> type)
  BeanAccessStats getBeanAccessStats()
  void close()
```

约束：`register` 只在 `NEW` 状态保存 `BeanDefinition`；`start` 只切状态；`getBean` 才触发创建；`close` 可重复调用。每个 Context 独立装配 `SingletonScope`、`PrototypeScope`、`DefaultLifecycleManager`、`ProxyFactory(SystemLoggerTraceSink)`，最外层只包装一次 `MetricsBeanFactory`；接线细节见 ADR-006。

## 5. 对象管理边界

由容器管理：`VenueService`、`VenueStore`、两个场地 `NoticeSender` 实现、`LibraryService`、`BorrowWorkflow`、`ReturnWorkflow`、`StudentPolicy`、`TeacherPolicy`、`BorrowPolicyRouter`、`BookStore`、`BorrowRecordStore`、`BorrowEventPublisher`、`NoticeListener`、`AuditListener`、`SmsNoticeAdapter`、`LegacySmsClient`。

由业务直接 `new`：`Book`、`BorrowRequest`、`BorrowRecord` 等领域数据，不注册为 Bean，也不依赖容器。

singleton 同时保存两份引用：原始目标（用于 `@Destroy`）与对外对象（可能是代理）。不能把代理当目标，也不能把目标直接暴露给需要增强的调用方。

## 6. 可选扫描的接入位置

```text
@Component 类 -> ComponentScanner 发现 -> 生成 BeanDefinition
             -> 同一个 BeanDefinitionRegistry -> 复用 Factory/Scope/DI/Lifecycle/AOP
```

扫描只增加定义来源，不得直接 `new`、不得执行 `@Init`、不得生成代理；扫描包名由应用传入，core 不反向依赖业务模块。决策见 ADR-004，范围说明见 `03` §2。

## 7. 结构约束

- 接口只放在边界：容器 API、两个业务 API、通知边界、事件监听边界；内部实现类不先抽接口。
- 不硬套 `controller/repository/dto` 分层，`api/service/store/notice/config/app` 足够。
- 异常信息要能定位问题：bean 名称、期望类型、实际类型、候选列表、依赖路径。
