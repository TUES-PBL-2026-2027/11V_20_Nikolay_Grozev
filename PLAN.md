# Development plan

**Prompt for Claude Code:** `Do step N from PLAN.md.`
**After each step:** run the check yourself → `/defense-check` → commit → next step.
**Tokens:** `/clear` between phases; `/model sonnet` for daily work; on errors paste only the relevant log lines.

## Phase 0: setup (manual, no tokens)
- [ ] Install JDK 25, Node.js, Docker Desktop, Git, Postman.
- [ ] GitHub repo (private, teacher as collaborator). Before the first commit, `.gitignore`: `target/`, `node_modules/`, `.next/`, `.env`, `.env.local`, `.idea/`.
- [ ] Download both services from start.spring.io (Maven, Java 25, Boot 4.2.1): Spring Web, Spring Data JPA, PostgreSQL Driver, Flyway, Validation, Spring Security, OAuth2 Resource Server.
- [ ] `npx create-next-app@latest frontend/src` (with Tailwind).
- [ ] Put `CLAUDE.md`, `DB_SCHEMA.md`, `PLAN.md` in the root and `SKILL.md` in `.claude/skills/defense-check/`.

## Phase 1: backend and database (priority 1)
| # | Task | Check |
|---|------|-------|
| 1 | `docker-compose.yml` with PostgreSQL only + `.env` and `.env.example`; both services load `.env` via `spring.config.import=optional:file:../../.env[.properties]` | Container is healthy |
| 2 | auth: config and Flyway V1 | Service starts; tables are in `auth_schema` |
| 3 | auth: entity, repository, service, DTOs, controller for `POST /api/auth/register` and `/login` (JWT), error handling | Postman: 201, duplicate email 409, login 200, wrong password 401 |
| 4 | auth: `GET /api/auth/me`, internal contact endpoint and internal reputation `PUT` (`/me` and contact include `reputationScore`) | `/me` with token 200; `/internal` without key 401; `PUT` changes the score |

`/clear`

| # | Task | Check |
|---|------|-------|
| 5 | catalog: config, Flyway V1, JWT verification | Tables are in `catalog_schema`; no token 401 |
| 6 | catalog: `GET /api/listings`, `GET /api/listings/{id}`, `POST /api/listings`; list shows `ACTIVE` only | Postman: create, list, negative price 400 |
| 7 | catalog: `BuyerContactClient` (interface + REST implementation); seller name and reputation in listing details | Details show both |
| 8 | catalog: Strategy + Factory Method | Compiles; short test for both channels |
| 9 | catalog: `POST /api/listings/{id}/interest`, `GET /api/notifications`, `PATCH /api/notifications/{id}/read`; notifications include `listingId`, `buyerId`, buyer reputation | 201; repeat 409; own listing 400; another user's notification 404; with auth stopped `contactAvailable: false`; fetch all buyers with one `BuyerContactClient.findContacts` call |

`/clear`

| # | Task | Check |
|---|------|-------|
| 9a | catalog: `POST /api/listings/{id}/sold`, `GET /api/deals` (rules in `DB_SCHEMA.md`) | Seller 200; other user 403; buyer without interest 400; sell twice 409; interest on `SOLD` 409 |
| 9b | catalog: `ReviewService`, `POST /api/reviews`, `GET /api/reviews?userId=`, `ReputationClient`; calculate the score in one repository query and keep every review as its own row | 201; second review 409; stranger 403; `score: 2` 400; target's reputation changes |

`/clear`

| # | Task | Check |
|---|------|-------|
| 10 | JUnit + Mockito tests for services and pattern classes (incl. invalid input and review rules), no real database; root `pom.xml` and Maven wrapper; remove or fix the generated `contextLoads` test | `mvnw.cmd test` passes even with Docker stopped |

`/clear`

## Phase 2: UI (priority 2)
| # | Task | Check |
|---|------|-------|
| 11 | Theme, layout and landing page from `frontend/STYLING.md`; registration, login and logout with Server Actions (token in an `httpOnly` cookie) | Register and log in in the browser |
| 12 | Catalog, listing details, new listing | A second user sees the listing |
| 13 | "Contact seller" button and notifications panel | Full scenario with two accounts |
| 13a | "Mark as sold" button and buyer reputation in notifications; "My deals" page with own reputation and review form; seller's reviews in listing details; choose what to show from the listing `status` | Two accounts rate each other; scores update |

`/clear`

