# ADR 0001: Task Priority Model

**Status:** Accepted

**Date:** 2026-12-07

## Context

Users need to rank tasks (Low, Medium, High, Critical; default Medium) and set an optional due date that must be in the future. The model has to stay pure Java in `taskmanager-domain`, accept case-insensitive input from the API, survive storage, and reject bad input with a clear 400 response. Tasks that are already stored may become overdue.

## Decision

- `Priority` is a domain `enum` (LOW=1 … CRITICAL=4) with `getLevel()` for ordering and `fromString()`. It parses case-insensitively and throws `IllegalArgumentException` listing the valid values.
- `Task` gets `priority` (default MEDIUM) and an optional `dueDate` (`LocalDateTime`). `Task.create(title, description, priority, dueDate)` rejects a due date that isn't in the future. `reconstitute(...)` skips that check so stored overdue tasks still load.
- `TaskService.createTask` takes priority as a `String`, treats null as MEDIUM and parses with `Priority.fromString`. The API DTO stays a plain string, and `GlobalExceptionHandler` maps the `IllegalArgumentException` to a 400 Problem Detail.
- Persistence stores the priority name in a NOT NULL `priority` column and adds a nullable `due_date` column.

## Consequences

**Positive**
- One place (`Priority.fromString`) owns parsing and the error message for the API, the service and persistence.
- `level` gives a stable sort order that doesn't depend on declaration order or names.
- The domain stays free of Spring and Jackson. Existing `create` overloads and the two-argument request constructor still work.

**Negative**
- The service API takes a raw `String` for priority, which is weaker typing than `Priority`.
- `LocalDateTime` has no time zone, and "in the future" depends on the server clock (`LocalDateTime.now()`), which also makes time-based tests less deterministic.
- A null priority passed straight to `Task.create(...)` is stored as null. Only the service applies the MEDIUM default.
- The new columns exist only where the schema is auto-generated. `ddl-auto: validate` databases need a manual schema change, and the project has no migrations.

## Alternatives Considered

- **Priority as a `record` value object:** rejected, because a closed set of four values is what an enum models, and an enum gives `values()` and switch exhaustiveness.
- **Jackson enum deserialisation in the DTO:** rejected, because an unknown value would fail JSON parsing, which today falls through to the generic 500 handler. The parsing rule would also be split between the API and the domain.
- **Store `level` as an integer column:** rejected, because names are readable in the database and stay stable if levels are renumbered.
- **Validate the due date in Bean Validation (`@Future`):** not used. The rule belongs to the domain so that every caller enforces it, not just the API.
