# 测试计划

## 1. 分层与命令

四层，测试统一放 `minispring-tests`，不放在 core/demo 内：`framework`（T01–T13）、`business`（T15–T17）、`integration`（T14、T18）、`failure`（F01–F05）。业务示例运行成功不能替代框架测试。

- 环境：JDK 21（本机 21.0.8）、Maven 3.9+、JUnit 5，mock final `LegacySmsClient` 用 Mockito。
- 全量：`mvn clean verify`
- 定向：`mvn -pl minispring-tests -am -Dtest=类名#方法名 "-Dsurefire.failIfNoSpecifiedTests=false" test`

## 2. T01–T18

| ID | 类别 | 关键断言 | Owner | 状态 |
|---|---|---|---|---|
| T01 | 框架 | 注册后按名称与业务接口类型获取成功 | A | 已通过 |
| T02 | 框架 | singleton 两次获取同一最终引用；构造/初始化各一次 | B | 已通过 |
| T03 | 框架 | prototype 两次获取不同实例；各执行初始化 | B | 已通过 |
| T04 | 框架 | 构造器依赖 `A(B)` 正确解析；singleton 依赖按规则复用 | A | 已通过 |
| T05 | 框架 | 两个同类型候选无 `@Qualifier` 时报歧义 | A | 已通过 |
| T06 | 框架 | `@Qualifier` 指定名称成功；名称不存在/类型错误明确失败 | A | 已通过 |
| T07 | 框架 | `A->B->A` 报完整循环路径；创建标记复位 | A | 已通过 |
| T08 | 框架 | `@Init/@Destroy` 次数、逆序清理、重复 `close` 不重复释放 | B | 已通过 |
| T09 | 框架 | 轨迹 `log-enter/timer-start/target/timer-end/log-exit`；目标一次 | B | 已通过 |
| T10 | 框架 | 目标抛运行时异常：原异常传播，两层 `finally` 仍执行 | B | 已通过 |
| T11 | 框架 | 增强 Bean 经其他 Bean 接口注入仍经过代理；实现类获取明确失败 | B | 已通过 |
| T12 | 框架 | 装饰器外部 2 成功 + 1 失败统计准确；异常不被吞 | D | 已通过 |
| T13 | 框架 | 递归依赖不增加外部统计；装饰器不改变作用域/代理语义 | D | 已通过（T13a 计数/作用域；T13b 生产装配下的代理语义） |
| T14 | 集成 | 场地回执、记录数、通知内容正确；监控增强生效 | D | 已通过（2026-12-11） |
| T15 | 业务 | 学生 14 天/教师 30 天；状态转换；失败不产生记录或事件 | C | 已通过（2026-12-07） |
| T16 | 业务 | 成功事件通知/审计各一次；失败不触发；单监听器失败不阻断另一个 | C | 已通过（2026-12-07） |
| T17 | 业务 | 短信适配器调用 `pushText` 一次；`true/false` 正确映射 | D | 已通过 |
| T18 | 集成 | 不改 core 即可装配图书 + 短信；AOP 仍生效 | D | 已通过（2026-12-11，两套装配、默认 Context 与 AOP） |

场景映射：T14 覆盖 V01–V02；T15/T16 覆盖 L01–L05；T17 覆盖 L07–L08；T18 覆盖 L06。

## 3. 补充异常测试

| ID | 场景 | 期望 | Owner |
|---|---|---|---|
| F01 | 重复注册同名 Bean | `DuplicateBeanException`，不覆盖旧定义 | A |
| F02 | 获取未注册 Bean | `BeanNotFoundException`，消息含名称/类型 | A |
| F03 | 注册类有多个 public 构造器 | `InvalidBeanDefinitionException`，消息列出构造器 | A |
| F04 | `close()` 后 `getBean` | `ContainerClosedException` | B |
| F05 | 无接口类标 `@Monitored` | `ProxyCreationException`，消息说明需接口 | B |

任务书要求至少 2 项，本项目 5 项全覆盖。

## 4. 关键轨迹

T09/T14/T18 断言顺序，不能只断言“有输出”：

```text
log-enter -> timer-start -> timer-end -> log-exit
```

`AopTest` 的测试目标会在方法内部自己写入 `target`，因此它的断言是五段；`VenueService`/`LibraryService` 不写 `target`，真实业务轨迹是四段。不要把测试目标的自记标记误当成框架拦截器的输出。

T10 异常路径断言同一顺序后原异常再抛出，即 `...-> log-exit -> 原异常`。

## 5. 测试台账

只记录真实执行结果，未执行的测试不占行（状态见 §2）。每次全量或定向测试追加一行，失败保留不删。

