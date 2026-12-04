# 项目规范

本文件是 MiniSpring 项目的协作与执行规范。它约束“怎么做、怎么留痕、怎么验收”，不替代任务书。任务书是验收基线；本文件与任务书冲突时，以任务书为准并开 ADR。

## 1. 红线

- JDK 21、Maven、JUnit 5。
- `minispring-core` 不得引入 Spring、Guice 等现成 IoC/AOP 容器，不得复制其核心源码。
- `minispring-core` 不得依赖任何 demo 包；两个 demo 不得互相依赖。
- 只支持“恰好一个 public 构造器”的构造器注入；不做字段注入、Setter 注入、集合注入。
- `register(...)` 只允许在 `NEW` 状态保存 `BeanDefinition`，不得在注册时创建对象。
- 只支持 singleton / prototype；只要求单线程正确性。
- 只支持 JDK 接口代理、日志与计时两个拦截器；不做类代理、事务、复杂切点。
- 不得伪造 `mvn` 输出、测试结果或运行日志；未实现的项必须写入已知限制。
- 不得提交密钥、`target/`、`.idea/`、生成的 DOCX 或无关压缩包。

## 2. 角色与决策

| 角色 | 责任 |
|---|---|
| 组长 | 初始化、规范基线、范围与接口冻结组织、最终评审、总 ZIP 打包；这些职责不计入 A/B/C/D 工作包 |
| 模块 owner | 本模块设计、代码、测试、文档、答辩讲解；对合并结果负责 |
| 评审人 | 非作者评审；A↔B、C↔D 互审；D 的 metrics 由 A 或 B 复审；检查接口、测试、文档和边界 |
| 全员 | 任务卡更新、真实测试记录、交叉备份、答辩互问 |

决策规则：

- 公共接口冻结后，改签名必须先写 ADR、通知全员、同步修改测试。
- 有争议时先看任务书写了什么，再看课程课件怎么解释，最后看代码证据；不以“个人习惯”作为理由。
- 组长不单独决定 `01/02/05` 的全部内容；这些文档由 owner 写，组长只做一致性和范围评审。

## 3. 任务执行

每个任务卡只写一页，包含：

- ID、owner、目标、范围内/范围外；
- 涉及接口、依赖、风险；
- 验收 T-ID / V-ID / L-ID；
- 状态（未开始 / 进行中 / 待评审 / 完成）；
- 答辩提纲：一条正常路径、一条异常路径、一个取舍。

Definition of Ready：

- 目标、范围、验收 ID、依赖接口已明确；
- 没有未决的公共接口变更；
- 需要的测试替身或测试数据可获得。

Definition of Done：

- 代码已合并，相关测试真实通过；
- `docs/` 对应章节已更新；
- 至少 1 名非作者评审通过；
- owner 能脱稿讲清本模块的正常路径、异常路径和设计取舍；
- 没有伪造输出、没有把未实现项写成已完成。

执行规则：

- 每人同时只做 1 个主任务，最多 2 个；不要并行开太多分支。
- 阻塞超过 24 小时必须升级给组长；不要静默改接口。
- 每周至少一次全员集成，统一跑 `mvn clean verify` 并记录结果。

## 4. 开发留痕

留痕不写日报，采用三层：

1. **Git + PR**：记录“改了什么”。提交信息使用 `feat|fix|test|docs|refactor(scope): summary (T-ID)`。
2. **任务卡**：记录“为什么改、验收是什么、当前状态”。
3. **ADR + 测试台账 + AI 日志**：记录“不可逆决策、真实证据、AI 参与方式”。

最低要求：

- 每个 PR 关联一个任务卡和一个或多个 T-ID。
- 每个公共接口变更有一份 ADR。
- 每次 `mvn clean verify` 在 `docs/04-test-plan.md` 追加一行真实结果；失败也记录。
- 每次有代表性的 AI 辅助决策，在 `docs/06-ai-usage.md` 记一行：工具、任务、文件、人工核对、验证结果、ACCEPT/MODIFY/REJECT。
- 答辩前每人提交一份个人总结；个人总结必须本人写，不能由 D 代写。

## 5. 分支、提交与评审

