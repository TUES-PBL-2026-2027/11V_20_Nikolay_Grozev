# ShopGroz

C2C platform: every user can both sell and buy.
MVP: register → create listing → "Contact seller" → seller sees the buyer's contact → seller marks it sold to that buyer → both sides rate each other (+1/-1). Reputation rules: `DB_SCHEMA.md`.
A listing may optionally have categories and images (`PLAN.md` steps 20a-20c, after CI/CD works).

I am a student and a beginner in Spring Boot, Docker and Kubernetes. I defend this project orally and must understand every file.

## Workflow
- Do one `PLAN.md` step at a time. Read only that step and the files it needs.
- Read `DB_SCHEMA.md` only for tables, migrations or inter-service REST.
- Write readable code, the simplest working version. No unneeded libraries or abstractions (no Lombok, MapStruct, message brokers, API gateway).
- After each step: explain what you did and why in up to 5 sentences; explain each new concept or annotation in 1 line.
- Never commit or push. Propose a commit message; I commit after `/defense-check`.

## Stack and structure
Java 25, Spring Boot 4.2.1 (no 3.x dependency names), Maven, PostgreSQL 17, Flyway, Spring Data JPA (`ddl-auto: validate`), Next.js + Tailwind CSS, JUnit 5 + Mockito.

```
backend/auth-user-service/             port 8081, auth_schema
backend/catalog-notification-service/  port 8082, catalog_schema
frontend/src/                          port 3000
k8s/  .github/workflows/  docker-compose.yml
pom.xml                        <modules> only: one command runs all tests
```

## Architecture
- `Controller -> Service -> Repository`; dependencies point only downward.
- Controller: HTTP, DTOs, `@Valid`. No business logic or SQL.
- Service: business rules. Repository: interface, data access only.
- Constructor injection with `final` fields; no field `@Autowired`.
- Return only DTOs (`record`), never entities.
- Each service uses only its own schema. Access the other service's data only via REST, behind an interface (`BuyerContactClient`, `ReputationClient`).
- Frontend: no business rules. Only the Next.js server calls the backend (Server Components read, Server Actions write), using `AUTH_SERVICE_URL` and `CATALOG_SERVICE_URL` read at runtime (same service names in Compose and K8s). The JWT is in an `httpOnly` cookie. Conventions: `frontend/STYLING.md`.
- Images (step 20c) are the exception: the browser loads them through an `/api/images` rewrite. Its target is fixed at build time: pass it as `ARG`, defaulting to the service name.

## Design patterns (catalog-notification-service)
Problem: the buyer's contact is displayed differently depending on their preferred channel.
- **Strategy:** `ContactStrategy.toAction(contact, listingTitle)` returns `ContactAction(label, link)`. Implementations: `EmailContactStrategy` (`mailto:`), `PhoneContactStrategy` (`tel:`).
- **Factory Method:** abstract `ContactStrategyCreator` with `protected abstract ContactStrategy createStrategy()`; subclasses `EmailStrategyCreator`, `PhoneStrategyCreator`. The service receives `List<ContactStrategyCreator>` via its constructor and selects by `channel()`. Do not replace with a `switch` factory (that is Simple Factory).

## Security
- BCrypt passwords. JWT (HS256): auth service issues, both services verify (Spring Security resource server), `sub` = userId.
- `/internal/**` requires the `X-Internal-Api-Key` header; the frontend never routes to it.
- Secrets only from env / K8s Secret. Never in code, YAML or git.

## Clean code
- No empty `catch`, magic numbers, duplication, commented-out code or compiler warnings.
- Validate input at the boundary; handle errors in one `@RestControllerAdvice`.
- Short methods, meaningful names, comments only for "why".

## Commands (Windows cmd)
- Tests: `mvnw.cmd test` (from root)
- Local: `docker compose up --build`
- K8s: `kubectl apply -f k8s/`

## Out of scope
Guest role, payments, chat, delivery. Also out: category management, image resizing, CDN, cache, queue.

## Sources of truth
`CLAUDE.md`, `DB_SCHEMA.md` and `PLAN.md` are authoritative. Do not read `docs/` unless I ask. If anything there conflicts, follow these three files.