# AGENTS.md

Read `docs/00-project-standards.md`, `docs/02-behavior-spec.md` and `docs/03-scope-and-acceptance.md` before changing code.

## Hard rules

- `minispring-core` must not import Spring, Guice, or any demo package.
- `demo-venue` and `demo-library` must not depend on each other.
- Only constructor injection is supported; every registered bean has exactly one public constructor.
- `register(...)` only stores a `BeanDefinition` in `NEW` state. Do not instantiate beans during registration.
- Public contracts are frozen after the first review. Change them only with an ADR and update the affected tests.
- Run `mvn clean verify` after changes. Report the real result; never invent test output.
- Do not commit `target/`, `.idea/`, `*.zip`, secrets, or generated DOCX files.
- Keep `docs/` in sync with code and tests. Use T01–T18 IDs in test names and PR descriptions.
- AI-generated code must be reviewed, understood and explainable by the module owner. Do not submit code you cannot defend.

## Useful commands

```bash
mvn clean verify
mvn -pl minispring-tests -am test
mvn -pl demo-venue -am exec:java -Dexec.mainClass=edu.course.demo.venue.app.VenueApplication
mvn -pl demo-library -am exec:java -Dexec.mainClass=edu.course.demo.library.app.LibraryApplication
```
