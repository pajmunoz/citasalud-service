<!--
SYNC IMPACT REPORT
==================
Version change: (unversioned template) → 1.0.0
Bump rationale: MAJOR — first ratification; all placeholders replaced with concrete project rules.

Modified principles:
  - [PRINCIPLE_1_NAME] → I. Clean Architecture
  - [PRINCIPLE_2_NAME] → II. BDD Testing Strategy
  - [PRINCIPLE_3_NAME] → III. Clean Code Principles — SOLID, YAGNI, DRY
  - [PRINCIPLE_4_NAME] → IV. API First
  - [PRINCIPLE_5_NAME] → V. Quality Metrics & Coverage

Added sections:
  - Technology Standards (replaces [SECTION_2_NAME])
  - Quality Gates (replaces [SECTION_3_NAME])

Removed sections:
  - None

Templates updated:
  ✅ .specify/memory/constitution.md (this file)
  ✅ .specify/templates/tasks-template.md — tests changed from OPTIONAL to MANDATORY
  ✅ .specify/templates/plan-template.md — Constitution Check updated with concrete gates

Deferred TODOs:
  - None. All placeholders have been resolved.
-->

# CitaSalud Service Constitution

## Core Principles

### I. Clean Architecture

All code MUST follow Clean Architecture as defined by Robert C. Martin. The codebase is organized
into four concentric layers with a strict inward-only dependency rule:

- **Entities**: Core business objects and domain rules. No external dependencies allowed.
- **Use Cases**: Application-specific business logic. May only depend on Entities.
- **Interface Adapters**: Controllers, presenters, and gateways. Adapt data between Use Cases
  and the framework layer.
- **Frameworks & Drivers**: Spring Boot, JPA, external APIs. All framework code lives here.

No inner layer may import from an outer layer — ever. Framework annotations (e.g., `@Entity`,
`@RestController`) MUST NOT appear in Use Case or Entity classes. Violations are blocking defects.

### II. BDD Testing Strategy

Every feature MUST be covered by three test levels, all written in BDD style using
Given/When/Then scenarios:

- **Unit tests**: Verify individual Use Cases and Entities in isolation. Mocks are permitted
  only for layer boundaries.
- **Integration tests**: Verify Interface Adapters against real infrastructure (database, HTTP)
  using Spring Boot test slices (`@DataJpaTest`, `@WebMvcTest`).
- **Functional/Acceptance tests**: Verify end-to-end user journeys against a full application
  context (`@SpringBootTest`).

Tests MUST be written before implementation (TDD cycle: Red → Green → Refactor). Each BDD
scenario MUST be traceable to a user story acceptance criterion in the feature spec. Tests are
NOT optional — they are a delivery requirement for every feature.

### III. Clean Code Principles — SOLID, YAGNI, DRY

All production code MUST comply with:

- **SOLID**:
  - *Single Responsibility*: Every class has one reason to change.
  - *Open/Closed*: Open for extension, closed for modification.
  - *Liskov Substitution*: Subtypes must be substitutable for their base types.
  - *Interface Segregation*: No client should depend on methods it does not use.
  - *Dependency Inversion*: Depend on abstractions, not concretions.
- **YAGNI**: Implement only what is required by the current feature. No speculative abstractions
  or future-proofing without an explicit, approved requirement.
- **DRY**: Every piece of domain knowledge MUST have a single, authoritative representation.
  Duplication detected in code review MUST be resolved before the PR is merged.

Code review MUST flag violations of any of these principles as blocking defects.

### IV. API First

Every REST endpoint MUST have a complete OpenAPI 3.x contract defined BEFORE any implementation
begins. The mandatory workflow is:

1. Draft or update the OpenAPI specification in `src/main/resources/openapi/`.
2. Run the `openapi-generator` Gradle task to generate server interfaces and DTOs.
3. Implement only the generated interfaces — never modify generated source files directly.
4. Keep the OpenAPI spec as the single source of truth; regenerate on every contract change.

No endpoint may exist in the codebase without a corresponding OpenAPI definition. Breaking
changes to an existing API MUST result in a new API version path (e.g., `/v1/` → `/v2/`).
Consumer-facing contracts MUST be reviewed before any version bump.

### V. Quality Metrics & Coverage

Code coverage MUST meet the following thresholds, enforced by JaCoCo on every build:

- **Per-class coverage**: > 80% line and branch coverage on every class under `src/main/java/`.
- **Global coverage**: ≥ 80% line and branch coverage across the entire `src/main/java/` tree.

The JaCoCo Gradle plugin MUST be configured with a `jacocoTestCoverageVerification` task that
fails the build when thresholds are not met. HTML and XML reports are generated at
`build/reports/jacoco/test/`. Coverage exclusions (e.g., generated code, Lombok boilerplate)
MUST be explicitly listed and justified in the Gradle build file.

## Technology Standards

The following stack choices are non-negotiable for this service. Any addition requires a
documented Architectural Decision Record (ADR):

- **Language/Runtime**: Java 25, Spring Boot 4.x.
- **Persistence**: Spring Data JPA; H2 for local/test environments, PostgreSQL for staging
  and production.
- **API Code Generation**: `openapi-generator-gradle-plugin` for server stubs and DTOs.
- **Boilerplate Reduction**: Lombok (`@Data`, `@Builder`, etc.) — no hand-written getters or
  setters on data classes.
- **Build Tool**: Gradle with JaCoCo plugin (`jacoco`).
- **Test Framework**: JUnit 5 (JUnit Platform), AssertJ for fluent assertions, Mockito for
  mocking at layer boundaries.
- **Coverage Enforcement**: JaCoCo `jacocoTestCoverageVerification` — build MUST fail below
  thresholds.

## Quality Gates

Every Pull Request MUST pass ALL of the following gates before merge. No exceptions without a
documented, time-bound waiver approved by the team lead:

- **Build green**: `./gradlew build` completes with zero errors.
- **All tests pass**: Unit, integration, and functional suites fully green.
- **Coverage thresholds met**: JaCoCo verifies per-class > 80% and global ≥ 80%; build fails
  otherwise.
- **OpenAPI contract present**: Every new endpoint has a corresponding OpenAPI 3.x definition
  committed in `src/main/resources/openapi/`.
- **Clean Architecture compliance**: No import from an outer layer into an inner layer. Static
  analysis or manual review confirms this before merge.
- **SOLID/YAGNI/DRY compliance**: Reviewer sign-off confirming no violations in the diff.
- **No generated file edits**: Files under `build/generated/` MUST NOT be manually modified.

## Governance

This Constitution supersedes all other practices, conventions, or verbal agreements within
the citasalud-service project. Amendments require:

1. A written proposal describing the change, its rationale, and impacted principles.
2. Review and explicit approval by the team lead or designated architect.
3. A migration plan for any existing code that must be updated to comply.
4. A version bump per semantic versioning rules (MAJOR for breaking/removal, MINOR for
   additions, PATCH for clarifications).

All PRs and code reviews MUST verify compliance with every principle listed above. Violations
that cannot be resolved immediately MUST be logged as technical-debt tickets and addressed
within the next sprint — they MUST NOT accumulate across two sprints.

**Version**: 1.0.0 | **Ratified**: 2026-06-29 | **Last Amended**: 2026-06-29
