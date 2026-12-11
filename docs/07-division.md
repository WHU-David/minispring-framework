# 团队分工

## 1. 原则

- 按包/模块划分责任，一个人对一个包有最终解释权。
- 测试按 T-ID 归属，测试类集中在 `minispring-tests`。
- 公共接口变更先写 ADR，再通知全员并更新受影响测试。
- 组长负责规范基线、最终审查与总 ZIP，不计入 A/B/C/D 工作包。
- 工作包编号与成员：A=蔡尚成，B=刘新宇，C=郑世超，D=张佳乐；任务卡文件名沿用编号，如 `A-core-container.md`。

## 2. 分工总表

| 成员 | 主责模块 | 必须交付 | 自动化测试 | 验收场景 | 答辩主线 |
|---|---|---|---|---|---|
| 蔡尚成（A） | `core`：`annotation`、`definition`、`factory`、`injection`、`context`、`exception` | 显式注册、`BeanDefinition`、按名/按类型查找、唯一 public 构造器 DI、循环依赖完整路径、Context 外观、异常族 | T01、T04–T07；F01–F03 | — | 一个 Bean 从 `register` 到 `getBean` 的完整路径 |
| 刘新宇（B） | `core`：`scope`、`lifecycle`、`aop` | singleton/prototype、`@Init/@Destroy` 逆序销毁、JDK 接口代理、MethodInvocation、日志与计时链、异常传播 | T02、T03、T08–T11；F04–F05 | — | 一次 Bean 从创建后管理到调用增强 |
| 郑世超（C） | `demo-library`：`api`、`domain`、`domain/state`、`policy`、`workflow`、`store`、`event`、`listener`、`service` | 借阅与归还、图书三态、学生/教师策略、模板方法、成功事件与两个监听器 | T15、T16 | L01–L05 | 规则如何随身份、状态、流程变化 |
| 张佳乐（D） | `demo-venue` 全部；`core/metrics`；`demo-library` 的 `notice`、`legacy`、`exception`、`config`、`app`；集成测试与打包 | 场地登记、`MetricsBeanFactory`、`SmsNoticeAdapter`、邮件/短信两套装配、集成测试、README 与最终打包 | T12–T14、T17、T18 | V01–V02、L06–L08 | 无侵入统计、第三方适配、两个 demo 集成 |

测试放置：A/B 放 `tests/framework`、`tests/failure`；C 放 `tests/business`；D 放 `tests/framework`、`tests/business`、`tests/integration`。`tests/support` 和 `tests/integration` 的公共设施由 D 维护，测试类仍按 T-ID 归属。

## 3. 接口交接

以下公共契约是实现基线，落在代码契约与 `01-architecture` §4.1；确需变更时走“写 ADR → 通知全员 → 更新受影响测试 → 合并”。

- A 提供：`BeanDefinition`、`BeanDefinitionRegistry`、`BeanFactory`、`MiniApplicationContext` 公开方法、异常族。
- B 提供：`Scope`、`ScopeType`、`LifecycleManager`、`ProxyFactory`、`MethodInvocation`、`MethodInterceptor`、`TraceSink`。
- C 提供：`LibraryOperations`、`BookStatus`、`BorrowerType`、`BorrowRecord`、`BorrowSucceededEvent`、`BorrowEventListener`。
- D 提供：`VenueOperations`；两个 demo 各自的 `NoticeSender` 与邮件实现；`SmsNoticeAdapter`；`MetricsBeanFactory`、`BeanAccessStats`；测试支持类。

## 4. 评审

- A↔B 互审，C↔D 互审；D 的 `core/metrics` 由 A 或 B 复审。
- 作者不能自审合并；被问到对方模块时，至少能讲清接口、调用方向和测试证据。

## 5. 贡献率

四名成员各 25%，与任务卡完成度、真实测试证据和文档主写量一致，总和 100%。个人总结由本人确认，内容覆盖负责模块、关键设计、问题修复、测试证据和 AI 使用核对。
