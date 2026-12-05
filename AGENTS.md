# AGENTS.md

改代码前读 `docs/00-project-standards.md`、`docs/02-behavior-spec.md`、`docs/03-scope-and-acceptance.md`、`docs/08-four-models.md`。红线见 `00` §1，这里只列容易忘的几条：

- `minispring-core` 不得 import Spring、Guice 或任何 demo 包；两个 demo 不得互相依赖。
- `register(...)` 只存 `BeanDefinition`，不要在注册时创建对象。
- 公共签名以 `docs/01-architecture.md` §4.1 为基线，改动先写 ADR。
- 测试与 PR 用 T01–T18 编号；不伪造 `mvn` 输出。
- 不提交 `target/`、`.idea/`、`*.zip`、密钥、生成的 DOCX。

```bash
mvn clean verify
mvn -pl minispring-tests -am test
mvn -pl demo-venue -am exec:java -Dexec.mainClass=edu.course.demo.venue.app.VenueApplication
mvn -pl demo-library -am exec:java -Dexec.mainClass=edu.course.demo.library.app.LibraryApplication
```
