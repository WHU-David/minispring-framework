# 团队分工

## 1. 原则

- 按包/模块分 ownership，不按方法分；一个人对一个包有最终解释权。
- 测试按 T-ID 归属，测试包共享；A↔B、C↔D 互审，D 的 `core/metrics` 由 A 或 B 复审。
- 文档由对应 owner 主写，组长只做一致性与范围评审，不代写 `01`/`02`/`05` 正文。
- 组长负责初始化、规范基线、最终审查与总 ZIP，不计入 A/B/C/D 工作包。
- `B/V/L` 是验收场景，`T/F` 是自动化测试；一个 T 可覆盖多个场景，不为每个场景硬造测试类。
- 分工只定范围、交付、验收和答辩主线，具体实现方法由 owner 决定。

## 2. 分工总表

| 人 | 主责模块 | 必须交付 | 自动化测试 | 验收场景 | 答辩主线 |
|---|---|---|---|---|---|
| A | `core`：`annotation`、`definition`、`factory`、`injection`、`context`、`exception`、`util` | 显式注册、`BeanDefinition`、按名/按类型查找、唯一 public 构造器 DI、循环依赖完整路径、Context 外观、`MiniApplicationContext` 签名、异常族 | T01、T04–T07；F01–F03 | — | 一个 Bean 从 `register` 到 `getBean` 的完整路径 |
| B | `core`：`scope`、`lifecycle`、`aop` | singleton/prototype、`@Init/@Destroy` 逆序销毁、JDK 接口代理、MethodInvocation、日志与计时链、异常传播 | T02、T03、T08–T11；F04–F05 | — | 一次 Bean 从创建后管理到调用增强 |
| C | `demo-library`：`api`、`domain`、`policy`、`workflow`、`store`、`event`、`listener`、`service` | 借阅与归还、图书三态、学生/教师策略、模板方法、成功事件与两个监听器 | T15、T16 | L01–L05 | 规则如何随身份、状态、流程变化 |
| D | `demo-venue` 全部；`core/metrics`；`demo-library` 的 `notice`、`legacy`、`config`、`app`；集成测试与打包 | 场地登记、`MetricsBeanFactory`、`SmsNoticeAdapter`、邮件/短信两套装配、集成测试、README 与最终打包 | T12–T14、T17、T18 | V01–V02、L06–L08 | 无侵入统计、第三方适配、两个 demo 集成 |

测试类放置：A/B 放 `tests/framework`、`tests/failure`；C 放 `tests/business`；D 放 `tests/framework`、`tests/business`、`tests/integration`。`tests/support`、`tests/integration` 的公共设施由 D 维护，测试类仍按 T-ID 归属。

四模型 `docs/08-four-models.md` 按节归属，验收时各讲自己那节：

| 节 | 内容 | 主写 |
|---|---|---|
| §1 | 问题模型 | A |
| §2 | 计算模型①：Bean 获取 | A |
| §3 | 计算模型②：图书借阅 | C |
| §4.1、§4.2 | 执行模型：普通获取、依赖装配与失败 | A |
| §4.3 | 执行模型：AOP 与业务协作 | B + C |
| §4.4 | 执行模型：关闭容器 | B |
| §5、§6 | 结构模型引用、模型与验证对应 | D 汇总 |

## 3. 接口交接

以下公共契约即实现基线，已落在代码契约文件与 `01-architecture` §4.1，实现时不得静默改名或改语义；确需变更走“写 ADR → 通知全员 → 更新受影响测试 → 合并”。

- A 提供：`BeanDefinition`、`BeanDefinitionRegistry`、`BeanFactory`、`MiniApplicationContext` 公开方法、异常族。
- B 提供：`Scope`、`ScopeType`、`LifecycleManager`、`ProxyFactory`、`MethodInvocation`、`MethodInterceptor`、`TraceSink`。
- C 提供：`LibraryOperations`、`BookStatus`、`BorrowerType`、`BorrowRecord`、`BorrowSucceededEvent`、`BorrowEventListener`。
- D 提供：`VenueOperations`；两个 demo 各自的 `NoticeSender` 与邮件实现；`SmsNoticeAdapter`；`MetricsBeanFactory`、`BeanAccessStats`；测试支持类。

## 4. 评审与备份

- A↔B 互审（A 审 B 的 scope/lifecycle/AOP，B 审 A 的注册/DI/Context）；C↔D 互审；D 的 metrics 由 A 或 B 复审。
- 每人有一个备份人，保证答辩可互问；作者不能自审合并。
- 被问到对方模块时，至少能讲清接口、调用方向和测试证据。

## 5. 贡献率与个人总结

- 贡献率先按 25% × 4 记，最终按任务卡完成度、PR、真实测试证据、文档主写量微调，总和保持 100%。
- 个人总结 0.5–1 页，本人写，不能代笔；内容为负责模块、关键设计、遇到的 bug 与修复、测试证据、AI 使用与核对、体会。
- 答辩前 3 天交 D 汇总，D 只做排版与格式检查。

## 6. 任务卡

四份一页工作包在 `docs/tasks/`，与 `00` 附录中的 ADR、台账模板配合使用。
