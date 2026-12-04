# 架构设计

## 1. 目标与边界

MiniSpring 负责四件事：对象定义与注册、构造器依赖装配、作用域与生命周期、基于接口的透明方法增强。业务 demo 只负责业务规则和对象协作，不实现容器机制。

明确不做：字段/Setter/集合注入、`BeanPostProcessor`、类代理、事务、切点表达式、多线程容器、数据库、前端、登录、HTTP API、真实短信网关。可选扫描与命令队列不实现，只保留设计说明。

## 2. 模块与依赖

| 模块 | 职责 | 允许依赖 |
|---|---|---|
| `minispring-core` | 定义、注册、工厂、构造器注入、作用域、生命周期、JDK 代理、拦截器、统计装饰器 | 仅 JDK |
| `demo-venue` | 场地登记、回执、通知、计数；验证 `@Qualifier` 与接口代理 | `minispring-core` |
| `demo-library` | 借阅/归还、策略、状态、模板方法、事件、短信适配 | `minispring-core` |
| `minispring-tests` | 框架、业务、集成、异常测试 | 三个模块 + JUnit 5 + Mockito |

依赖方向固定为：

```text
minispring-tests -> demo-venue  -> minispring-core
                 -> demo-library -> minispring-core
```

`minispring-core` 不得出现任何 `edu.course.demo.*` 引用；两个 demo 不得互相依赖，也不建 `demo-common`。两个 demo 各自定义 `NoticeSender`，同名但属于不同限界上下文。

## 3. 包职责

### minispring-core

| 包 | 职责 | Owner |
|---|---|---|
| `annotation` | `@Qualifier`、`@Init`、`@Destroy`、`@Monitored` | A |
| `definition` | `BeanDefinition`、`BeanDefinitionRegistry` | A |
| `factory` | `BeanFactory`、`DefaultBeanFactory` | A |
| `injection` | 唯一 public 构造器解析、参数依赖解析、循环依赖检测 | A |
| `context` | `MiniApplicationContext` 外观，串起注册、启动、获取、关闭 | A |
| `exception` | 统一异常族与清晰错误信息 | A |
| `scope` | `Scope`、singleton/prototype 策略 | B |
| `lifecycle` | `@Init/@Destroy`、逆序销毁、异常继续 | B |
| `aop` | `ProxyFactory`、`MethodInvocation`、JDK 代理 | B |
| `aop.interceptor` | 日志、计时拦截器与固定顺序 | B |
| `aop.trace` | `TraceSink`，测试可记录轨迹 | B |
| `metrics` | `MetricsBeanFactory`、`BeanAccessStats` | D |
| `util` | 反射与命名小工具，不放业务逻辑 | A |

### demo-venue

`api` 放 `VenueOperations`；`service` 放 `VenueService`；`store` 放内存登记记录；`notice` 放 `NoticeSender` 及邮件/记录实现；`config` 放显式注册；`app` 放入口。`reserve` 标 `@Monitored`，构造器用 `@Qualifier("emailNotice")`。

### demo-library

`api` 放 `LibraryOperations`；`domain` 放 `Book`、`BookStatus`、`BorrowerType`、`BorrowRequest`、`BorrowRecord`；`domain.state` 放三态对象；`policy` 放学生/教师策略与路由；`workflow` 放 `AbstractBorrowWorkflow` 及借/还子类；`store` 放图书与记录；`event` 放成功事件、发布器、监听接口；`listener` 放通知与审计；`notice` 放邮件与 `SmsNoticeAdapter`；`legacy` 放不可修改的 `LegacySmsClient`；`service` 放 `LibraryService`；`config` 放邮件/短信两套装配；`app` 放入口；`exception` 放 `NotificationException`。

### minispring-tests

`support` 放测试 Bean、记录型通知器、故障 Bean；`framework` 放 T01–T13；`business` 放 T15–T17；`integration` 放 T14、T18；`failure` 放 F01–F05。`T/F` 是自动化测试 ID，`B/V/L` 是验收场景；一个 T 可以覆盖多个场景。测试不放在 core/demo 模块内，避免业务模块反向携带测试依赖。

## 4. 关键接口

| 接口/类型 | 作用 |
|---|---|
| `BeanDefinition` | 名称、实现类、作用域的不可变元数据；不持有实例 |
| `BeanDefinitionRegistry` | 保存/查找定义；重复名称由实现报错 |
| `BeanFactory` | 统一 `getBean(String)` / `getBean(Class<T>)` |
| `MiniApplicationContext` | 对外唯一入口；实现 `AutoCloseable`；暴露 `getBeanAccessStats()` |
| `Scope` | 按作用域创建或复用对象 |
| `LifecycleManager` | 初始化回调、关闭时逆序销毁 |
| `MethodInvocation` | 单次代理调用的上下文；`proceed()` 顺序推进 |
| `MethodInterceptor` | 日志/计时拦截器统一契约 |
| `MetricsBeanFactory` | 包装 `BeanFactory`，只统计外部 `getBean` |
| `VenueOperations` / `LibraryOperations` | 两个 demo 的对外业务接口 |
| `NoticeSender` | 两个 demo 各自的边界接口，不共享 |
| `BorrowSucceededEvent` | 借阅成功事实，通知与审计的共同输入 |

### 4.1 公开 API 冻结清单

`MiniApplicationContext` 是任务书要求的外部入口，阶段二实现；签名先冻结如下，A/B/C/D 以这份清单交接，不在实现时静默改名：

```text
MiniApplicationContext implements AutoCloseable
  void register(String name, Class<?> beanClass, ScopeType scopeType)
  void start()
  Object getBean(String name)
  <T> T getBean(Class<T> type)
  BeanAccessStats getBeanAccessStats()
  void close()
```

约束：`register` 只允许在 `NEW` 状态保存 `BeanDefinition`；`start` 只切换状态；`getBean` 才触发创建；`close` 可重复调用。实现类落地前，不创建空壳类，避免“有文件无行为”。

## 5. 对象管理边界

由容器管理：`VenueService`、`VenueStore`、`NoticeSender` 实现、`LibraryService`、`BorrowPolicyRouter`、`BorrowRecordStore`、`BorrowEventPublisher`、两个监听器、`SmsNoticeAdapter` 等协作组件。

由业务直接创建：`Book`、`BorrowRequest`、`BorrowRecord` 等领域数据对象。它们不需要注册为 Bean，也不应依赖容器。

容器同时保存两份引用：singleton 的原始目标对象（用于 `@Destroy`）与对外对象（可能是代理）。不能把代理当目标，也不能把目标直接暴露给需要增强的调用方。

## 6. 可选扫描的接入位置

选做扫描不实现，但扩展点必须讲清：

```text
@Component 类
  -> ComponentScanner 发现
  -> 生成 BeanDefinition
  -> 交给同一个 BeanDefinitionRegistry
  -> 之后完全复用 BeanFactory / Scope / DI / Lifecycle / AOP
```

扫描器只负责“发现并登记定义”，不得直接 `new`、不得执行 `@Init`、不得生成代理。`minispring-core` 不能反向依赖业务模块；扫描包名由应用传入，core 只处理传入的类集合。

## 7. 结构约束

- 公共接口只在边界：容器 API、两个业务 API、通知边界、事件监听边界。内部实现类不先抽接口。
- 不用 `controller/repository/dto` 硬套分层；这是内存应用，`api/service/store/notice/config/app` 足够。
- 异常信息必须能定位问题：bean 名称、期望类型、实际类型、候选列表、依赖路径。
- 四张图的 PlantUML 源在 `docs/diagrams/`：模块依赖、核心结构、Bean 创建时序、AOP 时序。
