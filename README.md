# MiniSpring

A lightweight Java IoC/AOP container built from scratch, with two in-memory demo applications:

- `demo-venue`: venue registration, receipt, notification and registration count.
- `demo-library`: simplified borrowing and returning with policies, states, workflow, events and SMS adapter.

## Status

This repository currently contains the module skeleton and core boundary contracts. The `MiniApplicationContext` public signature is frozen in `docs/01-architecture.md` §4.1; implementations and tests are being filled in. Do not claim that T01–T18 pass until real `mvn clean verify` output has been recorded in `docs/04-test-plan.md`.

## Requirements

- JDK 21
- Maven 3.9+

## Build

```bash
mvn clean verify
```

## Demo commands

These commands become available after the application entry classes are implemented.

```bash
mvn -pl demo-venue -am exec:java -Dexec.mainClass=edu.course.demo.venue.app.VenueApplication
mvn -pl demo-library -am exec:java -Dexec.mainClass=edu.course.demo.library.app.LibraryApplication
```

## Modules

| Module | Responsibility |
|---|---|
| `minispring-core` | Bean definition/registry, factory, constructor injection, scopes, lifecycle, JDK proxy, interceptors, metrics decorator |
| `demo-venue` | Venue registration demo; verifies registration, `@Qualifier`, interface proxy and notification |
| `demo-library` | Library demo; verifies state, policy, template method, observer and SMS adapter |
| `minispring-tests` | Framework, business, integration and failure tests |

Dependency direction: `minispring-tests -> demo-* -> minispring-core`. `minispring-core` must not depend on any demo or on Spring/Guice. The two demos must not depend on each other.

## Documents

- `docs/00-project-standards.md`: red lines, traceability, code/test conventions, review and delivery rules.
- `docs/01-architecture.md`: module boundaries, package responsibilities and dependency direction.
- `docs/02-behavior-spec.md`: container, DI, scope, lifecycle, AOP and metrics semantics.
- `docs/03-scope-and-acceptance.md`: scope, acceptance IDs and known limitations.
- `docs/04-test-plan.md`: T01–T18 plan, failure tests and test ledger.
- `docs/05-pattern-matrix.md`: eleven required pattern applications.
- `docs/06-ai-usage.md`: AI usage log and review rules.
- `docs/07-division.md`: A/B/C/D ownership, handoff, review and defense.
- `docs/08-four-models.md`: problem model, two calculation models, four execution paths; the source for the DOCX four-model chapter.
- `docs/adr/`: design decision records.
- `docs/tasks/`: one-page work packages for A/B/C/D.
- `docs/diagrams/`: PlantUML sources for the four required diagrams.

## Known limitations

The optional `@Component` scanner and in-memory command queue are **not implemented**. Their design notes are still required and are recorded in `docs/03-scope-and-acceptance.md` and `ADR-004`. Additional limitations will be maintained in `docs/03-scope-and-acceptance.md`.
