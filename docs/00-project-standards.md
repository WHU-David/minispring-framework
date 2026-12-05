# 项目规范

本文件管三件事：怎么做、怎么留痕、怎么验收。人员职责、工作包归属、答辩与贡献率见 `07-division.md`；规则与任务书冲突时以任务书为准，并开 ADR。

## 1. 红线

- JDK 21、Maven、JUnit 5；容器只要求单线程正确。
- `minispring-core` 不引 Spring/Guice，不贴其核心源码，不依赖任何 demo 包；两个 demo 互不依赖。
- 只支持“恰好一个 public 构造器”的构造器注入；不做字段、Setter、集合注入，不注入 `null`。
- `register(...)` 只在 `NEW` 状态保存 `BeanDefinition`，注册时不创建对象。
- 只支持 singleton/prototype；只做 JDK 接口代理与日志、计时两个拦截器，不做类代理、事务、切点表达式。
- 不伪造 `mvn` 输出、测试结果或运行日志；未实现项写进已知限制。
- 不提交密钥、`target/`、`.idea/`、生成的 DOCX、无关压缩包。

## 2. 留痕

只留三层，不再加：

| 层 | 记什么 | 落在哪 |
|---|---|---|
| Git / PR | 改了什么 | 提交信息 `feat|fix|test|docs|refactor(scope): summary (T-ID)` |
| 任务卡 | 为什么改、验收是什么、当前状态 | `docs/tasks/*.md` |
| ADR / 台账 / AI 日志 | 不可逆决策、真实证据、AI 参与方式 | `docs/adr/`、`04` §5、`06` |

底线四条：

- 每个 PR 关联一个任务卡和至少一个 T-ID。
- 公共接口变更必须先有 ADR。
- 每次 `mvn clean verify` 在 `04` §5 追加一行真实结果，失败也记。
- 有代表性的 AI 决策在 `06` 记一行，结论只能是 `ACCEPT / MODIFY / REJECT`。

## 3. 代码与测试

- 包名：`edu.course.minispring`、`edu.course.demo.venue`、`edu.course.demo.library`、`edu.course.minispring.tests`。
- 接口只放在需要替换或跨模块的边界，不为每个类预先抽接口。
- 容器语义异常统一继承 `MiniSpringException`，消息含 bean 名称、类型、候选列表或依赖路径；参数校验用 `IllegalArgumentException`，调用时机错误用 `IllegalStateException`，口径见 `02` §9。
- `minispring-core` 不写 `System.out`，可观察轨迹走 `TraceSink`；demo 可以打印。
- 不用静态可变状态保存容器数据，容器实例各自独立。
- 测试用 JUnit 5；mock final `LegacySmsClient` 用 Mockito；方法名带 T-ID（如 `t04_constructorDependencyIsInjected`）。
- 断言返回值、状态、调用次数、异常类型与消息、轨迹顺序，不要只依赖控制台输出。
- 测试必须独立、无顺序依赖、无 `Thread.sleep`、无真实网络与数据库。
- 统一命令 `mvn clean verify`；定向 `mvn -pl minispring-tests -am -Dtest=类#方法 "-Dsurefire.failIfNoSpecifiedTests=false" test`。

## 4. 提交与评审

- `main` 保持可构建；日常改动走 `feat/*`、`docs/*` 分支，合并前至少一名非作者看过。
- 提交信息写清范围与 T-ID，例如 `feat(core): resolve constructor dependencies (T04,T05)`。
- PR 描述写四项即可：What / Why / Test / Impact。
- 开工前确认：范围、验收 ID、依赖接口都已明确；完成即：代码已合并、测试真跑过、文档同步、本人能脱稿讲正常路径与异常路径。
- 阻塞超过一天升级给组长；不要静默改公共签名。

## 5. 文档、ID 与交付

- ID 体系：`B01–B07`、`V01–V02`、`L01–L08` 为验收场景，`T01–T18`、`F01–F05` 为自动化测试，`P01–P11` 为模式，`ADR-00x` 为决策。
- 单一事实源：同一规则只写一处，其余引用 ID。`01` 管结构、`02` 管行为、`03` 管范围、`05` 管模式、`08` 管四模型。
- 图源用 PlantUML 放 `docs/diagrams/`，导出 PNG 放 `docs/diagrams/export/`，DOCX 只引用导出图；图必须有图号、图题、正文引用。
- `README.md` 必须写明 JDK 版本、构建命令、两个 demo 命令、已知限制。
- 交付：总 ZIP 根目录恰好两项——`MiniSpring项目设计文档.docx` + `MiniSpring源代码.zip`；源码 ZIP 不含 `target/`、`.idea/`、密钥、DOCX、截图。
- 提交前按任务书“提交前自查”逐项核对，未通过项如实写进 DOCX 的已知限制。

## 附录 A ADR 模板

```markdown
# ADR-00x 标题

- 状态: 提议 / 接受 / 拒绝 / 废弃
- 日期:
- 背景:
- 决策:
- 替代方案:
- 后果:
- 证据:
```

## 附录 B 测试台账模板

```markdown
| 日期 | ID | 命令 | 环境 | 结果 | 证据/备注 |
|---|---|---|---|---|---|
| 2026-12-05 | T04 | mvn -pl minispring-tests -am -Dtest=... "-Dsurefire.failIfNoSpecifiedTests=false" test | JDK 21.0.8 / Maven 3.9.16 | PASS | 关键输出一行 |
```
