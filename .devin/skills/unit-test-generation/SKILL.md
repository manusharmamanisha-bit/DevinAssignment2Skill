---
name: unit-test-generation
description: Reusable skill to generate JUnit 5 unit tests for Spring Boot application service classes with Mockito and AssertJ
argument-hint: "<path/to/Service.java> [options]"
allowed-tools:
  - read
  - grep
  - glob
  - edit
  - write
triggers:
  - user
  - model
---

Generate comprehensive JUnit 5 unit tests for the target Spring Boot application service class.

## Target

Read the service class specified by `$1` (e.g., `src/main/java/com/example/app/service/OrderService.java`).
If no argument is provided, search for the main service class in the project and prompt the user to confirm.

When the service class cannot be found, ask the user to provide the correct relative path.

## Test Template Rules

Create or overwrite the corresponding test file at `src/test/java/<mirrored-package>/<ClassName>Test.java`.

1. **Framework**
   - Use JUnit 5 (`org.junit.jupiter.api.*`).
   - Use Mockito: `@ExtendWith(MockitoExtension.class)`.
   - Annotate repository / mapper / external clients / other service dependencies with `@Mock`.
   - Annotate the service under test with `@InjectMocks`.

2. **Assertion Library**
   - Prefer AssertJ (`assertThat`, `assertThatThrownBy`).
   - Avoid JUnit `assertEquals`/`assertTrue` unless the existing test files already use them.

3. **Test Structure**
   - Follow Arrange-Act-Assert (AAA) with a blank line between each section.
   - Use descriptive test names: `should<ExpectedBehavior>When<StateUnderTest>`.
   - Keep tests independent; do not share mutable state.

4. **Coverage**
   - Test every public method.
   - For each method include:
     - Happy path
     - Not-found / missing-data path (if applicable)
     - Validation / business-rule violation path (if applicable)
     - Exception scenario with `assertThatThrownBy`
   - For CRUD and workflow services, test create, read, update, delete, and state transitions.

5. **Mocking**
   - Mock repositories, mappers, external clients, and other service dependencies only.
   - Do not mock POJOs/DTOs or value objects.
   - Verify interactions when side effects matter (`Mockito.verify`).

6. **Test Data Factories**
   - Add private helper methods at the bottom of the test class to build test objects.
   - Name helpers to match the project classes:
     - `createTestEntity()` / `createTestEntity(Long id)` for entities
     - `createTestRequest()` for request DTOs
     - `createTestResponse()` for response DTOs
     - `createTest<DtoName>()` for other DTOs used by the service
   - Keep helpers simple and deterministic.

7. **Code Style**
   - Match the project's package, imports, and naming conventions.
   - Use `var` only if the existing test files already use `var`.
   - Group imports consistently with the codebase.

## Output

- Write the generated test file to disk.
- Report the file path and a summary of tests created (count by method and scenario).
- Do not run the test suite unless explicitly asked.

## Manual Trigger / Validation

The helper scripts `run-skill.ps1` (Windows) and `run-skill.sh` (Linux/macOS) can trigger the skill and run the generated tests.

```bash
# Windows
.\run-skill.ps1 customer-service/src/main/java/com/example/app/service/OrderService.java

# Linux/macOS
./run-skill.sh customer-service/src/main/java/com/example/app/service/OrderService.java
```

If no argument is given, the scripts default to the sample `CustomerService.java`.
