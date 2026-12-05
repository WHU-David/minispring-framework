# 团队分工

## 1. 原则

- 组长负责初始化、规范基线、接口冻结组织、最终审查和总 ZIP；这些职责不进入 A/B/C/D 工作包。A/B/C/D 只对模块、测试、文档章节和答辩负责。
- 按包/模块分 ownership，不按方法分；一个人对一个包有最终解释权。
- 文档由对应 owner 主写，组长只做一致性与范围评审，不代写 `01`/`02`/`05` 的正文。
- 代码按包 ownership；测试按 T-ID ownership。`tests/framework`、`tests/business`、`tests/failure` 是共享测试区，不按包切 owner。
- `B/V/L` 是验收场景，`T/F` 是自动化测试 ID；一个 T 可以覆盖多个场景，不要为每个 L/V 场景硬造一个测试类。
- 公共接口第 2 天冻结；改签名先 ADR、再通知、再改测试。
- A↔B、C↔D 互审；D 的 `core/metrics` 由 A 或 B 复审。每人有一个备份人，保证答辩可互问。
- 分工文档只写工作包、交付、验收和答辩主线；具体实现方法由 owner 决定。
- 贡献率先按 25% × 4 记录，最终按任务卡、PR、测试证据、文档章节和答辩表现微调；组长额外工作不重复计入 ABCD 份额。

## 2. 总表

| 人 | 主责 | 必须交付 | 自动化测试 | 验收场景 | 文档/答辩 |
|---|---|---|---|---|---|
| A | `core`：`annotation`、`definition`、`factory`、`injection`、`context`、`exception`、`util` | 显式注册、`BeanDefinition`、按名/按类型查找、唯一 public 构造器 DI、循环依赖完整路径、Context 外观、`MiniApplicationContext` 公开签名、异常族 | T01、T04–T07；F01–F03 | — | 核心结构图、Bean 创建时序、`01`/`02` 对应章节、ADR-001/002、`05` P01/P03；答辩“一个 Bean 如何被创建和装配” |
| B | `core`：`scope`、`lifecycle`、`aop`、`aop/interceptor`、`aop/trace` | `ScopeType`、singleton/prototype、`@Init/@Destroy`、逆序销毁与异常继续、JDK 代理、MethodInvocation、日志/计时链、异常传播 | T02、T03、T08–T11；F04–F05 | — | AOP 时序、`02` 生命周期/AOP、`05` P02/P04/P05；答辩“一次 Bean 从创建后管理到调用增强” |
| C | `demo-library`：`api`、`domain`、`domain/state`、`policy`、`workflow`、`store`、`event`、`listener`、`service` | 借阅/归还、三态、学生/教师策略、模板方法、成功事件与两个监听器 | T15、T16 | 覆盖 L01–L05 | 图书借阅计算模型、`05` P07–P10、ADR-003/005；答辩“规则如何随身份/状态/流程变化” |
| D | `demo-venue` 全部；`core/metrics`；`demo-library` 的 `notice`、`legacy`、`config`、`app`、`exception`；`tests` 的 `support`、`integration` | 场地登记、MetricsBeanFactory、SmsNoticeAdapter、邮件/短信两套配置、集成测试、README/DOCX 汇总、最终打包清单 | T12–T14、T17、T18 | 覆盖 V01–V02、L06–L08 | 模块依赖图、`03`/`04`/`06` 汇总（正文由各 owner 提供）、ADR-004、`05` P06/P11；答辩“无侵入统计 + 第三方适配 + 两个 demo 集成” |

测试类放置：A/B 放 `tests/framework`、`tests/failure`；C 放 `tests/business`；D 放 `tests/framework`、`tests/business`、`tests/integration`。`tests/support`、`tests/integration` 的公共设施由 D 维护，测试类仍按 T-ID 归属，D 不独占其他层。

四模型文档 `docs/08-four-models.md` 按节归属，验收时各讲自己那节：

| 节 | 内容 | 主写 |
|---|---|---|
| §1 | 问题模型 | A |
| §2 | 计算模型①：Bean 获取 | A |
| §3 | 计算模型②：图书借阅 | C |
| §4.1、§4.2 | 执行模型：普通获取、依赖装配与失败 | A |
| §4.3 | 执行模型：AOP 与业务协作 | B + C |
| §4.4 | 执行模型：关闭容器 | B |
| §5、§6 | 结构模型引用、模型与验证对应 | D 汇总 |

## 3. 为什么这样配平

- A 是“定义—创建—注入—Context—异常”的深水区；B 是“作用域—生命周期—代理—拦截器”的第二深水区。把 `scope`/`lifecycle` 从 A 挪给 B，避免 A 成为单点瓶颈，也让 B 的答辩主线从“只会 AOP”变成“对象从创建后管理到调用增强”的完整链条。
- C 拿图书业务四个模式，规则密度最高；D 拿“统计装饰器 + 短信适配 + 场地 + 集成/构建”，横向最宽。
- 四人都是“一条深线 + 一条可见交付 + 一组测试 + 一段文档”，按设计深度、代码量、测试覆盖面、答辩复杂度综合配平，不按类数量或测试条数平均。
- D 不是“只写文档”：`MetricsBeanFactory` 是框架装饰器，`SmsNoticeAdapter` 是必做适配器，T12/T13/T14/T17/T18 都是硬验收；文档只是汇总，不替代代码。
- A 的测试量与 B 接近，D 的横向跨度最大；因此 D 的 `03/04/06` 只做汇总和格式，正文由各 owner 提供；F04（关闭后获取）由 B 独立测试、A 修复，避免 A 过载并形成交叉验证。

