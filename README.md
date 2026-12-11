# MiniSpring

A lightweight Java IoC/AOP container built from scratch, with two in-memory demo applications:

- `demo-venue`: venue registration, receipt, notification and registration count.
- `demo-library`: simplified borrowing and returning with policies, states, workflow, events and SMS adapter.

## Status

The latest `mvn clean verify` ran 52 tests with 0 failures. See the test ledger in `docs/04-test-plan.md` §5.

- Container registration and constructor injection (T01, T04–T07, F01–F03).
- Scopes, lifecycle callbacks and JDK proxies through the context's collaborator constructor (T02, T03, T08–T11, F04–F05).
- The metrics decorator (T12, and T13 counting, scope and proxy semantics).
- Venue registration end to end: receipt, record, `@Qualifier` notification and the `@Monitored` trace (T14, V01–V02).
- Library borrowing rules, state transitions and event delivery (T15, T16), the SMS adapter (T17),
  and the library email/SMS assemblies including the proxied borrow path (T18, L06).

Default context wiring (ADR-006) and the two demo entry points are still pending; until they land,
the business paths are verified by the commands below.

## Requirements

- JDK 21
- Maven 3.9+

## Build

```bash
mvn clean verify
```

## Demo commands

The intended entry points depend on the planned default context wiring (ADR-006).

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
