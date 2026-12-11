# D 场地登记、统计与短信适配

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

- 依赖 A 的 Context、B 的代理、C 模块的事件与监听器签名。
- 向 C 提供两套配置与短信适配器；向全员提供测试支持与构建命令。

## 实现结果

| 项 | 落点 | 证据 |
|---|---|---|
| 统计装饰器 | `core/metrics/MetricsBeanFactory` | T12、T13、T13b |
| 场地 demo | `VenueStore`、`CampusNoticeSender`、`EmailNoticeSender`、`VenueService`、`VenueConfig`、`VenueApplication` | T14、V01 冒烟 |
| 短信适配与邮件实现 | `SmsNoticeAdapter`、`EmailNoticeSender` | T17 三条 |
| 图书装配 | `LibraryConfig`、`LibraryEmailConfig`、`LibrarySmsConfig`、`LibraryApplication` | T18、L01 冒烟 |
| 生产装配 | `MiniApplicationContext()` | T13b、T14、T18、默认 Context 生命周期测试 |
| 测试支撑 | `tests/support` 的记录型通知器、轨迹与测试 Bean | 被上述测试共用 |

适配器把借阅者标识直接作为 `pushText` 的 phone 参数，这是任务书数据模型的已知限制；`LegacySmsClient` 的类声明与公开签名保持不变。
