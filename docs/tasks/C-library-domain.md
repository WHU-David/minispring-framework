# C 图书借阅业务规则与流程

- Owner：C
- 状态：已完成（2026-12-06，T15/T16 通过）
- 目标：完成图书借阅业务域与四个业务模式。

## 范围内

- `LibraryOperations`、`LibraryService`。
- `Book`、`BookStatus`、`BorrowerType`、`BorrowRequest`、`BorrowRecord`、`BorrowRecordStore`。
- `BookState` 三态：`AvailableState`、`BorrowedState`、`MaintenanceState`；基类默认拒绝非法动作。
- `BorrowPolicy`、`StudentPolicy`、`TeacherPolicy`、`BorrowPolicyRouter`。
- `AbstractBorrowWorkflow`、`BorrowWorkflow`、`ReturnWorkflow`。
- `BorrowSucceededEvent`、`BorrowEventPublisher`、`NoticeListener`、`AuditListener`。

## 范围外

- 短信适配器与配置装配：D 负责。
- 容器核心、AOP、统计：A/B/D 负责。
- 罚款、预约、库存、日期库、数据库。

## 验收

- T15、T16；覆盖 L01–L05。B01–B07 全满足：失败不改状态、不增记录、不发事件。
- 成功事件只发布一次，通知与审计各一次；单监听器失败不阻断另一个。
- 文档：`08` §3（借阅计算模型）、`05` P07–P10、ADR-003/005。

## 依赖

- 依赖 A 的 Context 注册与注入、B 的代理增强、D 的 `NoticeSender` 接口。
- 向 D 提供 `BorrowSucceededEvent`、`BorrowEventListener` 与两套配置所需的构造器签名。

## 风险

- 模板方法只有一个子类会退化成假模板；`BorrowWorkflow` 必须真实覆盖 `afterCommitted`。
- 枚举 + switch 会退化成非 State；行为必须委托给状态对象。
- 事件必须在保存成功后发布，拒绝路径零事件。

## 进展

- 2026-12-06：业务域、三态、策略、模板流程、事件、监听器与服务全部落地；T15（7 例）、T16（3 例）真实通过。
- 装配名（交给 D）：`bookStore`、`borrowRecordStore`、`borrowPolicyRouter`、`borrowEventPublisher`、`noticeListener`、`auditListener`、`borrowWorkflow`、`returnWorkflow`、`libraryService`；`@Monitored` 只在 `LibraryService.borrow`。
- 同一容器只注册一个 `NoticeSender` 实现（邮件或短信），否则 `NoticeListener` 按类型解析会歧义；监听器由入口在 `start()` 后 `publisher.addListener(...)` 显式加入。
- 通知正文固定为 `借阅成功:{bookId}:{loanDays}天`，收件人为借阅者标识。
