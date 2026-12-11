# C 图书借阅业务规则与流程

- Owner：C
- 状态：业务域完成（T15/T16 通过）；B 分支已交付（44 tests），B07/L06 待合入 + A 无参 Context 后验收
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

- T15、T16 已通过；覆盖 B01–B06、L01–L05：失败不改状态、不增记录、不发事件。
- B07/L06 依赖 B 的 `ProxyFactory` 与 A 的无参 Context；当前只有 `LibraryAssemblyTest` 的“注册 + 构造器注入 + 接口查找”证据，代理增强未验证，不写成已通过。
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
- 2026-12-10：拉取最新 `main`（`05b7765`）复验 34 tests；完成 C↔D 互审、B07/L06 验收清单与答辩材料；删除“B01–B07 全满足”的过早表述。
- 2026-12-11：B 分支 `feat/b-scope-lifecycle-aop`（`12f717c`）已推送，44 tests；C 在 B 分支上用临时探测验证 `LibraryOperations` 为 JDK 代理，借阅/审计/归还/`getBean(LibraryService.class)` 类型错误均正确；待 B 合入 `main` 且 A 的无参 Context 落地后正式签字。
- 装配名（交给 D）：`bookStore`、`borrowRecordStore`、`studentPolicy`、`teacherPolicy`、`borrowPolicyRouter`、`borrowEventPublisher`、`noticeListener`、`auditListener`、`borrowWorkflow`、`returnWorkflow`、`libraryService`；`@Monitored` 只在 `LibraryService.borrow`。
- 入口 seed：`b-1`《设计模式》、`b-2`《软件框架设计》为 `AVAILABLE`，`b-3`《维修中的旧书》为 `MAINTENANCE`；`LibraryApplication` 在借阅前调用 `BookStore.add(...)`。
- 同一容器只注册一个 `NoticeSender` 实现（邮件或短信），否则 `NoticeListener` 按类型解析会歧义；监听器由入口在 `start()` 后 `publisher.addListener(...)` 显式加入，且只能调用一次。
- 通知正文固定为 `借阅成功:{bookId}:{loanDays}天`，收件人为借阅者标识。

## 互审记录

- 2026-12-10：C 审查 D 的 `LibraryConfig`、`LibraryEmailConfig`、`LibrarySmsConfig`、`SmsNoticeAdapter` 与 `LibraryAssemblyTest`；无阻塞问题，4 条非阻塞建议：
  - `attachListeners(...)` 不是幂等的，入口只能调用一次；重复调用会让通知/审计各执行两次。
  - `LibraryConfig` 不 seed 图书，入口必须在借阅前 `BookStore.add(...)`。
  - `LibraryAssemblyTest` 使用 `TestContexts.plain()` 的测试协作者 scope，只证明注册/注入/接口查找，不能证明代理；该测试已如实标注 T18 部分。
  - `SmsNoticeAdapter` 把借阅者标识当手机号传入 `pushText`，属已声明限制；`false → NotificationException` 由 T17 覆盖。
- 结论：D 的图书装配与短信适配可以合入；C 侧无需改业务代码。
- 待办：D 对 C 的互审尚未回签；D 可在 PR 或本任务卡补意见，重点看状态迁移顺序、事件发布点和监听器失败策略。

## B 交付后的验收

- 按主项目目录的 `C-B07-L06验收清单.md` 执行；核心断言：`getBean(LibraryOperations.class)` 返回 JDK 代理、`borrow` 轨迹 `log-enter → timer-start → timer-end → log-exit`（`target` 是 AopTest 目标方法自记标记，`LibraryService` 不写）、`getBean(LibraryService.class)` 报清晰类型错误、统计不重复计数、拒绝路径零事件。
- 答辩材料：主项目目录 `C-答辩材料.md`、`C-个人总结.md`。
