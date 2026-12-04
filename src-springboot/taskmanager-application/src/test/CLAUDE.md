# Application Tests — TaskManager (Spring Boot)

Testing basics (JUnit 5, Mockito, AAA, `@Nested`, `@DisplayName`) are in
`src-springboot/CLAUDE.md` → Testing Conventions. TDD and `mvn clean test` are in
`.claude/rules/springboot.md`. This file covers only what is specific to this module.

Domain-layer rules: @../../../../.claude/rules/domain-layer.md

## Scope

- Unit tests for application services only. No Spring context, no `@SpringBootTest`, no MockMvc.
- Mirror the main package: `TaskService` → `application/services/TaskServiceTest.java`.

## Structure

- One `@Nested` class per service operation (`CreateTaskOperations`, `StartTaskOperations`, ...).
- Name methods `shouldXWhenY` (e.g. `shouldThrowTaskNotFoundExceptionWhenTaskNotFound`).
  `@DisplayName` is the same sentence in lowercase.
- Mark the sections with `// Arrange`, `// Act`, `// Assert`; use `// Act & Assert` for `assertThrows`.
- Cover every operation with three cases: success, missing task (`TaskNotFoundException`),
  and domain rule violation (`IllegalStateException` / `IllegalArgumentException`).

## Mocking

- Mock only the repository ports (`@Mock TaskRepository`) and inject them with `@InjectMocks`.
- Use real domain objects: build them with `Task.create(...)` and set state with
  `task.start()`, `task.complete()` or `task.cancel()`.
- Verify explicitly: `verify(repo, times(1)).save(task)`. On failure paths, also assert
  `verify(repo, never()).save(any(Task.class))`.

## Don't

- Don't mock domain types (`Task`, `TaskId`, value objects) or call `reconstitute` to fake state.
- Don't use bare `verify(mock)` or `atLeastOnce()`; always say `times(n)` or `never()`.
- Don't mix assertion styles inside a file. Existing tests use JUnit `Assertions`;
  AssertJ is available but unused.
- Don't test domain rules here (title length, status transitions). Those belong in
  `taskmanager-domain` tests. Here, only check that the service propagates the failure and doesn't save.
