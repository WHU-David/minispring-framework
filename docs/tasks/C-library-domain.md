# C 图书借阅业务规则与流程

- 状态：已完成（2026-12-11，T15/T16 通过；B07/L06 经默认 Context + 生产代理验收）
- 目标：完成图书借阅业务域与四个业务模式。

## 范围内

- `LibraryOperations`、`LibraryService`。
- `Book`、`BookStatus`、`BorrowerType`、`BorrowRequest`、`BorrowRecord`、`BookStore`、`BorrowRecordStore`。
- `BookState` 三态：`AvailableState`、`BorrowedState`、`MaintenanceState`；基类默认拒绝非法动作。
- `BorrowPolicy`、`StudentPolicy`、`TeacherPolicy`、`BorrowPolicyRouter`。
- `AbstractBorrowWorkflow`、`BorrowWorkflow`、`ReturnWorkflow`。
- `BorrowSucceededEvent`、`BorrowEventPublisher`、`NoticeListener`、`AuditListener`。

## 范围外

- 短信适配器与配置装配：D 负责。
- 容器核心、AOP、统计：A/B/D 负责。
- 罚款、预约、库存、日期库、数据库。

## 验收

- T15、T16 通过；覆盖 B01–B06、L01–L05：失败不改状态、不增记录、不发事件。
- B07/L06 通过：`LibraryAssemblyTest` 在默认 Context 和生产代理下验证 `LibraryOperations` 为 JDK 代理、借阅/审计/归还正确、真实业务轨迹四段；`getBean(LibraryService.class)` 报类型错误。
- 成功事件只发布一次，通知与审计各一次；单监听器失败不阻断另一个。
- 文档：`08` §3（借阅计算模型）、`05` P07–P10、ADR-003/005。

## 依赖

- 依赖 A 的 Context 注册与注入、B 的代理增强、D 的 `NoticeSender` 接口。
- 向 D 提供 `BorrowSucceededEvent`、`BorrowEventListener` 与两套配置所需的构造器签名。

## 装配约束

- 注册名：`bookStore`、`borrowRecordStore`、`studentPolicy`、`teacherPolicy`、`borrowPolicyRouter`、`borrowEventPublisher`、`noticeListener`、`auditListener`、`borrowWorkflow`、`returnWorkflow`、`libraryService`。
- `@Monitored` 只标在 `LibraryService.borrow`。
- 同一容器只注册一个 `NoticeSender` 实现；监听器由入口在 `start()` 后调用 `attachListeners(...)` 加入，且只调用一次。
- 通知正文固定为 `借阅成功:{bookId}:{loanDays}天`，收件人为借阅者标识。
- 入口 seed：`b-1`《设计模式》、`b-2`《软件框架设计》为 `AVAILABLE`，`b-3`《维修中的旧书》为 `MAINTENANCE`。

## 验收结果

- `LibraryOperations` 返回 JDK 代理，`borrow` 真实轨迹为 `log-enter → timer-start → timer-end → log-exit`；`target` 是 `AopTest` 目标方法自记标记，`LibraryService` 不写。
- `getBean(LibraryService.class)` 报清晰类型错误，统计不重复计数，拒绝路径零事件。
- 答辩材料：主项目目录 `C-答辩材料.md`、`C-个人总结.md`。
