---
name: defense-check
description: Pre-commit review of changed code, then OOP, database and VOT teacher-style questions to prepare for the oral defense.
disable-model-invocation: true
allowed-tools: Bash(git status *) Bash(git diff *)
---

# Defense check

Be brief. Write all explanations, findings, exam questions and answer feedback **in Bulgarian**. Write the commit message in English.

1. Run `git status --short` and `git diff HEAD`; also read new untracked files. Review only changed code, skipping generated files (`target/`, `.next/`, `package-lock.json`, `mvnw*`). If nothing changed, say so and stop.
2. Check against `CLAUDE.md`: secrets in code, empty `catch`, SQL or business logic in a controller or the UI, field injection, broken layer or schema boundaries, magic numbers, dead or duplicated code. List up to 5 issues (file:line). Do not fix unless asked.
3. As a teacher, ask 2–3 questions specific to this code (depending on the change: OOP and patterns, database, Docker/K8s/CI) plus 1 "What would you change if…?" question. Do not give answers. **Stop and wait.**
4. After my answers: mark each correct, partial or wrong and say what is missing, in 1–3 sentences.
5. If there are no serious issues, propose a commit message. Do not commit.