## Phase 3: Docker (priority 3)
| # | Task | Check |
|---|------|-------|
| 14 | Multi-stage `Dockerfile` (non-root) and `.dockerignore` for all three apps | All three `docker build`s pass |
| 15 | Compose with everything: custom network, volume, database healthcheck | `docker compose up --build`; data survives `down` and `up` |

`/clear`

## Phase 4: Kubernetes (priority 4)
Docker Desktop → enable Kubernetes (if there is a choice: Kubeadm).

| # | Task | Check |
|---|------|-------|
| 16 | `k8s/`: PV, PVC (`storageClassName: manual`), StatefulSet and Service for PostgreSQL; ConfigMap; `k8s/examples/secret.example.yaml`; create the real Secret with `kubectl create secret` | Delete the database pod: data survives |
| 17 | Deployment + Service for all three (ClusterIP; frontend NodePort 30080), readiness probes | Scenario works on `localhost:30080`; `kubectl logs` |

`/clear`

## Phase 5: CI/CD and defense (priority 5)
Don't leave this to the last day: no working CI/CD means no VOT grade.

| # | Task | Check |
|---|------|-------|
| 18 | (manual) Self-hosted runner on the laptop; start it with `run.cmd` under your own user so it can read kubeconfig | Runner is `Idle` in GitHub |
| 19 | `.github/workflows/ci-cd.yml`: tests + frontend build (push and PR); images to GHCR tagged with the commit SHA (only on push to `main`; lowercase names) | All three images are in GHCR |
| 20 | Deploy job on self-hosted (`main` only): Secret from GitHub Secrets, SHA in manifests, `kubectl apply`, `rollout status`; public GHCR packages or `imagePullSecret` | Change UI text → push → new pods show the change |

`/clear`

### Optional categories and images (ship each step through CI/CD)
Do these only after step 20 works. Each step: commit → push → verify on `localhost:30080`.

| # | Task | Check |
|---|------|-------|
| 20a | Categories: `V2__seed_categories.sql`, `GET /api/categories`, optional `categoryIds` on create; select in the form, names on the listing; tests | Listing works with and without categories |
| 20b | Images backend: `ImageStorage` class, upload and download endpoints (rules in `DB_SCHEMA.md`); `IMAGES_DIR` volume in Compose (Dockerfile creates the folder owned by the non-root user); tests | Upload 201; wrong type 400; over 5 MB 413; 4th image 409; files survive `down` and `up` |
| 20c | Images in K8s and UI: PV and PVC for `IMAGES_DIR`, initContainer so the non-root user can write; optional file input, images in catalog and details; rewrite for `/api/images`, raise the Server Action body limit | Listing works with and without images; images survive a new deploy |

`/clear`

| # | Task | Check |
|---|------|-------|
| 21 | `README.md`: what it does, Mermaid diagram, both patterns (problem, pattern, why, where), run and test from scratch | Fresh `git clone` + README only → works |
| 22 | Rehearsal: live demo, `kubectl get/describe/logs`, delete the DB pod | You can explain everything without reading |

## Later features (optional, not scheduled)
Do these only if asked, after step 22. Before starting one, write its rules in `DB_SCHEMA.md`.

| # | Task | Check |
|---|------|-------|
| 23 | Two-way sale confirmation: `/sold` sets `PENDING`; `POST /api/listings/{id}/confirm` (chosen buyer), `/reject` (buyer or seller, back to `ACTIVE`, `buyer_id` cleared); `/api/deals` includes `PENDING`; UI buttons; update the MVP line in `CLAUDE.md` | Buyer confirms → `SOLD`; reject → `ACTIVE`; review on `PENDING` 409; interest on `PENDING` 409 |
| 24 | Reputation cap: each reviewer counts once towards a user's score, using their latest review | Two sales between the same pair change the score by at most 1 |
| 25 | Quality stars (1-5, buyer rates seller); average per reviewer first, then across reviewers | Invalid value 400; old reviews without stars still show |
| 26 | Public past sales on the seller's profile: title, price, review date, comment; no buyer names | Another user sees the history without buyer names |

Notes for these:
- Keep all sale state changes in `DealService`. In step 23, refuse interest when the status is not `ACTIVE` (the current check is only for `SOLD`).
- Never edit a migration that has already run. Each new one takes the next free version number, so the categories seed (20a) may not be `V2`.
- Listings do not store when they were sold. If step 26 needs the real sale date, add a `sold_at` column early; older sales will not have it.
- The cap does not stop someone registering many fake accounts; that needs verified email or phone (`is_verified`).
