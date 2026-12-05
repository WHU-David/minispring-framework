# D 场地登记、统计与短信适配

- Owner：D
- 状态：未开始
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
