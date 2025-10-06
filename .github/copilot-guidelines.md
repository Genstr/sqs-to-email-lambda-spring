# Copilot Usage Guidelines for `sqs-to-email-lambda-spring`

These guidelines help ensure AI-assisted code contributions remain secure, testable, maintainable, and consistent with the goals of this AWS Lambda (Java 21 + Spring Boot) project.

## 1. Scope of Acceptable AI Assistance
Use Copilot to accelerate:
- Boilerplate (POJOs, test scaffolding, configuration classes)
- Repetitive patterns (logging wrappers, builder code)
- Unit / integration test generation
- Documentation drafts (README sections, ADR stubs)
- Refactoring suggestions (method extraction, naming)

Avoid relying on Copilot for:
- Security-critical logic (credentials handling, cryptography)
- IAM policy definitions without verification
- Business decisions or architectural changes without review

## 2. Code Style & Conventions
- Java 21 features allowed (records, pattern matching, switch enhancements) — use only when clarity improves.
- Prefer immutability where practical.
- Keep methods short and cohesive (< 40 lines target).
- Logging: use `org.slf4j.Logger` at appropriate levels (INFO: lifecycle; ERROR: failures of a single message; WARN: degraded mode).
- No `System.out.println`.
- Use descriptive variable names (no single letters except in short lambdas).

## 3. Spring & AWS Lambda Specifics
- Spring context startup costs must remain minimal—avoid adding unnecessary starters or heavy autoconfigurations.
- Only create beans required for the Lambda execution path.
- All processing must tolerate malformed SQS messages gracefully (never throw to fail the batch).
- SES call logic must remain isolated in `EmailSenderService`.
- Template logic lives only in `EmailTemplateService` — don’t spread Velocity usage elsewhere.

## 4. Testing Requirements
- Minimum 80% instruction coverage enforced (JaCoCo).
- Every new service class must have unit tests covering happy path + at least one failure path.
- Integration tests: only add when exercising combined behavior (e.g., message → template → sender) or verifying Spring context wiring.
- Avoid brittle tests (e.g., asserting full HTML string; assert key fragments instead).
- When Copilot suggests a test, manually verify assertions are meaningful (no tautologies or testing mocks only).

## 5. Security & Secrets
- Do NOT hardcode emails, AWS account IDs, regions, or credentials.
- ENV var names allowed: `EMAIL_SOURCE`, `AWS_REGION` (fallback already implemented).
- Never log full message bodies containing potential PII beyond what is necessary to diagnose structure errors.
- Do not add dependencies for secret scanning—rely on external pipeline if needed.

## 6. Dependency Management
- All new dependencies must be justified (performance, readability, or correctness gain).
- Prefer existing stack (Spring Core, Jackson, AWS SDK v2, Velocity) before introducing new frameworks.
- Avoid transitive bloat: if Copilot suggests a large framework for a small utility (e.g., Apache Commons Collections for one method), implement manually or use JDK.

## 7. Prompting Copilot Effectively
When generating code:
- Provide the class purpose (e.g., “Create a service that converts EmailEvent to SES request”).
- Specify failure handling (“Return early on invalid input; never throw unchecked exceptions to the Lambda handler”).
- Include constraints (“Must not allocate large temporary lists; streaming preferred”).

For tests:
- Say: “Generate unit tests for EmailTemplateService: default template, ad-hoc template with fallback on invalid syntax.”

## 8. Reviewing AI-Generated Code
Before accepting suggestions, validate:
- No hidden blocking calls (e.g., network I/O added unexpectedly)
- No recursion when iteration suffices
- Resource usage: no unnecessary object creation in hot paths
- Coverage impact: add tests if logic branches added

## 9. Commit & PR Practices
- One logical change per commit (e.g., “Add bounce handling (no-op) + tests” is OK; avoid mixing unrelated refactors).
- PR description must explain rationale, not just “Copilot suggested this”.
- Include: risk assessment + test evidence (paste coverage delta if complex).

## 10. Template & Rendering Rules
- Keep all default templates under `src/main/resources/templates/`.
- Ad-hoc templates from events must never write files or access disk.
- If Copilot suggests template caching strategy, only implement after profiling or demonstrated cold start impact.

## 11. Performance Considerations
- Avoid reflection-heavy patterns beyond what Spring already uses.
- Minimize static initialization overhead (no heavy singletons added without need).
- Don’t introduce blocking waits or thread pools; Lambda concurrency handled by AWS.

## 12. Error Handling Philosophy
- Fail fast inside a message scope; never throw to AWS Lambda runtime for a single malformed message.
- Log concise error summaries; include truncated payload only when useful.
- If Copilot suggests retry loops around SES, reject unless exponential backoff & idempotency strategy designed.

## 13. Forbidden / Discouraged Patterns
| Pattern | Reason |
|---------|--------|
| Catch-all `Exception` without logging context | Hides root cause |
| Swallowing exceptions silently | Breaks observability |
| Using `@SneakyThrows` | Obscures contract |
| Adding Lombok just for getters/setters | Minimal gain vs added dependency |
| Static mutable state (except Spring-managed) | Concurrency risk |
| Large utility “god” classes | Reduces cohesion |

## 14. Introducing New Features with Copilot
Checklist before merging:
- [ ] Added/modified tests
- [ ] Coverage still ≥ 80%
- [ ] No new unchecked exceptions escaping handler
- [ ] Logging level appropriate
- [ ] SES request structure unchanged unless intentionally modified
- [ ] README updated if behavior visible externally

## 15. Manual Validation Steps (Pre-Deploy)
```
mvn clean verify
unzip -l target/sqs-to-email-lambda-spring-lambda.jar | find "SQSEmailLambdaHandler"
```
Optional local simulation (pseudo):
```
aws lambda invoke \
  --function-name YourFn \
  --payload file://sample-sqs-event.json out.json
```

## 16. Handling Copilot Misfires
If Copilot suggests:
- Deprecated APIs → Replace with current AWS SDK v2 versions
- Raw string concatenation for HTML → Keep; no need for StringBuilder unless profiling says so
- Adding unused imports → Remove before commit

## 17. Documentation Generated by Copilot
All AI-generated doc blocks must be reviewed for accuracy. Remove speculative statements (e.g., “This guarantees…” unless true and tested).

## 18. Intellectual Property & Attribution
Do not paste proprietary or licensed code fragments from external sources into prompts. Keep generated output original and auditable.

## 19. When NOT to Use Copilot
- Writing minimal one-line refactors faster to do manually
- Sensitive security or compliance-related logic
- Complex concurrency designs (not relevant here, but principle stands)

## 20. Escalation / Review Triggers
Trigger manual architectural review if:
- Adding persistent storage
- Introducing asynchronous message fan-out
- Changing templating engine
- Switching from simple SES API to bulk/multipart sending

---
Feel free to extend these guidelines in future PRs (append section 21+). Keep this file focused: actionable, concise, and project-aligned.
