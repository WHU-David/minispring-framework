# 团队分工

## 1. 原则

- 按包/模块分 ownership，不按方法分；一个人对一个包有最终解释权。
- 公共接口第 2 天冻结；改签名先 ADR、再通知、再改测试。
- A↔B、C↔D 互审；每人有一个备份人，保证答辩可互问。
- 分工文档只写工作包、交付、验收和答辩主线；具体实现方法由 owner 决定。
- 贡献率先按 25% × 4 记录，最终按任务卡、PR、测试证据、文档章节和答辩表现微调。

## 2. 总表

| 人 | 主责 | 必须交付 | 测试 | 文档/答辩 |
|---|---|---|---|---|
| A | `core`：`annotation`、`definition`、`factory`、`injection`、`context`、`exception`、`util` | 显式注册、`BeanDefinition`、按名/按类型查找、唯一 public 构造器 DI、循环依赖完整路径、Context 外观、异常族 | T01、T04–T07；F01–F04 | 核心结构图、Bean 创建时序、`01`/`02` 对应章节、ADR-001/002；答辩“一个 Bean 如何被创建和装配” |
| B | `core`：`scope`、`lifecycle`、`aop`、`aop/interceptor`、`aop/trace` | singleton/prototype、`@Init/@Destroy`、逆序销毁与异常继续、JDK 代理、MethodInvocation、日志/计时链、异常传播 | T02、T03、T08–T11；F05 | AOP 时序、`02` 生命周期/AOP、`05` 框架策略/代理/责任链；答辩“一次调用如何被增强” |
| C | `demo-library`：`api`、`domain`、`domain/state`、`policy`、`workflow`、`store`、`event`、`listener`、`service` | 借阅/归还、三态、学生/教师策略、模板方法、成功事件与两个监听器 | T15、T16；L01–L06 | 图书借阅计算模型、`05` 业务四模式、ADR-003/005；答辩“规则如何随身份/状态/流程变化” |
| D | `demo-venue` 全部；`core/metrics`；`demo-library` 的 `notice`、`legacy`、`config`、`app`、`exception`；`tests` 的 `support`、`integration` | 场地登记、MetricsBeanFactory、SmsNoticeAdapter、邮件/短信两套配置、集成测试、README/DOCX 汇总、最终打包 | T12–T14、T17、T18；L07、L08 | 模块依赖图、`03`/`04`/`06`、ADR-004；答辩“无侵入统计 + 第三方适配 + 可构建交付” |

## 3. 为什么这样配平

- A 是“定义—创建—注入—Context—异常”的深水区；B 是“作用域—生命周期—代理—拦截器”的第二深水区。把 `scope`/`lifecycle` 从 A 挪给 B，避免 A 成为单点瓶颈，也让 B 的答辩主线从“只会 AOP”变成“对象从创建后管理到调用增强”的完整链条。
- C 拿图书业务四个模式，规则密度最高；D 拿“统计装饰器 + 短信适配 + 场地 + 集成/构建”，横向最宽。
- 四人都是“一条深线 + 一条可见交付 + 一组测试 + 一段文档”，按设计深度、代码量、测试数、答辩复杂度配平，不按类数量平均。
- D 不是“只写文档”：`MetricsBeanFactory` 是框架装饰器，`SmsNoticeAdapter` 是必做适配器，T12/T17/T18 都是硬验收；文档只是汇总，不是替代代码。

## 4. 接口交接

第 2 天冻结以下公共契约：

- A 提供：`BeanDefinition`、`BeanDefinitionRegistry`、`BeanFactory`、`MiniApplicationContext` 公开方法、异常族。
- B 提供：`Scope`、`ScopeType`、`LifecycleManager`、`ProxyFactory`、`MethodInvocation`、`MethodInterceptor`、`TraceSink`。
- C 提供：`LibraryOperations`、`BookStatus`、`BorrowerType`、`BorrowRecord`、`BorrowSucceededEvent`、`BorrowEventListener`。
- D 提供：`VenueOperations`、两套 `NoticeSender`、`SmsNoticeAdapter`、`MetricsBeanFactory`、`BeanAccessStats`、测试支持类。

变更流程：写 ADR → 通知 A/B/C/D → 更新受影响测试 → 合并。不得在 PR 里静默改签名。

## 5. 评审与备份

- A↔B 互审：A 的注册/DI/Context 由 B 审；B 的 scope/lifecycle/AOP 由 A 审。
- C↔D 互审：C 的借阅规则/状态/事件由 D 审；D 的场地/适配/统计/集成由 C 审。
- 备份：A 备 B 的 AOP 入口与测试；B 备 A 的 Context 装配；C 备 D 的场地/适配；D 备 C 的借阅主流程。
- 每个 PR 至少 1 名非作者评审；作者不能自审合并。

## 6. 答辩分工

每人 5 分钟，必须包含“一条正常路径、一条异常路径、一个取舍”，并现场跑自己负责的测试：

| 人 | 答辩主线 | 现场证据 |
|---|---|---|
| A | 一个 Bean 从 `register` 到 `getBean` 的路径 | T01、T04、T07 |
| B | 一次调用如何穿过 scope/lifecycle/proxy/interceptors | T02、T08、T09、T10 |
| C | 借阅规则如何随身份/状态/流程变化 | T15、T16 |
| D | 无侵入统计、短信适配与可构建交付 | T12、T17、T18 |

互问备份：A↔B、C↔D。被问到对方模块时，至少能讲清接口、调用方向和测试证据。

## 7. 贡献率

默认 25% × 4。答辩前按以下证据微调，总和保持 100%：

- 合并的 PR 与任务卡完成度；
- 真实测试通过数与失败修复记录；
- 文档章节、图、ADR 的实际主写量；
- 集成、打包、答辩讲解与互问表现。

不提前拍“30/25/25/20”这类没有证据的数字；最终表写入 DOCX。

## 8. 推进节奏

| 阶段 | 重点 | 主要 owner |
|---|---|---|
| 阶段一 | 范围、模型、接口冻结、测试计划 | 全员；组长定 00/07 |
| 阶段二 | 注册、定义、DI、scope、lifecycle、Context | A + B |
| 阶段三 | JDK 代理、拦截器、Metrics、异常测试 | B + D |
| 阶段四 | 两个 demo 装配、T14–T18、文档与打包 | C + D，全员评审 |

## 9. 任务卡

具体任务卡在 `docs/tasks/`，每个工作包一页，不拆到方法级：

- `A-core-container.md`
- `B-scope-lifecycle-aop.md`
- `C-library-domain.md`
- `D-venue-metrics-adapter.md`
