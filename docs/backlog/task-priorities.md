# Backlog: Task Priorities and Due Dates (Spring Boot)

## User Story

> As a user, I want to manage tasks with priorities and due dates
> so that I can focus on what's important and meet deadlines.
>
> Acceptance criteria:
> - Tasks have a priority: Low, Medium, High, or Critical (default: Medium)
> - Tasks can have an optional due date, which must be in the future when set
> - Tasks can be created with a title, description, priority, and due date via the API
> - Invalid priorities and past due dates are rejected with a clear error
> - Tasks can be listed, filtered by priority, and sorted by due date

## Summary

| # | Item | Layers | Depends on |
|---|---|---|---|
| 1 | `Priority` enum | Domain | — |
| 2 | Priority and due date on `Task` | Domain | 1 |
| 3 | Create a task with priority and due date via the API | Application, Infrastructure, API | 2 |
| 4 | List tasks filtered by priority and sorted by due date | Domain (port), Application, Infrastructure, API | 3 |
| 5 | Clear validation errors for invalid priority and past due date | API | 3, 4 |

Suggested order: 1 → 2 → 3 → 4 → 5.

---

## Item 1: `Priority` enum

**Description:** Add a `Priority` enum in `com.example.taskmanager.domain.tasks` (`taskmanager-domain`) with the values LOW, MEDIUM, HIGH and CRITICAL. Each value carries a numeric `level` (1–4) so priorities can be ordered. A static `fromString` method parses input from the API and persistence, following the domain-layer rule that value objects expose `fromString`.

**Acceptance criteria:**
- Levels are LOW=1, MEDIUM=2, HIGH=3, CRITICAL=4.
- `Priority.fromString("high")` is case-insensitive and returns `HIGH`.
- `fromString` with unknown, null or blank input throws `IllegalArgumentException` whose message lists the valid values.

**Layers:** Domain.

**Dependencies:** None.

---

## Item 2: Priority and due date on `Task`

**Description:** Add a `priority` field (default MEDIUM) and an optional `dueDate` field (`LocalDateTime`) to the `Task` aggregate. Add a `create(title, description, priority, dueDate)` factory, keep the existing `create(title)` and `create(title, description)` overloads working, and extend `reconstitute(...)` with both fields. A null priority falls back to MEDIUM.

**Acceptance criteria:**
- The existing `create(...)` overloads produce a task with priority MEDIUM and a null due date.
- `create(title, description, Priority.HIGH, futureDate)` sets both fields.
- A due date in the past throws `IllegalArgumentException` with a clear message.
- `reconstitute(...)` accepts a priority and a due date without the future-date check, because persisted tasks can become overdue.

**Layers:** Domain.

**Dependencies:** Item 1.

---

## Item 3: Create a task with priority and due date via the API

**Description:** Carry the new fields through every layer on create. Add `TaskService.createTask(title, description, priority, dueDate)`. Add `priority` and `due_date` columns to `TaskEntity`, mapped in `TaskMapper` (priority stored as its name). Add optional `priority` (String) and `dueDate` fields to `CreateTaskRequest`; `TaskController` parses priority with `Priority.fromString`. `TaskResponse` returns both fields.

**Acceptance criteria:**
- `POST /api/tasks` with a priority and a future due date returns 201 with both fields in the response body.
- `POST /api/tasks` without them returns 201 with `"priority": "MEDIUM"` and `"dueDate": null`.
- A task saved and reloaded through `JpaTaskRepositoryAdapter` keeps its priority and due date.
- `TaskService` unit test verifies `verify(taskRepository, times(1)).save(...)` with the new fields set.

**Layers:** Application, Infrastructure, API.

**Dependencies:** Item 2.

---

## Item 4: List tasks filtered by priority and sorted by due date

**Description:** Extend `GET /api/tasks` with optional `priority` and `sort=dueDate` query parameters. Add a domain port method such as `TaskRepository.findByPriority(Priority)` and implement it in `JpaTaskRepositoryAdapter`. Sort by due date in `TaskService`, with tasks that have no due date last, so the domain needs no sorting abstraction.

**Acceptance criteria:**
- `GET /api/tasks` with no parameters behaves as before.
- `GET /api/tasks?priority=high` returns only HIGH tasks (case-insensitive).
- `GET /api/tasks?sort=dueDate` returns tasks in ascending due-date order, with tasks that have no due date last.
- Both parameters can be combined.

**Layers:** Domain (port), Application, Infrastructure, API.

**Dependencies:** Item 3.

---

## Item 5: Clear validation errors for invalid priority and past due date

**Description:** Make every rejection path return a consistent 400 Problem Detail that names the problem field. This covers an invalid `priority` in the POST body or query string, a past `dueDate`, and a malformed date that fails JSON parsing (today that falls through to the generic 500 handler). Add `GlobalExceptionHandler` mappings as needed, for example for `HttpMessageNotReadableException` and `MethodArgumentTypeMismatchException`.

**Acceptance criteria:**
- An invalid priority returns 400 with a message listing LOW, MEDIUM, HIGH and CRITICAL.
- A past due date returns 400 with a message saying the due date must be in the future.
- A malformed `dueDate` returns 400, not 500.
- Each case has a MockMvc integration test.

**Layers:** API.

**Dependencies:** Items 3 and 4.

---

## Notes

- **Schema:** `application.yml` uses `ddl-auto: validate` and the project has no migrations. The new columns work under the test and dev profiles (`create-drop`), but a real database would need a schema change. That is out of scope here.
- **Out of scope:** updating a task's priority or due date (PATCH) is not part of this story.
