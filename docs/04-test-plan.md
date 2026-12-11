# 测试计划

## 1. 分层与命令

测试统一放在 `minispring-tests`，按职责分为 `framework`、`business`、`integration`、`failure` 四层；`support` 只放共享测试设施。业务示例运行成功不能替代框架测试。

- 环境：JDK 21、Maven 3.9+、JUnit 5；mock final `LegacySmsClient` 使用 Mockito。
- 全量：`mvn clean verify`
- 定向：`mvn -pl minispring-tests -am -Dtest=类名#方法名 "-Dsurefire.failIfNoSpecifiedTests=false" test`

## 2. T01–T18

| ID | 类别 | 关键断言 | 状态 |
|---|---|---|---|
| T01 | 框架 | 注册后按名称与业务接口类型获取成功 | 已通过 |
| T02 | 框架 | singleton 两次获取同一最终引用；构造/初始化各一次 | 已通过 |
| T03 | 框架 | prototype 两次获取不同实例；各执行初始化 | 已通过 |
| T04 | 框架 | 构造器依赖 `A(B)` 正确解析；singleton 依赖按规则复用 | 已通过 |
| T05 | 框架 | 两个同类型候选无 `@Qualifier` 时报歧义 | 已通过 |
| T06 | 框架 | `@Qualifier` 指定名称成功；名称不存在/类型错误明确失败 | 已通过 |
| T07 | 框架 | `A->B->A` 报完整循环路径；创建标记复位 | 已通过 |
| T08 | 框架 | `@Init/@Destroy` 次数、逆序清理、重复 `close` 不重复释放 | 已通过 |
| T09 | 框架 | 轨迹 `log-enter/timer-start/target/timer-end/log-exit`；目标一次 | 已通过 |
| T10 | 框架 | 目标抛运行时异常：原异常传播，两层 `finally` 仍执行 | 已通过 |
| T11 | 框架 | 增强 Bean 经其他 Bean 接口注入仍经过代理；实现类获取明确失败 | 已通过 |
| T12 | 框架 | 装饰器外部 2 成功 + 1 失败统计准确；异常不被吞 | 已通过 |
| T13 | 框架 | 递归依赖不增加外部统计；装饰器不改变作用域/代理语义（`MetricsProxyTest`，含 T13b） | 已通过 |
| T14 | 集成 | 场地回执、记录数、通知内容正确；监控增强生效（`VenueIntegrationTest`） | 已通过 |
| T15 | 业务 | 学生 14 天/教师 30 天；状态转换；失败不产生记录或事件 | 已通过 |
| T16 | 业务 | 成功事件通知/审计各一次；失败不触发；单监听器失败不阻断另一个 | 已通过 |
| T17 | 业务 | 短信适配器调用 `pushText` 一次；`true/false` 正确映射 | 已通过 |
| T18 | 集成 | 不改 core 即可装配图书 + 短信/邮件；AOP 仍生效（`LibraryAssemblyTest`、`LibraryAopIntegrationTest`） | 已通过 |

场景映射：T14 覆盖 V01–V02；T15/T16 覆盖 L01–L05；T17 覆盖 L07–L08；T18 覆盖 L06。

## 3. 补充异常测试

| ID | 场景 | 期望 |
|---|---|---|
| F01 | 重复注册同名 Bean | `DuplicateBeanException`，不覆盖旧定义 |
| F02 | 获取未注册 Bean | `BeanNotFoundException`，消息含名称/类型 |
| F03 | 注册类有多个 public 构造器 | `InvalidBeanDefinitionException`，消息列出构造器 |
| F04 | `close()` 后 `getBean` | `ContainerClosedException` |
| F05 | 无接口类标 `@Monitored` | `ProxyCreationException`，消息说明需接口 |

任务书要求至少 2 项，本项目 5 项全覆盖。

## 4. 关键轨迹

T09/T14/T18 断言顺序，不能只断言“有输出”：

```text
log-enter -> timer-start -> timer-end -> log-exit
```

`AopTest` 的测试目标会在方法内部自己写入 `target`，因此它的断言是五段；`VenueService`/`LibraryService` 不写 `target`，真实业务轨迹是四段。不要把测试目标的自记标记误当成框架拦截器的输出。

T10 异常路径断言同一顺序后原异常再抛出，即 `...-> log-exit -> 原异常`。

## 5. 最终测试台账

| 日期 | 范围 | 命令 | 环境 | 结果 | 证据 |
|---|---|---|---|---|---|
| 2026-12-11 | T01–T18、F01–F05 | `mvn -B -o -ntp clean verify` | JDK 21.0.8 / Maven 3.9.16 | BUILD SUCCESS | 5 模块通过；15 个测试类共 56 tests，0 failures，0 errors，0 skipped |
| 2026-12-11 | 两个 demo 入口 | `java -cp <module>/target/classes;minispring-core/target/classes <Application>` | JDK 21.0.8 | SUCCESS | V01：回执/记录/计数正确；L01：14 天、`BORROWED`、记录 1、审计 1、归还 `AVAILABLE`；代理轨迹四段 |

F01–F05 均已通过。交付前的最后一次全量结果以本表为准；此前迭代记录不进入交付文档。
