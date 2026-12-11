# MiniSpring

从零实现的轻量级 Java IoC/AOP 容器，包含两个内存业务示例：

- `demo-venue`：场地登记、回执、通知与登记计数。
- `demo-library`：图书借阅与归还，涵盖策略、状态、模板方法、事件和短信适配。

## 当前状态

最近一次 `mvn -B -o -ntp clean verify` 的结果：5 个模块构建成功，15 个测试类共 56 tests，0 failures，0 errors，0 skipped。完整记录见 `docs/04-test-plan.md` §5。

- 容器注册、构造器注入、作用域、生命周期回调和 JDK 接口代理均由默认 Context 打通（T01–T13、F01–F05）。
- 统计装饰器包装在 `DefaultBeanFactory` 外层，不改变查找、作用域或代理语义（T12、T13）。
- 场地登记包含回执、记录、通知与 `@Monitored` 轨迹（T14、V01–V02）。
- 图书借阅覆盖规则、状态迁移、事件通知、短信/邮件装配和 AOP（T15–T18、L01–L08）。
- 两个示例入口只使用 `new MiniApplicationContext()` 和公开接口。

## 环境

- JDK 21
- Maven 3.9+

## 构建

```bash
mvn clean verify
```

## 运行示例

构建后可直接运行编译产物：

```bash
# Windows
java -cp "demo-venue/target/classes;minispring-core/target/classes" edu.course.demo.venue.app.VenueApplication
java -cp "demo-library/target/classes;minispring-core/target/classes" edu.course.demo.library.app.LibraryApplication
java -cp "demo-library/target/classes;minispring-core/target/classes" edu.course.demo.library.app.LibraryApplication email

# macOS / Linux
java -cp "demo-venue/target/classes:minispring-core/target/classes" edu.course.demo.venue.app.VenueApplication
java -cp "demo-library/target/classes:minispring-core/target/classes" edu.course.demo.library.app.LibraryApplication
java -cp "demo-library/target/classes:minispring-core/target/classes" edu.course.demo.library.app.LibraryApplication email
```

`LibraryApplication` 默认使用短信适配器；传入 `email` 后切换到邮件实现，借阅与归还流程不变。

也可以直接用 exec 插件运行（版本由父 pom 统一管理，无需额外安装）：

```bash
mvn -f demo-venue/pom.xml exec:java
mvn -f demo-library/pom.xml exec:java
mvn -f demo-library/pom.xml exec:java -Dexec.args=email
```

## 模块

| 模块 | 职责 |
|---|---|
| `minispring-core` | 注册表、工厂、构造器注入、作用域、生命周期、JDK 代理、拦截器、统计装饰器 |
| `demo-venue` | 场地登记，验证显式注册、`@Qualifier`、接口代理和通知 |
| `demo-library` | 图书借阅，验证状态、策略、模板方法、观察者和短信适配 |
| `minispring-tests` | 框架、业务、集成和异常测试 |

依赖方向固定为 `minispring-tests -> demo-* -> minispring-core`。`minispring-core` 不依赖 Spring、Guice 或任何示例模块；两个示例模块互不依赖。

## 文档

| 文件 | 内容 |
|---|---|
| `docs/00-project-standards.md` | 红线、留痕、代码与测试规范、评审与交付 |
| `docs/01-architecture.md` | 模块边界、包职责、关键接口、公开 API |
| `docs/02-behavior-spec.md` | 容器、注入、作用域、生命周期、AOP、统计和业务语义 |
| `docs/03-scope-and-acceptance.md` | 范围、B01–B07、V/L 场景、已知限制和提交边界 |
| `docs/04-test-plan.md` | T01–T18、F01–F05 与最终测试台账 |
| `docs/05-pattern-matrix.md` | 十一处设计模式应用 |
| `docs/06-ai-usage.md` | AI 使用边界、代表性记录与任务书冲突核对 |
| `docs/07-division.md` | A/B/C/D 分工、接口交接、评审与贡献率 |
| `docs/08-four-models.md` | 问题模型、两个计算模型、四条执行路径 |
| `docs/adr/` | 设计决策记录 |
| `docs/tasks/` | 四份任务卡 |
| `docs/diagrams/` | PlantUML 源文件与导出图 |

## 已知限制

选做的 `@Component` 扫描和内存命令队列未实现，只保留设计说明（见 `docs/03-scope-and-acceptance.md` §2）。完整限制清单见同文件 §5。
