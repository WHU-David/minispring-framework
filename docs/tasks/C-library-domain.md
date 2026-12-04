# C-library-domain

- Owner：C
- 状态：未开始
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

- T15、T16；覆盖 L01–L05 场景。
- B01–B07 全满足；失败不改变状态、不增记录、不发事件。
- 成功事件只发布一次；通知与审计各一次；单监听器失败不阻断另一个。
- 文档：图书借阅计算模型、`05` P07–P10、ADR-003/005。

## 依赖与交接

- 依赖 A 的 `MiniApplicationContext` 注册与注入；依赖 B 的代理增强；依赖 D 的 `NoticeSender` 接口（`NoticeListener` 发送通知用）。
- 向 D 提供 `BorrowSucceededEvent`、`BorrowEventListener` 与两套配置所需的构造器签名。

## 风险

- 模板方法只有一个子类会退化成假模板；`BorrowWorkflow` 必须真实覆盖 `afterCommitted`。
- 枚举 + switch 会退化成非 State；行为必须委托给状态对象。
- 事件必须在保存成功后发布，拒绝路径零事件。

## 答辩提纲

- 正常：学生借书 14 天，状态转换、记录、事件、两监听器。
- 异常：重复借阅/维修中借阅/非法归还，状态与记录不变。
- 取舍：为什么 State + Strategy + Template Method 同时存在，各自变化单位不同。
