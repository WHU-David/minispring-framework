# D 场地登记、统计与短信适配

- Owner：D
- 状态：已完成（2026-12-11，T12–T14、T17、T18 通过，全量 49 tests）。
- 目标：完成场地 demo、访问统计装饰器、短信适配与集成打包。

## 范围内

- `demo-venue` 全部：`VenueOperations`、`VenueService`、`VenueStore`、`NoticeSender` 实现、`VenueConfig`、`VenueApplication`。
- `MetricsBeanFactory`、`BeanAccessStats`：包装 `BeanFactory`，只统计外部 `getBean`。
- `demo-library` 的 `NoticeSender`、邮件实现、`SmsNoticeAdapter`、`LegacySmsClient` 使用、`NotificationException`、两套 `LibraryConfig`、`LibraryApplication`。
- `minispring-tests` 的 `support` 与 `integration`；T12/T13/T14/T17/T18 测试类按 T-ID 放对应层。
- README、模块依赖图、`03`/`04`/`06` 汇总、最终 DOCX/ZIP。

## 范围外

- 容器核心、AOP、图书领域规则：A/B/C 负责。
- 真实短信网关、重试、补偿、数据库、前端。
- 命令队列、扫描实现。

## 验收

- T12–T14、T17、T18；覆盖 V01–V02、L06–L08。
- 场地回执、计数、通知内容正确；`total = success + failed`；`false` 转 `NotificationException`。
- `mvn clean verify` 通过（49 tests）；README 命令可执行；总 ZIP 结构正确。
- 文档：`05` P06/P11、ADR-004/006、`08` §4.3 中的适配部分。

## 依赖

- 依赖 A 的 Context、B 的代理、C 的事件与监听器签名。
- 向 C 提供两套配置与短信适配器；向全员提供测试支持与构建命令。

## 风险

- `MetricsBeanFactory` 不能把 `DefaultBeanFactory` 变成空壳；统计只包外部请求。
- 适配器不能修改 `LegacySmsClient` 类声明与公开方法签名；`false` 分支用 Mockito 测。
- 文档汇总不能替代各 owner 的章节，D 只做总装与格式。

## 进展（2026-12-11）

| 项 | 落点 | 证据 |
|---|---|---|
| 统计装饰器 | `core/metrics/MetricsBeanFactory` | T12（2 成功 + 1 失败、异常不吞、生命周期不计数）、T13（递归不计数、失败只计一次、作用域不变）、T13b（生产装配下代理语义不变） |
| 场地 demo | `store/VenueStore`、`notice/CampusNoticeSender`、`notice/EmailNoticeSender`、`service/VenueService`、`config/VenueConfig`、`app/VenueApplication` | `VenueServiceTest`、`VenueWiringTest`、`VenueIntegrationTest`（T14）、V01 冒烟 |
| 短信适配 + 邮件实现 | `notice/SmsNoticeAdapter`、`notice/EmailNoticeSender`（library） | T17 三条（`pushText` 一次、false → `NotificationException`、第三方类声明与签名未变） |
| 图书装配 | `LibraryConfig`、`LibraryEmailConfig`、`LibrarySmsConfig`、`app/LibraryApplication` | `LibraryAssemblyTest`（T18，两套装配、默认 Context、AOP 四段轨迹）、L01 冒烟 |
| 生产装配 | `MiniApplicationContext()` | `MetricsBeanFactoryTest#t13b`、`VenueIntegrationTest`、`LibraryAssemblyTest`、`ScopeLifecycleTest#t08_defaultContext...` |
| 测试支撑 | `tests/support`：`RecordingVenueNotice`、`RecordingLibraryNotice`、`RecordingTraceSink`、`TestBeans` | 被上述测试共用 |
| 决策记录 | `docs/adr/ADR-006-production-wiring.md` | 已接受并落地 |

## 交接记录

- 2026-12-07：C 交付图书业务域（T15 7 例、T16 3 例）。装配名：`bookStore`、`borrowRecordStore`、`studentPolicy`、`teacherPolicy`、`borrowPolicyRouter`、`borrowEventPublisher`、`noticeListener`、`auditListener`、`borrowWorkflow`、`returnWorkflow`、`libraryService`；`@Monitored` 只在 `LibraryService.borrow`；同一容器只注册一个 `NoticeSender` 实现；监听器由入口在 `start()` 后显式加入一次；通知正文固定为 `借阅成功:{bookId}:{loanDays}天`。
- 2026-12-11：C 侧 B07/L06 验收清单已按四段业务轨迹修正；`LibraryAssemblyTest` 的代理/AOP 断言已补齐。