- `main` 保持可构建；开启分支保护；若仓库设置不支持，至少约定不直推。
- 分支命名：`feat/core-container`、`feat/aop`、`feat/library-domain`、`feat/venue-integration`、`docs/standards`。
- 提交信息：`feat(core): resolve constructor dependencies (T04,T05)`。
- PR 描述必须写：What / Why / How / Test / Impact / Open issues。
- 每个 PR 至少 1 名非作者评审；core/AOP 由 A/B 互审，业务由 C/D 互审。
- 合并使用 squash merge；合并后删除分支。
- 单个 PR 尽量只对应一个任务卡；超过 800 行考虑拆分。

## 6. 代码与测试

- 包名统一 `edu.course.minispring`、`edu.course.demo.venue`、`edu.course.demo.library`、`edu.course.minispring.tests`。
- 接口只放在需要替换或跨模块的边界；不要为每个类先抽接口。
- 异常统一继承 `MiniSpringException`；错误信息包含 bean 名称、类型、候选列表或依赖路径。
- core 不写 `System.out`；需要可观察轨迹时使用 `TraceSink`；demo 可以打印。
- 不用静态可变状态保存容器数据；容器实例各自独立。
- 测试使用 JUnit 5；需要 mock final `LegacySmsClient` 时使用 Mockito。
- 测试命名包含 T-ID，例如 `t04_constructorDependencyIsInjected`。
- 断言可观察行为：返回值、状态、调用次数、异常类型与消息、轨迹顺序；不要只依赖 `System.out`。
- 测试必须独立、无顺序依赖、无 `Thread.sleep`、无真实网络/数据库。
- 统一命令：`mvn clean verify`；定向测试可用 `mvn -pl minispring-tests -am -Dtest=... "-Dsurefire.failIfNoSpecifiedTests=false" test`。

## 7. 文档与图

- 统一 ID：`B01–B07`、`V01–V02`、`L01–L08`（验收场景），`T01–T18`、`F01–F05`（自动化测试），`P01–P11`（模式），`ADR-00x`（决策）。
- `01-architecture.md` 管结构与依赖；`02-behavior-spec.md` 管行为语义；`03-scope-and-acceptance.md` 管范围与验收；`05-pattern-matrix.md` 管模式证据。
- 单一事实源：同一规则只在一处定义，其他文档引用 ID，不复制整段。
- 图源使用 PlantUML，放 `docs/diagrams/`；导出 PNG 放 `docs/diagrams/export/`，DOCX 只引用导出图。
- 图必须有图号、图题、正文引用；不能只贴图不解释。
- `README.md` 必须给出 JDK 版本、构建命令、两个 demo 命令和已知限制。

## 8. AI 与交付

- AI 可用于需求梳理、设计、代码、测试、调试、文档；不要求手写比例。
- AI 生成代码必须由 owner 逐行理解、运行验证、能答辩讲解；讲不清的代码不得合并。
- 不把完整提示词当交付物；只记录代表性决策和核对方式。
- 最终总 ZIP 根目录恰好两项：`MiniSpring项目设计文档.docx` + `MiniSpring源代码.zip`。
- 源代码 ZIP 解压后直接看到父 `pom.xml`；不包含 `target/`、`.idea/`、密钥、DOCX、截图或大量无关文件。
- 仓库内保留 `docs/` 作为协作资料；最终 source ZIP 默认只带源码、测试、README，正式设计进 DOCX。
- 提交前按任务书“提交前自查”逐项核对；未通过项如实写入 DOCX 的已知限制。

## 附录 A：任务卡模板

```markdown
# A-01 任务名

- Owner:
- 状态:
- 目标:
- 范围内:
- 范围外:
- 涉及接口:
- 依赖:
- 验收: T01, T04
- 风险:
- 答辩提纲: 正常路径 / 异常路径 / 一个取舍
```

## 附录 B：ADR 模板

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

## 附录 C：测试台账模板

```markdown
| 日期 | ID | 命令 | 环境 | 结果 | 证据/备注 |
|---|---|---|---|---|---|
| 2026-12-10 | T04 | mvn -pl minispring-tests -am -Dtest=... "-Dsurefire.failIfNoSpecifiedTests=false" test | JDK 21.0.8 / Maven 3.9.16 | PASS | 关键输出一行 |
```

## 附录 D：PR 检查表

- [ ] 关联任务卡与 T-ID
- [ ] 没有越过模块依赖边界
- [ ] 公共接口未变，或已有 ADR
- [ ] 新增/修改测试真实运行
- [ ] `docs/` 已同步
- [ ] 没有伪造输出、密钥、构建产物
- [ ] owner 能讲清正常路径、异常路径和取舍
