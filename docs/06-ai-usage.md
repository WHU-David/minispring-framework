# AI 使用说明

本项目按任务书要求记录 AI 参与方式、人工核对和最终取舍。AI 只作为辅助工具，代码与结论以真实构建和测试结果为准。

## 1. 边界

- AI 可参与需求梳理、设计、代码、测试、调试和文档，不要求手写比例。
- AI 生成或修改的代码必须由成员逐行理解、运行验证，并能脱稿讲解；讲不清的不合并。
- 不把 AI 给出的“预期输出”当真实结果，只认 `mvn clean verify` 的真实输出。
- 不向外部工具输入密钥与真实个人信息，不复制现成 IoC/AOP 容器核心源码。
- 不提交完整提示词，只记录代表性决策与核对方式。

## 2. 代表性记录

| 日期 | 工具 | 任务 | 涉及文件 | 人工核对 | 验证 | 决策 |
|---|---|---|---|---|---|---|
| 2026-12-07 | Codex | B 的 scope、lifecycle 与 AOP 实现 | `scope`、`lifecycle`、`aop`、B 验收测试 | 核对代理创建失败的登记时机、逆序销毁和异常汇总 | JDK 21 下 `clean verify` 通过 | ACCEPT |
| 2026-12-10 | Doubao | C 模块业务规则、测试证据与 B07 缺口审查 | `docs/tasks/C-library-domain.md` | 逐条对照任务书 B01–B07、L01–L05；B07 缺代理证据时不写成通过 | 定向运行 T15/T16 | ACCEPT |
| 2026-12-10 | Doubao | C↔D 图书装配与短信适配互审 | `LibraryConfig`、`LibraryEmailConfig`、`LibrarySmsConfig`、`SmsNoticeAdapter`、`LibraryAssemblyTest` | 核对单一 `NoticeSender`、监听器只登记一次、入口 seed、`false → NotificationException` | T17/T18 装配测试通过 | MODIFY：入口补 seed，`attachListeners` 明确只调用一次 |
| 2026-12-11 | Doubao | 全项目收口：合并 B、无参 Context、两个入口、T13b/T14/T18、最终打包 | `MiniApplicationContext`、`VenueApplication`、`LibraryApplication`、`VenueIntegrationTest`、`LibraryAssemblyTest`、`MetricsBeanFactoryTest`、README、ADR-006 | 逐项核对接口契约、代理轨迹、统计边界和 demo 输出；`target` 只作为测试目标自记标记 | `mvn -B -o -ntp clean verify`：49 tests，0 failures（合并 D 的测试前的基线）；两个入口冒烟通过 | ACCEPT |
| 2026-12-11 | Doubao | 交付前全量审查：代码去冗余、文档与任务书逐项核对、合并 D 的集成测试 | core 各包、全部测试类、`README`、`docs/00–04`、设计文档、交付清单 | 逐类核对测试与 T-ID 的对应关系；D 的测试改用真实 `MiniApplicationContext` 后仍断言原有的代理/轨迹/统计；删除与生产 scope 重复的测试脚手架 | `mvn -B -o -ntp clean verify`：15 个类共 56 tests，0 failures | MODIFY：修正 `SingletonScope` 注释、构造器可见性校验、统计字段类型；删除重复测试夹具 |

## 3. 任务书冲突核对

任务书第九节要求让 AI 识别设计与任务书的冲突假设。结论只有“一致 / 已修正”。

| 编号 | AI 的假设或倾向 | 任务书依据 | 结论 | 处理 |
|---|---|---|---|---|
| C1 | 用 `@Component` 扫描自动发现 Bean，省掉手工注册 | 必做 Bean 均由应用显式 `register(...)`；扫描为选做 | 已修正 | 不做扫描（ADR-004） |
| C2 | 用 `@Autowired` 标记注入点 | 基础方案不使用 `@Component`，无须 `@Autowired` | 已修正 | 仅构造器 + `@Qualifier` |
| C3 | 支持字段注入或 Setter 注入，更“像 Spring” | DI 仅支持唯一 public 构造器及参数注入 | 已修正 | 只做构造器注入（ADR-002） |
| C4 | 在 `register` 时就创建对象 | `register` 在 `NEW` 状态，不能注册即 `new` | 已修正 | 懒创建，`getBean` 才实例化 |
| C5 | 把统计计数写在 `DefaultBeanFactory` 内 | 用装饰器包装 `BeanFactory`，不得变成统计空壳 | 已修正 | `MetricsBeanFactory` 组合包装 |
| C6 | 自建框架级事件总线 | 观察者在业务模块实现 | 一致 | `BorrowEventPublisher` 留在 demo |
| C7 | 给 `LegacySmsClient` 加接口或改方法名 | 不得修改类声明与公开方法签名 | 已修正 | 新增 `SmsNoticeAdapter`，旧类零改动 |
| C8 | 把业务示例跑通当作框架测试证据 | 业务运行成功不能代替框架测试 | 一致 | 测试分层分别报告 |
| C9 | 把测试类放进 core 与 demo 模块 | 项目结构要求独立 `minispring-tests` | 已修正 | 测试统一在测试模块 |
| C10 | 用枚举 + switch 表达图书状态即可 | 枚举加 switch 不等于 GoF State | 已修正 | `BookState` 承担行为与迁移 |

以上记录只保留代表性决策，完整对话不作为交付内容。