| 日期 | ID | 命令 | 环境 | 结果 | 证据/备注 |
|---|---|---|---|---|---|
| 2026-12-05 | — | `mvn -B clean verify` | JDK 21.0.8 / Maven 3.9.16 | BUILD SUCCESS | 骨架复验：5 模块编译通过，surefire 无测试可执行 |
| 2026-12-05 | A：T01、T04–T07、F01–F03 | 离线 clean verify | Java 21 / Maven 3.9.16 | BUILD FAILURE | 本机缺少 Byte Buddy 依赖，测试尚未执行 |
| 2026-12-05 | A：T01、T04–T07、F01–F03 | mvn -B clean verify | Java 21 / Maven 3.9.16 | BUILD SUCCESS | 8 tests，0 failures/errors/skipped；作用域等使用测试协作者 |
| 2026-12-06 | 基线复验（D 接手前） | `mvn -B -s _local-maven-settings.xml clean verify` | JDK 21.0.11 / Maven 3.9.16 | BUILD SUCCESS | 8 tests；确认 A 的 5 个容器测试 + 3 个定义失败测试仍全绿 |
| 2026-12-06 | D：T12、T13（计数/作用域）、T17、场地业务与装配 | 同上 | JDK 21.0.11 / Maven 3.9.16 | BUILD SUCCESS | 21 tests，0 failures（新增 13 个：`MetricsBeanFactoryTest` 6、`SmsNoticeAdapterTest` 3、`VenueServiceTest` 2、`VenueWiringTest` 2） |
| 2026-12-07 | C：T15、T16 | `mvn -B clean verify` | JDK 21.0.8 / Maven 3.9.16 | BUILD SUCCESS | 18 tests，0 failures；`LibraryBorrowRulesTest` 7 例 + `LibraryBorrowEventTest` 3 例 |
| 2026-12-07 | 合并 main（含 C 的 T15/T16）后全量 | `mvn -B -s _local-maven-settings.xml clean verify` | JDK 21.0.11 / Maven 3.9.16 | BUILD SUCCESS | 31 tests，0 failures；合并冲突只在 README 与本节，已按“两边都不丢”解决 |
| 2026-12-07 | D：T18 装配部分（两套 `LibraryConfig` + `LibraryAssemblyTest`） | 同上 | JDK 21.0.11 / Maven 3.9.16 | BUILD SUCCESS | 34 tests，0 failures；邮件装配 30 天、短信装配 14 天、只换渠道时 `NoticeListener` 与工作流零改动；当时 AOP 仍待 B |
| 2026-12-10 | C：交付前复验（最新 main） | `mvn -B clean verify` | JDK 21.0.8 / Maven 3.9.16 | BUILD SUCCESS | 34 tests，0 failures；C 的 T15/T16 10 例保持通过 |
| 2026-12-07 | T01–T11、F01–F05 | `mvn -B -ntp -Dmaven.repo.local=bin/task-b-tools/m2 clean verify` | JDK 26（编译目标 21）/ Maven 3.9.16 | BUILD SUCCESS | 5 模块通过。18 tests，0 failures/errors/skipped |
| 2026-12-07 | T01–T11、F01–F05 | `mvn -B -o -ntp -Dmaven.repo.local=bin/task-b-tools/m2 clean verify` | JDK 21.0.10 / Maven 3.9.16 | BUILD SUCCESS | 5 模块通过。18 tests，0 failures/errors/skipped，其中 B 新增 10 项 |
| 2026-12-11 | T01–T11、F01–F05 | `mvn -B -o -ntp -Dmaven.repo.local=bin/task-b-tools/m2 -pl minispring-tests -am test` | JDK 21.0.10 / Maven 3.9.16 | BUILD SUCCESS | 推送前复验。18 tests，0 failures/errors/skipped |
| 2026-12-11 | B 分支同步 `main` 后全量 | `mvn -B -o -ntp -Dmaven.repo.local=bin/task-b-tools/m2 clean verify` | JDK 21.0.10 / Maven 3.9.16 | BUILD SUCCESS | 5 模块通过。44 tests，0 failures/errors/skipped |
| 2026-12-11 | 合并 B + A 无参 Context + D 入口/T13b/T14/T18 | `mvn -B -o -ntp clean verify` | JDK 21.0.8 / Maven 3.9.16 | BUILD SUCCESS | 5 模块通过。49 tests，0 failures/errors/skipped；新增 T13b 1、T14 2、默认 Context 生命周期 1，`LibraryAssemblyTest` 增加默认 Context/AOP 断言 |
| 2026-12-11 | 两个 demo 入口冒烟 | `java -cp <module>/target/classes;minispring-core/target/classes <Application>` | JDK 21.0.8 | SUCCESS | V01：回执/记录/计数正确；L01：14 天、`BORROWED`、记录 1、审计 1、归还 `AVAILABLE`；代理轨迹四段 |

当前状态见 §2。F01–F05 均已通过。

说明：本地因 `~/.m2` 不在工作区且中央仓库不可达，统一用工作区内仓库与镜像（`_local-maven-settings.xml`，位于仓库之外，不进提交包）；换到普通环境仍是标准 `mvn clean verify`。
