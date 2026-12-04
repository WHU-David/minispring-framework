# 测试计划

## 1. 测试分层

| 层 | 位置 | 目的 |
|---|---|---|
| 框架单元测试 | `tests/framework` | 证明注册、查找、DI、作用域、生命周期、代理、统计语义 |
| 业务单元测试 | `tests/business` | 证明借阅规则、状态、策略、事件、适配器 |
| 集成测试 | `tests/integration` | 用真实容器装配场地/图书并验证 AOP |
| 异常测试 | `tests/failure` | 证明错误输入与错误状态被明确拒绝 |

测试不放在 core/demo 模块，统一在 `minispring-tests`。业务示例运行成功不能替代框架测试。

## 2. 环境与命令

- JDK 21（本机 21.0.8）
- Maven 3.9+
- 全量：`mvn clean verify`
- 定向：`mvn -pl minispring-tests -am -Dtest=类名#方法名 "-Dsurefire.failIfNoSpecifiedTests=false" test`
- 测试框架：JUnit 5；需要 mock final `LegacySmsClient` 时用 Mockito。

## 3. T01–T18

| ID | 类别 | 关键断言 | Owner | 状态 |
|---|---|---|---|---|
| T01 | 框架 | 注册后按名称与业务接口类型获取成功 | A | 未开始 |
| T02 | 框架 | singleton 两次获取同一最终引用；构造/初始化各一次 | B | 未开始 |
| T03 | 框架 | prototype 两次获取不同实例；各执行初始化 | B | 未开始 |
| T04 | 框架 | 构造器依赖 `A(B)` 正确解析；singleton 依赖按规则复用 | A | 未开始 |
| T05 | 框架 | 两个同类型候选无 `@Qualifier` 时报歧义 | A | 未开始 |
| T06 | 框架 | `@Qualifier` 指定名称成功；名称不存在/类型错误明确失败 | A | 未开始 |
| T07 | 框架 | `A->B->A` 报完整循环路径；创建标记复位 | A | 未开始 |
| T08 | 框架 | `@Init/@Destroy` 次数、逆序清理、重复 `close` 不重复释放 | B | 未开始 |
| T09 | 框架 | 轨迹 `log-enter/timer-start/target/timer-end/log-exit`；目标一次 | B | 未开始 |
| T10 | 框架 | 目标抛运行时异常：原异常传播，两层 `finally` 仍执行 | B | 未开始 |
| T11 | 框架 | 增强 Bean 经其他 Bean 接口注入仍经过代理；实现类获取明确失败 | B | 未开始 |
| T12 | 框架 | 装饰器外部 2 成功 + 1 失败统计准确；异常不被吞 | D | 未开始 |
| T13 | 框架 | 递归依赖不增加外部统计；装饰器不改变作用域/代理语义 | D | 未开始 |
| T14 | 集成 | 场地回执、记录数、通知内容正确；监控增强生效 | D | 未开始 |
| T15 | 业务 | 学生 14 天/教师 30 天；状态转换；失败不产生记录或事件 | C | 未开始 |
| T16 | 业务 | 成功事件通知/审计各一次；失败不触发；单监听器失败不阻断另一个 | C | 未开始 |
| T17 | 业务 | 短信适配器调用 `pushText` 一次；`true/false` 正确映射 | D | 未开始 |
| T18 | 集成 | 不改 core 即可装配图书 + 短信；AOP 仍生效 | D | 未开始 |

`B/V/L` 是验收场景，`T/F` 是自动化测试 ID；测试类按 T-ID 归属，测试包共享。场景映射：T14 覆盖 V01–V02；T15/T16 覆盖 L01–L05；T17 覆盖 L07–L08；T18 覆盖 L06。

## 4. 补充异常测试

| ID | 场景 | 期望 | Owner |
|---|---|---|---|
| F01 | 重复注册同名 Bean | `DuplicateBeanException`，不覆盖旧定义 | A |
| F02 | 获取未注册 Bean | `BeanNotFoundException`，消息含名称/类型 | A |
| F03 | 注册类有多个 public 构造器 | `InvalidBeanDefinitionException`，消息列出构造器 | A |
| F04 | `close()` 后 `getBean` | `ContainerClosedException` | B |
| F05 | 无接口类标 `@Monitored` | `ProxyCreationException`，消息说明需接口 | B |

至少选 2 项；本项目计划 5 项全覆盖。

## 5. 关键轨迹断言

T09/T14/T18 至少断言以下顺序，不能只断言“有输出”：

```text
log-enter -> timer-start -> target -> timer-end -> log-exit
```

异常路径 T10 断言：

```text
log-enter -> timer-start -> target -> timer-end -> log-exit -> 原异常
```

## 6. 测试台账

只记录真实执行结果。每次全量或定向测试追加一行；失败保留，不删除。

| 日期 | ID | 命令 | 环境 | 结果 | 证据/备注 |
|---|---|---|---|---|---|
| 待填 | T01 | `mvn -pl minispring-tests -am -Dtest=... "-Dsurefire.failIfNoSpecifiedTests=false" test` | JDK 21.0.8 / Maven 3.9.16 | 未开始 | 真实输出一行 |
| 待填 | T14 | `mvn clean verify` | JDK 21.0.8 / Maven 3.9.16 | 未开始 | 真实输出一行 |

当前状态：契约骨架已建立，测试类尚未实现；不得把本表任何“未开始”写成“通过”。

骨架构建记录（不是 T01–T18 通过）：

| 日期 | 命令 | 环境 | 结果 | 说明 |
|---|---|---|---|---|
| 2026-12-04 | `mvn -B -f pom.xml clean verify` | JDK 21.0.8 / Maven 3.9.16 | BUILD SUCCESS | 5 个模块编译通过；无测试执行；T01–T18 仍未开始 |
