# AI 使用说明

## 1. 边界

- 允许 AI 参与需求梳理、设计、代码、测试、调试、文档，不要求手写比例。
- AI 生成代码必须由 owner 逐行理解、运行验证、能脱稿讲；讲不清的不合并。
- 不把 AI 给的“预期输出”当真实结果，只认 `mvn clean verify` 的真实输出。
- 不向外部工具输入密钥与真实个人信息，不复制现成 IoC/AOP 容器核心源码。
- 不提交完整提示词，只记录代表性决策与核对方式。

## 2. 记录表

每次有代表性的 AI 参与追加一行；评估只回答三问——解决什么真问题、增加多少复杂度、保护什么变化；结论只能是 `ACCEPT / MODIFY / REJECT`。

| 日期 | 工具 | 任务 | 涉及文件 | 人工核对 | 验证 | 决策 |
|---|---|---|---|---|---|---|
| 2026-12-10 | Doubao | C 交付审查：业务规则、测试证据与 B07 缺口 | `docs/tasks/C-library-domain.md` | 逐条对照任务书 B01–B07、L01–L05；确认 B07 无证据，不写成通过 | `mvn -B clean verify`：34 tests，0 failures | ACCEPT |
| 2026-12-10 | Doubao | C↔D 互审：图书装配与短信适配 | `LibraryConfig`、`LibraryEmailConfig`、`LibrarySmsConfig`、`SmsNoticeAdapter`、`LibraryAssemblyTest` | 核对单一 `NoticeSender`、`attachListeners` 一次、入口 seed、`false → NotificationException` | T17/T18 装配测试 34 tests | MODIFY：D 的入口需补 seed，`attachListeners` 加一次性说明 |
| 2026-12-10 | Doubao | C 答辩材料与个人总结整理 | 主项目目录 `C-答辩材料.md`、`C-个人总结.md` | 与代码、测试、任务卡逐项核对，不虚构未实现项 | 文档交叉检查；`04` 台账有真实 34-test 记录 | ACCEPT |
| 2026-12-07 | Codex | B 作用域、生命周期与代理 | `scope`、`lifecycle`、`aop`、B 验收测试 | 评审时核对代理创建失败的登记时机、逆序销毁与异常汇总 | JDK 21.0.10 下 `clean verify` 通过，见 `04` §5 | ACCEPT |
| 2026-12-11 | Doubao | 全项目收口：合并 B、无参 Context、两个入口、T13b/T14/T18、最终打包 | `MiniApplicationContext`、`VenueApplication`、`LibraryApplication`、`VenueIntegrationTest`、`LibraryAssemblyTest`、`MetricsBeanFactoryTest`、`README`、`ADR-006` | 逐项核对接口契约、代理轨迹、统计边界与 demo 输出；`target` 只作为测试目标自记标记，不写进业务代码 | `mvn -B -o -ntp clean verify`：49 tests，0 failures；两个入口冒烟通过 | ACCEPT |

## 3. 阶段一：任务书冲突核对

任务书第九节要求让 AI 识别设计与任务书的冲突假设。结论只有“一致 / 已修正”。

| 编号 | AI 的假设或倾向 | 任务书依据 | 结论 | 处理 |
|---|---|---|---|---|
| C1 | 用 `@Component` 扫描自动发现 Bean，省掉手工注册 | 三节：必做 Bean 均由应用显式 `register(...)`；扫描为选做 | 已修正 | 不做扫描（ADR-004） |
| C2 | 用 `@Autowired` 标记注入点 | 三节：基础方案不使用 `@Component`，无须 `@Autowired` | 已修正 | 仅构造器 + `@Qualifier` |
| C3 | 支持字段注入或 Setter 注入，更“像 Spring” | 二节 DI：仅支持唯一 public 构造器及参数注入 | 已修正 | 只做构造器注入（ADR-002） |
| C4 | 在 `register` 时就创建对象 | 3.1：`register` 在 NEW 状态，不能注册即 `new` | 已修正 | 懒创建，`getBean` 才实例化 |
| C5 | 把统计计数写在 `DefaultBeanFactory` 内 | 4.5：用装饰器包装 `BeanFactory`，不得变成统计空壳 | 已修正 | `MetricsBeanFactory` 组合包装 |
| C6 | 自建框架级事件总线 | 五节与 6.2：观察者在业务模块实现 | 一致 | `BorrowEventPublisher` 留在 demo |
| C7 | 给 `LegacySmsClient` 加接口或改方法名 | 6.2：不得修改类声明与公开方法签名 | 已修正 | 新增 `SmsNoticeAdapter`，旧类零改动 |
| C8 | 把业务示例跑通当作框架测试证据 | 七节：业务运行成功不能代替框架测试 | 一致 | 测试分三层分别报告 |
| C9 | 把测试类放进 core 与 demo 模块 | 三节结构：独立 `minispring-tests` | 已修正 | 测试统一在测试模块 |
| C10 | 用枚举 + switch 表达图书状态即可 | 五节常见混淆：枚举加 switch 不等于 GoF State | 已修正 | `BookState` 承担行为与迁移 |

## 4. 最终 DOCX 写法

只写 3–5 个代表性决策：一个框架设计、一个业务规则、一个测试或调试修复。每个写清“AI 建议什么、我们怎么核对、最后为什么这样定”，不贴完整对话记录。
