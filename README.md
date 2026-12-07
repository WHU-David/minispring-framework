# MiniSpring

A lightweight Java IoC/AOP container built from scratch, with two in-memory demo applications:

- `demo-venue`: venue registration, receipt, notification and registration count.
- `demo-library`: simplified borrowing and returning with policies, states, workflow, events and SMS adapter.

## Status

Currently `mvn clean verify` runs 31 tests with 0 failures:

- container registration and constructor injection (T01, T04–T07, F01–F03);
- the metrics decorator (T12, and T13's counting and scope semantics);
- the venue registration business rules and wiring (receipt, record, `@Qualifier`, interface lookup);
- the SMS adapter (T17);
- the library business tests (T15 borrowing rules and state transitions, T16 success events and listener isolation).

Not done yet, and therefore not claimed as working:

- the production no-arg `new MiniApplicationContext()` assembly (proposal in `docs/adr/ADR-006-production-wiring.md`),
  so the two demo entry classes cannot run yet;
- scopes, lifecycle and the JDK proxy (owner B), so `@Monitored` tracing (T09–T11, T13b, T14, V02) is unverified;
- the container-level library/proxy integration (T18, L06–L08) and the demo entry classes.


## Requirements

- JDK 21
- Maven 3.9+

## Build

```bash
mvn clean verify
```

## Demo commands

Not runnable yet: they need the production context assembly (see Status and ADR-006). The commands
below are the intended entry points and will be verified here once that assembly lands.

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
