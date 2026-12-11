# 成员 D 任务与进度

- Owner：D（张佳乐）
- 最后更新：2026-12-11 15:45
- 用途：记录 D 的**全部任务、当前状态、证据与阻塞**，每次提交/合并/测试后实时更新
- 关联文档：`docs/tasks/D-venue-metrics-adapter.md`（任务卡，定义范围）、`docs/07-division.md` §2（分工）、`docs/04-test-plan.md` §5（测试台账）

## 状态图例

| 标记 | 含义 |
|---|---|
| ✅ 完成 | 已实现并有可复现证据（类名/测试/提交） |
| ⚠️ 部分 | 一部分可用，另一部分明确未验证 |
| 🔵 进行中 | 正在写，尚未提交 |
| ⏸ 等外部 | 缺他人交付物，无法开工 |
| ❌ 未开始 | 可开工但还没动 |

---

## 1. 当前快照（2026-12-11 15:45）

| 项 | 值 |
|---|---|
| 仓库 HEAD | 本次提交（基于 `ab63cd2`，PR #2 合并后），本地与 origin/main 同步 |
| 全量测试 | `mvn clean verify` → **52 tests，0 失败 / 0 错误 / 0 跳过** |
| D 负责的测试 | **24 个用例**（占 52 的 46%）：`MetricsBeanFactoryTest` 6、`SmsNoticeAdapterTest` 3、`VenueServiceTest` 2、`VenueWiringTest` 2、`LibraryAssemblyTest` 3、`MetricsProxyTest` 3、`VenueIntegrationTest` 3、`LibraryAopIntegrationTest` 2 |
| D 的代码量 | 15 个生产类、约 311 行（`demo-venue` 全部、`core/metrics`、library 的 notice/config） |
| 已合并的 D 提交 | `79fc803`（metrics）、`dfcb452`（venue）、`998ee1a`（适配器）、`08e0ad0`/`ee95353`（文档）、`05b7765`（library 装配） |
| 远端分支 | `main` 已含 PR #2；`feat/b-scope-lifecycle-aop`=`12f717c`（已合并）、`feat/d-venue-metrics`=`130a3e2`（已合并）、`feat/a-core-container`=`3105023`（落后，无 PR） |
| 关键外部状态 | B 已交付并合入（52 tests）；**A 的无参 Context 仍未落地** |

---

## 2. 任务总表

### 2.1 已完成

| ID | 任务 | 依据 | 状态 | 证据 |
|---|---|---|---|---|
| D-01 | `MetricsBeanFactory` 装饰器 + `BeanAccessStats` 快照 | 任务书 §4.5 | ✅ | `core/metrics/MetricsBeanFactory`；T12；提交 `79fc803` |
| D-02 | 统计不变式：`total = success + failed`，快照由两分项相加 | §4.5 | ✅ | `MetricsBeanFactoryTest.t12_*` |
| D-03 | 递归依赖不计数、失败只计一次 | §4.5 | ✅ | `t13_recursiveDependencyIsNotAnExternalRequest`、`t13_failureDuringRecursiveResolutionIsCountedOnce` |
| D-04 | `VenueStore` / `VenueService`（`@Monitored`、`@Qualifier("emailNotice")`） | §6.1 | ✅ | `VenueServiceTest` 2 例；提交 `dfcb452` |
| D-05 | 场地双通知渠道 + `VenueConfig` 显式注册 | §6.1 | ✅ | `VenueWiringTest` 2 例（含"双渠道按类型查找必须歧义"） |
| D-06 | `SmsNoticeAdapter`（组合不可修改的 `LegacySmsClient`，`false → NotificationException`） | §6.2 | ✅ | T17 3 例（含反射断言 `final` + 签名）；提交 `998ee1a` |
| D-07 | 图书邮件渠道 `EmailNoticeSender` | §6.2 | ✅ | `LibraryAssemblyTest.t18_emailConfigKeepsTheSameWorkflowAndNotifiesOnce` |
| D-08 | 两套装配 `LibraryConfig` / `LibraryEmailConfig` / `LibrarySmsConfig` + 监听器挂接 | §6.2 | ✅ | `LibraryAssemblyTest` 3 例；提交 `05b7765` |
| D-09 | 测试支撑：记录型通知器 ×2、`RecordingTraceSink`、`TestBeans`、`TestContexts` | `07` §2 | ✅ | 被 8 个测试类共用 |
| D-10 | 文档：ADR-006（提议）、`04` 台账、`05` P06/P11、`08` §4.3 适配段、`03` §5 限制 | `tasks/D` | ✅ | 提交 `08e0ad0`、`ee95353` |
| D-11 | 第三方类未被修改 | §6.2 红线 | ✅ | `git diff 3105023..HEAD -- LegacySmsClient.java` 为空 |
| D-12 | `DefaultBeanFactory` 未被改成统计空壳 | §4.5 红线 | ✅ | `git diff 3105023..HEAD -- DefaultBeanFactory.java` 为空 |
| D-13 | **T13b**：装饰器与代理同时存在时，统计不改变代理语义 | §4.5 | ✅ | `MetricsProxyTest`：单例返回同一代理且计数 2；原型不缓存且两个代理都被拦截；按实现类查找报清晰类型错误并计入 failed |
| D-14 | **T14**：场地集成（回执/记录/通知 + `@Monitored` 轨迹） | §7 | ✅ | `VenueIntegrationTest`：回执与记录一致、`@Qualifier` 选中邮件渠道、四段轨迹 |
| D-15 | **T18 的 AOP 半边**：图书 + 短信装配后 `LibraryService.borrow` 仍被增强 | §7 | ✅ | `LibraryAopIntegrationTest`：借阅成功、审计 1 条、四段轨迹、按实现类查找报错 |
| D-16 | **V02 / L06** 轨迹断言 | §7 | ✅ | 并入 D-14/D-15：两次获取同一代理、查询方法不产生轨迹 |

