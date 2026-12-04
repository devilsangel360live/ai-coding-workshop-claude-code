---
paths:
  - "src-dotnet/src/TaskManager.Domain/**/*.cs"
  - "src-springboot/taskmanager-domain/**/*.java"
---

# Domain Layer Rules (both stacks)

- Value objects expose a static parse method: `FromName` in C#, `fromString` in Java.
- Invalid input throws `ArgumentException` (C#) or `IllegalArgumentException` (Java) with a message that lists the valid values.
- The domain layer never references logging, HTTP, or persistence types.
