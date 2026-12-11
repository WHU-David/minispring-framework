# D 场地登记、统计与短信适配

- Owner：D
- 状态：代码与验证已完成，只剩两个 demo 入口类等 A 的无参 Context（`04` §5 最新一行：56 tests 全绿）。
- 目标：完成场地 demo、访问统计装饰器、短信适配与集成打包。

## 范围内

- `demo-venue` 全部：`VenueOperations`、`VenueService`、`VenueStore`、`NoticeSender` 实现、`VenueConfig`、`VenueApplication`。
- `MetricsBeanFactory`、`BeanAccessStats`：包装 `BeanFactory`，只统计外部 `getBean`。
- `demo-library` 的 `NoticeSender`、邮件实现、`SmsNoticeAdapter`、`LegacySmsClient` 使用、`NotificationException`、两套 `LibraryConfig`。
- `minispring-tests` 的 `support` 与 `integration`；T12/T13/T17 测试类按 T-ID 放对应层。
- README、模块依赖图、`03`/`04`/`06` 汇总（正文由各 owner 提供）、最终打包清单。

## 范围外

- 容器核心、AOP、图书领域规则：A/B/C 负责。
- 真实短信网关、重试、补偿、数据库、前端。
- 命令队列、扫描实现。

## 验收

- T12–T14、T17、T18；覆盖 V01–V02、L06–L08。
- 场地回执、计数、通知内容正确；`total = success + failed`；`false` 转 `NotificationException`。
- `mvn clean verify` 在干净环境通过；README 命令可执行；总 ZIP 结构正确。
- 文档：`05` P06/P11、ADR-004、`08` §4.3 中的适配部分。

## 依赖

- 依赖 A 的 Context、B 的代理、C 的事件与监听器签名。
- 向 C 提供两套配置与短信适配器；向全员提供测试支持与构建命令。

## 风险

- `MetricsBeanFactory` 不能把 `DefaultBeanFactory` 变成空壳；统计只包外部请求。
- 适配器不能修改 `LegacySmsClient` 类声明与公开方法签名；`false` 分支用 Mockito 测。
- 文档汇总不能替代各 owner 的章节，D 只做总装与格式。

## 进展（2026-12-06，分支 `feat/d-venue-metrics`）

已完成，且已由真实构建验证（`mvn clean verify`：21 tests，0 失败）：

| 项 | 落点 | 证据 |
|---|---|---|
| 统计装饰器 | `core/metrics/MetricsBeanFactory` | T12（2 成功 + 1 失败）、T12 异常不被吞、T12 生命周期调用不计数、T13 递归不计数、T13 失败只计一次、T13 作用域语义不变 |
| 场地 demo（除入口） | `store/VenueStore`、`notice/CampusNoticeSender`、`notice/EmailNoticeSender`、`service/VenueService`（`@Monitored` + `@Qualifier("emailNotice")`）、`config/VenueConfig` | `VenueServiceTest`（回执/记录/通知/计数）、`VenueWiringTest`（注册 + Qualifier + 接口查找 + 双渠道歧义） |
| 短信适配 + 邮件实现 | `notice/SmsNoticeAdapter`、`notice/EmailNoticeSender`（library） | T17 三条（`pushText` 一次、false → `NotificationException`、第三方类声明与签名未变） |
| 测试支撑 | `tests/support`：`RecordingVenueNotice`、`RecordingLibraryNotice`、`RecordingTraceSink`、`TestBeans`、`TestContexts` | 被上述测试共用 |
| 决策记录 | `docs/adr/ADR-006-production-wiring.md`（提议） | 待 A 确认 |

被门禁阻塞、**尚未开工**（不写“通过”）：

| 待办 | 阻塞原因 | 解锁条件 |
|---|---|---|
| `VenueApplication`、`LibraryApplication`、README 两 demo 命令 | 无参 `new MiniApplicationContext()` 不存在 | ADR-006 被 A 接受并落地 |
| 总装打包、DOCX 定稿 | 依赖全套测试结果与小组名 | 入口类落地后 |

## 集成验证补齐（2026-12-11，合并 B 之后）

B 的作用域/生命周期/代理进主线后，D 的剩余三块验证已全部落地（`mvn clean verify`：56 tests，0 失败）：

| 项 | 落点 | 断言 |
|---|---|---|
| T13b：装饰器不破坏代理语义 | `tests/framework/MetricsProxyTest`（3 例） | 单例返回同一代理且计数 2；原型不缓存、两个代理都被拦截；按实现类查找仍报清晰类型错误并计入 failed |
| T14 + V01/V02 | `tests/integration/VenueIntegrationTest`（4 例） | 回执/记录/计数一致；`@Qualifier` 选中邮件渠道且通知内容等于回执；两次获取同一代理，查询方法不产生轨迹；默认无参 Context 可直接跑通入口装配 |
| T18 的 AOP 半边 + L06 | `tests/integration/LibraryAopIntegrationTest`（2 例） | 短信装配下 `borrow` 经代理、四段轨迹、审计 1 条；按 `LibraryService` 查找报错；查询/归还方法不拦截 |

说明：L07 的“`pushText` 被调用一次”只能在适配器层用 Mockito 证明（第三方类不记录调用），已由 T17 覆盖；此处证明的是装配与代理语义。

## 交接记录

- 2026-12-07：C 交付图书业务域（T15 7 例、T16 3 例，18 tests 全绿）。给出的装配名：`bookStore`、`borrowRecordStore`、`borrowPolicyRouter`、`borrowEventPublisher`、`noticeListener`、`auditListener`、`borrowWorkflow`、`returnWorkflow`、`libraryService`；`@Monitored` 只在 `LibraryService.borrow`；同一容器只注册一个 `NoticeSender` 实现，否则 `NoticeListener` 按类型解析会歧义；监听器由入口在 `start()` 后 `publisher.addListener(...)` 加入；通知正文固定为 `借阅成功:{bookId}:{loanDays}天`。
- 2026-12-07：D 分支已合并 `main`（含 C 的提交）并把冲突（README、`04` 台账）按“两边都不丢”解决，合并后全量 31 tests 通过；分支已推送，PR #1 更新到 `b450eaf`。