### 2.2 待办（可立即开工，不依赖任何人）

| ID | 任务 | 依据 | 状态 | 完成判据 |
|---|---|---|---|---|
| D-17 | README 中文化 + 数字改 52 + 两业务"测试命令" | §十 | 🔵 | README 里命令逐条可执行（数字已改，语言与命令待下一轮） |
| D-18 | DOCX 补任务书 §8 缺的 3 段（扫描接入、变化隔离、业务不得依赖 core 内部） | §八 | ❌ | DOCX 正文含 `BeanDefinitionRegistry`、变化隔离、依赖边界三段 |
| D-19 | 源码 ZIP + 总 ZIP + 干净目录复验 | §十 | ❌ | 解压后 `mvn clean verify` 通过；总 ZIP 根目录恰好 2 项 |
| D-20 | 互审 C（T15/T16） | `07` §4 | ❌ | 在 PR/文档留下评审结论 |
| D-21 | 贡献率与个人总结汇总（只排版，不代写） | `07` §5 | ❌ | A/B/C 内容收齐 |

### 2.3 等外部（唯一硬阻塞）

| ID | 任务 | 阻塞原因 | 解锁条件 |
|---|---|---|---|
| D-22 | `VenueApplication`、`LibraryApplication`、README 的 `exec:java` 命令 | 无参 `new MiniApplicationContext()` 不存在（只有 5 参协作者构造器） | A 接受并落地 ADR-006 |

> 说明：任务书允许 README 写"两业务**演示或测试**的准确命令"，所以 D-17 可以用测试命令兜底；两个入口类缺失需如实写进 DOCX 已知限制。

---

## 3. 验收 ID 覆盖（D 相关）

| ID | 内容 | 状态 |
|---|---|---|
| T12 | 装饰器 2 成功 + 1 失败、异常不被吞 | ✅ |
| T13 | 递归不计数、作用域语义 | ✅ |
| T13b | 装饰器不破坏代理语义 | ✅ `MetricsProxyTest` |
| T14 | 场地回执/记录/通知 + 增强轨迹 | ✅ `VenueIntegrationTest` |
| T17 | `pushText` 一次、`false` → 异常 | ✅ |
| T18 | 不改 core 装配图书 + 短信，AOP 仍生效 | ✅ `LibraryAssemblyTest` + `LibraryAopIntegrationTest` |
| V01 | 场地登记端到端 | ✅ |
| V02 | 同一引用 + 轨迹 | ✅ |
| L06 | 容器取接口调用被监控方法 | ✅ |
| L07 | 短信渠道切换 | ⚠️ 适配器层 ✅（T17）/ 容器内仅验证"不抛异常 + 审计触发"，`pushText` 调用次数依赖 mock |
| L08 | `false` → `NotificationException` | ✅ |

---

## 4. 依赖与交接

| 方向 | 内容 | 状态 |
|---|---|---|
| D ← A | 无参 `MiniApplicationContext()` | 🔴 未交付（`feat/a-core-container` 停在 12-05） |
| D ← B | `SingletonScope`、`PrototypeScope`、`DefaultLifecycleManager`、`ProxyFactory`、两拦截器、`ManagedContexts` | ✅ 已合并（`ab63cd2`） |
| D ← C | `LibraryService` 等 9 个装配名、通知文案、单渠道约束 | ✅ 已交付 |
| D → A | `MetricsBeanFactory`、`BeanAccessStats` | ✅ 可直接接线 |
| D → C | 两套 `LibraryConfig`、`EmailNoticeSender`、`SmsNoticeAdapter` | ✅ |
| D → 全员 | `tests/support` 公共设施、构建命令（本地仓库 + 阿里云镜像） | ✅ |

---

## 5. 更新规则

1. 每次提交、合并、跑完测试后更新本文件，**追加**到 §6 变更日志，不改历史行。
2. §2 表格只改"状态"与"证据"两列；新增任务另起 ID（D-xx 递增）。
3. 证据列写**可复现**内容：测试类/方法名、提交 SHA、命令输出关键行；不写"已通过"而无出处。
4. 未完成项保持 ❌/⏸，不得改成"基本完成"。
5. 顶部"最后更新"时间同步修改。

---

## 6. 变更日志

| 日期时间 | 变更 | 证据 |
|---|---|---|
| 2026-12-07 16:39 | D 分支首次推送，PR #1 创建 | `ee95353`；21 tests |
| 2026-12-07 15:53 | 合并 main（含 C）后推送 main，PR #1 自动标记 merged | `130a3e2`；31 tests |
| 2026-12-07 16:xx | 新增两套 `LibraryConfig` + `LibraryAssemblyTest` | `05b7765`；34 tests |
| 2026-12-11 14:20 | 独立验证 B 分支：`ManagedContexts` 可用 | 44 tests（worktree `_verify-b`） |
| 2026-12-11 14:35 | 合并 B（PR #2）后同步 main 并全量复验 | `ab63cd2`；44 tests |
| 2026-12-11 15:45 | 补齐 D-13–D-16：T13b、T14、T18-AOP、V02/L06 | 52 tests；`MetricsProxyTest`、`VenueIntegrationTest`、`LibraryAopIntegrationTest` |
