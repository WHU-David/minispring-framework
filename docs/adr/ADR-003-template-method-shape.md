# ADR-003 借阅流程采用模板方法

- 状态：接受
- 日期：2026-12-04

## 背景

任务书要求 `AbstractBorrowWorkflow` 固定主流程，具体子类实际覆盖扩展步骤；课程第 3 次课用 `OrderProcessor` 演示 `final process` + 抽象步骤 + 钩子。

## 决策

`AbstractBorrowWorkflow.execute(...)` 为 `final`，固定“校验 → 执行 → 提交后”骨架；`doExecute(...)` 为抽象步骤；`afterCommitted(...)` 为默认空钩子。`BorrowWorkflow` 覆盖钩子发布 `BorrowSucceededEvent`；`ReturnWorkflow` 使用默认空钩子。

## 替代方案

- 在 `LibraryService` 里写一个 borrow 方法：借/还重复，扩展点不存在。
- 只做一个 `BorrowWorkflow` 子类：模板方法退化为普通继承，无法证明扩展点真实。
- 用策略替代模板：策略替换整套算法，不适合“骨架固定、个别步骤变化”。

## 后果

- 借/还共享流程，事件发布只发生在借阅成功路径。
- 通知与审计仍由观察者处理，模板方法只负责发布事件，不直接调用监听器。
- 新增借阅变体可加子类，不改骨架。
- 相关证据：T15、T16；`05-pattern-matrix` P09。
