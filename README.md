# MiniSpring

A lightweight Java IoC/AOP container built from scratch, with two in-memory demo applications:

- `demo-venue`: venue registration, receipt, notification and registration count.
- `demo-library`: simplified borrowing and returning with policies, states, workflow, events and SMS adapter.

## Status

The container registration and constructor-injection tests (T01, T04–T07, F01–F03) and the library business tests (T15, T16) pass with test collaborators; `mvn clean verify` runs 18 tests with 0 failures. Production wiring — no-arg context, scopes, lifecycle and the JDK proxy — is not in place yet, so the demo entry classes and the remaining T-IDs are **not** done; do not claim them until real output is recorded in `docs/04-test-plan.md` §5.

## Requirements

- JDK 21
- Maven 3.9+

## Build

```bash
mvn clean verify
```

## Demo commands

Available after the application entry classes are implemented.

```bash
mvn -pl demo-venue -am exec:java -Dexec.mainClass=edu.course.demo.venue.app.VenueApplication
mvn -pl demo-library -am exec:java -Dexec.mainClass=edu.course.demo.library.app.LibraryApplication
```

## Modules

| Module | Responsibility |
|---|---|
| `minispring-core` | Registry, factory, constructor injection, scopes, lifecycle, JDK proxy, interceptors, metrics decorator |
| `demo-venue` | Venue registration; verifies registration, `@Qualifier`, interface proxy and notification |
| `demo-library` | Library demo; verifies state, policy, template method, observer and SMS adapter |
| `minispring-tests` | Framework, business, integration and failure tests |

Dependency direction: `minispring-tests -> demo-* -> minispring-core`. `minispring-core` must not depend on any demo or on Spring/Guice; the two demos must not depend on each other.

## Documents

| File | Content |
|---|---|
| `docs/00-project-standards.md` | red lines, traceability, code/test conventions, review and delivery |
| `docs/01-architecture.md` | module boundaries, packages, key interfaces, frozen API |
| `docs/02-behavior-spec.md` | container, DI, scope, lifecycle, AOP, metrics, business semantics |
| `docs/03-scope-and-acceptance.md` | scope, B01–B07, V/L scenarios, known limitations, submission |
| `docs/04-test-plan.md` | T01–T18, F01–F05, test ledger |
| `docs/05-pattern-matrix.md` | eleven required pattern applications |
| `docs/06-ai-usage.md` | AI boundary, log, task-book conflict checklist |
| `docs/07-division.md` | A/B/C/D ownership, handoff, review, contribution |
| `docs/08-four-models.md` | problem model, two calculation models, four execution paths |
| `docs/adr/` | design decision records |
| `docs/tasks/` | one-page work packages |
| `docs/diagrams/` | PlantUML sources and exported PNG |

## Known limitations

The optional `@Component` scanner and in-memory command queue are **not implemented**; only design notes are kept (see `docs/03-scope-and-acceptance.md` §2). The full limitation list is in that file §5.
