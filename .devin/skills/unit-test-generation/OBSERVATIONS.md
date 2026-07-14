# Observations: Limitations of Rule-Based Skill Invocation

## What Worked

- The `unit-test-generation` skill delivered a clear, reusable JUnit 5 + Mockito + AssertJ template.
- It standardised test names (`should<ExpectedBehavior>When<StateUnderTest>`), AAA layout, and test-data factory helpers.
- The generated `CustomerServiceTest.java` covered 21 scenarios and passed all tests.
- The skill is project-scoped under `.devin/skills/unit-test-generation/SKILL.md` and is discoverable via `devin skills list`.

## Limitations Observed

### 1. No direct CLI execution

`devin skills` only supports `list`, `show`, and `paths`; there is no `devin skills run` or `devin skills invoke`. The only headless option is `devin -p "..."`, which requires an authenticated Devin CLI session. In this environment `devin auth status` reported `Not logged in`, so the skill could not be triggered from a script without manual login.

### 2. Skill tool cannot pass arguments

The `SKILL.md` prompt uses `$1` to refer to the target service file, but the model `skill` tool has no argument field. Invoking the skill with `skill invoke unit-test-generation` loaded the prompt but left the target unspecified, so the model had to locate `CustomerService.java` manually. Arguments only work in chat prompts such as `@unit-test-generation customer-service/src/main/java/.../CustomerService.java`.

### 3. Allowed-tool mismatch

`SKILL.md` declares `allowed-tools: read, grep, glob, edit, write`, yet both `devin skills show` and the `skill` tool invocation reported only `read, grep, glob, edit` as auto-approved. `write` was treated as "other" and could require user permission. The skill also cannot run `mvn test` autonomously because `exec` is not in its allowed-tools list, so the implementation script must validate the generated tests separately.

### 4. No automatic feedback loop

The skill is a static prompt. It reads the source code, writes the test file, and stops. It cannot:

- compile the generated test,
- run `mvn test` to verify the result,
- or update the tests when the service changes.

This means a wrapper script is required to close the loop.

### 5. Rule-based generation is brittle to code changes

If `CustomerService` method signatures, return types, or business rules change, the existing test file must be regenerated or manually updated. The skill does not keep tests in sync with the source automatically.

### 6. Skill discovery is inconsistent

`devin skills list` correctly found `/unit-test-generation`, but the `skill` tool's own `list` command returned `No skills found in C:\Users\Administrator\Assignment2Skill` even though the skill directory exists at `.devin/skills/unit-test-generation/SKILL.md`. This forces the user to use `devin` commands rather than the `skill` tool for discovery.

### 7. Trigger syntax differs by client

- Windsurf / Devin IDE: `@unit-test-generation`
- Devin CLI: `/unit-test-generation`

A reusable implementation script must either detect the client or ask the user to paste the correct prompt.

### 8. Limited to existing, well-structured services

The skill assumes a Spring Boot service with repositories/mappers and clear CRUD operations. It cannot generate tests if the service class does not exist or if the project uses a non-standard layout.

## Conclusion

Skills are useful for standardising and accelerating repetitive generation tasks, but they are currently most effective as *assistant prompts* inside a chat/IDE rather than as standalone, fully automated scripts. The `run-skill.ps1`/`run-skill.sh` wrapper bridges this gap by prompting the user to trigger the skill and then running `mvn test` to validate the result.

The wrapper scripts have been made reusable: they accept a service file path as an argument, discover the Maven module by locating `pom.xml`, and run `mvn test -Dtest=<ClassName>Test`.