## 4. 接口交接

以下公共契约即为**实现基线**，已分别落在代码契约文件与 `01-architecture` §4.1，实现时不得静默改名或改语义（不单独组织冻结会）：

- A 提供：`BeanDefinition`、`BeanDefinitionRegistry`、`BeanFactory`、`MiniApplicationContext` 公开方法（见 `01-architecture` §4.1）、异常族。
- B 提供：`Scope`、`ScopeType`、`LifecycleManager`、`ProxyFactory`、`MethodInvocation`、`MethodInterceptor`、`TraceSink`。
- C 提供：`LibraryOperations`、`BookStatus`、`BorrowerType`、`BorrowRecord`、`BorrowSucceededEvent`、`BorrowEventListener`。
- D 提供：`VenueOperations`；`demo-venue` 的 `NoticeSender` 接口与邮件/记录实现；`demo-library` 的 `NoticeSender` 接口与邮件实现；`SmsNoticeAdapter`；`MetricsBeanFactory`；`BeanAccessStats`；测试支持类。

变更流程：写 ADR → 通知 A/B/C/D → 更新受影响测试 → 合并。不得在 PR 里静默改签名。## 5. 评审与备份

- A↔B 互审：A 的注册/DI/Context 由 B 审；B 的 scope/lifecycle/AOP 由 A 审。
- C↔D 互审：C 的借阅规则/状态/事件由 D 审；D 的场地/短信适配/集成由 C 审；D 的 `core/metrics` 由 A 或 B 复审。
- 备份：A 备 B 的 AOP 入口与测试；B 备 A 的 Context 装配；A 或 B 备 D 的 metrics；C 备 D 的场地/适配；D 备 C 的借阅主流程。
- 每个 PR 至少 1 名非作者评审；作者不能自审合并。

## 6. 答辩分工

每人 5 分钟，必须包含“一条正常路径、一条异常路径、一个取舍”，并现场跑自己负责的代表性测试；其余测试用真实台账补充，不要求在 5 分钟内全部跑完：

| 人 | 答辩主线 | 现场证据 |
|---|---|---|
| A | 一个 Bean 从 `register` 到 `getBean` 的路径 | T01、T04、T07 |
| B | 一次 Bean 从 scope/lifecycle 到 proxy/interceptors 的管理与调用 | T02、T08、T09、T10；F04 |
| C | 借阅规则如何随身份/状态/流程变化 | T15、T16；L01–L05 场景 |
| D | 无侵入统计、短信适配与两个 demo 集成 | T12/T13（统计）、T14（场地）、T17/T18（适配/集成）；V01–V02、L06–L08 场景 |

互问备份：A↔B、C↔D；D 的 metrics 接受 A/B 追问。被问到对方模块时，至少能讲清接口、调用方向和测试证据。

## 7. 贡献率

默认 25% × 4。答辩前按以下证据微调，总和保持 100%：

- 合并的 PR 与任务卡完成度；
- 真实测试通过数与失败修复记录；
- 文档章节、图、ADR 的实际主写量；
- 集成、打包、答辩讲解与互问表现。

组长初始化和最终审查不计入 ABCD 工作包；这部分只在项目记录中说明，不挤占四人的技术贡献份额。不提前拍“30/25/25/20”这类没有证据的数字；最终表写入 DOCX。

## 8. 推进节奏

| 阶段 | 重点 | 主要 owner |
|---|---|---|
| 阶段一 | 范围、模型、接口冻结、测试计划 | 全员 A/B/C/D；组长完成初始化与基线，不占 ABCD 工作包 |
| 阶段二 | 注册、定义、DI、scope、lifecycle、Context | A + B |
| 阶段三 | JDK 代理、拦截器、Metrics、异常测试 | B + D；A 提供异常契约，F01–F03 由 A 负责，F04 由 B 独立测试 |
| 阶段四 | 两个 demo 装配、T14–T18、文档与打包 | C + D，全员评审；组长最终审查/总 ZIP 不占 ABCD 工作包 |

## 9. 个人总结

任务书要求每个同学提交个人总结，计入最终 DOCX：

- 每人 0.5–1 页，必须本人写，不能由 D 代写；D 只做汇总、排版和格式检查。
- 内容：负责模块、关键设计/代码、遇到的 bug 与修复、测试证据、AI 使用与核对、个人体会。
- 答辩前 3 天交给 D 汇总；逾期未交视为未完成个人交付。
- 组长本人也提交个人总结，但不计入 ABCD 工作包。

## 10. 任务卡

具体任务卡在 `docs/tasks/`，每个工作包一页，不拆到方法级：

- `A-core-container.md`
- `B-scope-lifecycle-aop.md`
- `C-library-domain.md`
- `D-venue-metrics-adapter.md`
