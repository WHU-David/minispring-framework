# 范围与验收

## 1. 范围判定

以任务书第二节“边界与技术环境”、第三节“项目结构与接口约定”为准。本项目落地要点：

- 必做：Maven 多模块、显式 `register(...)`、按名/按类型查找、唯一 public 构造器注入、`@Qualifier`、循环依赖检测、singleton/prototype、`@Init/@Destroy`、JDK 接口代理、日志与计时两个拦截器、`MetricsBeanFactory` 统计、两个业务应用、短信适配、T01–T18 与至少 2 项异常测试。
- 不做：字段/Setter/集合注入、`BeanPostProcessor`、类代理、事务、切点表达式、多线程容器、数据库、前端、登录、HTTP API、真实网关、罚款/预约/库存、框架级事件总线。

## 2. 选做处理

| 选做 | 决策 | 文档要求 |
|---|---|---|
| `@Component` 目录扫描 | 不实现 | 说明扫描只发现类并生成 `BeanDefinition`，交给同一个 `BeanDefinitionRegistry`；不得直接 `new`、执行 `@Init` 或生成代理；core 不得反向依赖业务模块（详见 `01` §6、ADR-004） |
| 内存命令队列 | 不实现 | 只在已知限制中声明，不写命令类与测试，不计入 11 处模式 |

## 3. 场地验收

| ID | 操作 | 关键结果 |
|---|---|---|
| V01 | `A-801` 登记 `教学楼 201`，负责人 `小林`，邮件通知 | 保存 `A-801:教学楼 201`；回执 `场地已登记:A-801:教学楼 201`；通知内容与回执相同；计数 +1 |
| V02 | 两次获取 `VenueOperations` 并调用 | singleton 为同一最终对外引用；`@Monitored` 轨迹正确；业务只执行一次 |

## 4. 图书借阅验收

### 4.1 业务规则 B01–B07

| ID | 规则 | 验证 |
|---|---|---|
| B01 | `STUDENT` 借期 14 天；`TEACHER` 30 天 | T15、L01、L02 |
| B02 | 状态 `AVAILABLE`、`BORROWED`、`MAINTENANCE`；只有 `AVAILABLE` 可借 | T15、L03、L04 |
| B03 | 成功借阅后转 `BORROWED`，新增含借阅者、图书、借期的记录 | T15、L01、L02 |
| B04 | `BORROWED` 重复借阅与 `MAINTENANCE` 借阅均拒绝；状态与记录不变 | T15、L03、L04 |
| B05 | `BORROWED` 归还后恢复 `AVAILABLE`；其他状态归还拒绝 | T15、L05 |
| B06 | 成功借阅发布一次 `BorrowSucceededEvent`；通知/审计各一次；失败不发布 | T16 |
| B07 | `LibraryOperations` 由容器创建/注入并对指定方法增强 | T18、L06 |

### 4.2 场景 L01–L08

| ID | 操作 | 关键结果 |
|---|---|---|
| L01 | 学生借 `AVAILABLE` 图书 | 成功；14 天；转 `BORROWED`；记录 +1；通知/审计各一次 |
| L02 | 教师借另一 `AVAILABLE` 图书 | 成功；30 天；转 `BORROWED`；记录 +1；通知/审计各一次 |
| L03 | 再借 `BORROWED` 图书 | 拒绝；状态与记录不变；无成功事件 |
| L04 | 借 `MAINTENANCE` 图书 | 拒绝；状态与记录不变；无成功事件 |
| L05 | 归还 `BORROWED` 图书 | 恢复 `AVAILABLE`；可再次借阅 |
| L06 | 通过容器获取 `LibraryOperations` 调用被监控方法 | 业务执行一次；拦截器轨迹正确 |
| L07 | 切换到短信适配器，借阅成功 | 收件人与消息正确；`pushText` 调用一次 |
| L08 | `pushText` 返回 `false` | `SmsNoticeAdapter` 抛 `NotificationException`；第三方类未修改 |

## 5. 测试验收

- T01–T18 全覆盖，断言见 `04`；异常测试至少 2 项，本项目覆盖 5 项（F01–F05）。
- 场景与测试映射：V01–V02 → T14；L01–L05 → T15、T16；L06 → T18；L07–L08 → T17。
- 只认真实 `mvn clean verify` 输出；业务示例跑通不能代替框架测试。

## 6. 已知限制

- 未实现 `@Component` 扫描与内存命令队列，只保留设计说明。
- 不支持字段/Setter/集合注入、可选依赖、`null` 注入。
- 不支持类代理、事务、复杂切点；不增强 `Object` 方法。
- 目标内部 `this.otherMethod()` 自调用不经过代理。
- prototype 不由容器自动销毁。
- 容器只保证单线程正确性；统计不要求多线程。
- 无数据库、前端、登录、HTTP API、真实邮件/短信。
- 通知失败不回滚借阅，观察者采用“记录失败并继续”（ADR-005）。
- 短信适配器只做接口转换，不实现重试、补偿或真实网关。

## 7. 提交边界

```text
小组名_MiniSpring.zip
├── MiniSpring项目设计文档.docx
└── MiniSpring源代码.zip
```

总 ZIP 根目录恰好两项；`docs/` 是仓库内协作资料，不作为第三项；源码 ZIP 不含 `target/`、`.idea/`、密钥、DOCX、截图。
