# The Plan for Phase 1 – Bootstrap & DevOps Foundations

> Objective: Deliver a fully functional, containerized ProductService (CRUD over Products) backed by PostgreSQL, with schema migrations (Flyway), validation, basic observability (Actuator), automated build/test workflow, and deployment pipeline foundation targeting AWS (ECR + ECS Fargate). This file is the authoritative checklist for Phase 1.

---
## Table of Contents
1. Scope & Success Criteria
2. Architecture (Phase 1 Slice)
3. Local Environment Prerequisites
4. Technology Stack (Phase 1 Only)
5. Step-by-Step Plan
6. Endpoint Contract (Initial)
7. Data Model & Migration Strategy
8. Error Handling & Response Format
9. Logging & Correlation
10. Docker & Container Strategy
11. CI/CD Initial Pipeline Outline (GitLab)
12. AWS Deployment Targets (Phase 1 Depth)
13. Versioning & Tagging
14. Verification Checklist
15. Future (Out-of-Scope for Phase 1)
16. Explanations & Rationale
17. TODOs & Status

---
## 1. Scope & Success Criteria
**In Scope**
- Product CRUD REST API
- PostgreSQL integration via Spring Data JPA
- Flyway versioned migrations (baseline + incremental)
- Validation on input DTOs
- Layered architecture (controller/dto/service/repository/domain/exception/config)
- Global exception handling (structured errors)
- Actuator (health, metrics basic)
- Multi-stage Dockerfile + Docker Compose (app + db)
- Basic tests (unit + minimal integration with Testcontainers)
- GitLab CI pipeline (build + test + image build + push to ECR placeholder)
- ECS task definition/deployment manual or scripted (minimum viable)

**Success Criteria**
- Run locally with `docker compose up` producing healthy service at `http://localhost:8080`.
- `POST /api/products` creates product persisted in Postgres; visible via `GET` endpoints.
- Flyway logs show applied migrations (no manual SQL drift).
- GitLab pipeline passes on the default branch.
- Image available in AWS ECR (tagged with commit SHA).
- ECS service runs container and health endpoint passes.

---
## 2. Architecture (Phase 1 Slice)
```
Client → REST Controller → Service → Repository → Postgres (RDS local: container)
                              ↑
                        Validation / Exceptions
Infrastructure: Flyway (startup), Actuator, Logging, Docker, CI Pipeline.
```
Single microservice; no gateway/security yet (deferred Phase 2).

---
## 3. Local Environment Prerequisites
Install / verify:
- Java 21 (e.g. `sdk install java 21-tem`) or Temurin distribution
- Maven (wrapper included: `./mvnw`)
- Docker + Docker Compose V2
- psql or DB GUI (DBeaver / TablePlus) optional
- curl or HTTP client (Postman / Insomnia)
- Git
- jq (optional for JSON inspection)
- Make (optional for helper scripts)
- AWS CLI v2 (for later push/deploy)

Optional (later): act (simulate GitHub Actions), pre-commit hooks, SonarQube local.

---
## 4. Technology Stack (Phase 1 Only)
- Spring Boot 3.x / Java 21
- Spring Web, Data JPA, Validation, Actuator
- Flyway Core
- PostgreSQL 16
- Testcontainers (Postgres) for integration tests
- SLF4J + Logback (default) with correlation ID filter
- Docker (multi-stage) / Docker Compose
- GitLab CI pipeline (build/test/image push)

---
## 5. Step-by-Step Plan
Each step lists: Goal / Actions / Notes.

### Step 1: Package Structure
- Goal: Maintain clean separation of concerns.
- Actions: Create packages: `config, domain, repository, service, dto, web, exception, util` under base.
- Notes: Keep Product entity only in `domain`.

### Step 2: Add Dependencies
- Goal: Enable persistence, validation, migrations, monitoring, testing.
- Actions: Update `pom.xml` with: `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `flyway-core`, `postgresql`, `spring-boot-starter-actuator`, testcontainers dependencies.
- Notes: Use versions managed by Spring Boot BOM.

### Step 3: Configuration Files
- Goal: Profile-based config.
- Actions: Replace `application.properties` → `application.yaml`; create `application-local.yaml`.
- Notes: `spring.jpa.hibernate.ddl-auto=validate`; Flyway auto-migration.

### Step 4: Domain Model
- Goal: Define Product entity.
- Actions: Fields: `id (UUID)`, `sku`, `name`, `description`, `price (BigDecimal)`, `currency`, `status (ENUM)`, `createdAt`, `updatedAt`.
- Notes: Use `@Enumerated(EnumType.STRING)`; UUID generated in code or DB default.

### Step 5: Flyway Migration V1
- Goal: Baseline schema.
- Actions: Create `V1__create_product_table.sql` with table + unique index on sku + name index.
- Notes: Keep naming consistent (snake_case columns).

### Step 6: Repository Layer
- Goal: Data access abstraction.
- Actions: `ProductRepository extends JpaRepository<Product, UUID>`; add `Optional<Product> findBySku(String sku)`.
- Notes: Use `@Repository` optional (Spring Data auto-detects).

### Step 7: Service Layer
- Goal: Encapsulate business rules.
- Actions: `ProductService` with methods: `create`, `getById`, `getBySku`, `search(Pageable, query)`, `update`, `delete`.
- Notes: Enforce SKU uniqueness, handle not found.

### Step 8: DTOs & Mapping
- Goal: Decouple API contract.
- Actions: Records: `CreateProductRequest`, `UpdateProductRequest`, `ProductResponse` (already created); introduce dedicated mapper class to remove inline mapping logic from service.
- Notes: Use manual mapper class for clarity.

### Step 9: Validation
- Goal: Reject invalid data early.
- Actions: Add annotations: `@NotBlank`, `@Positive`, `@Pattern` (currency), optional custom `@ValidSku` later.
- Notes: Controller methods annotated with `@Valid`.

### Step 10: Exception Handling
- Goal: Consistent error format.
- Actions: `@ControllerAdvice` -> map to JSON: `{timestamp, status, error, message, path, correlationId, fieldErrors?}`.
- Notes: Define custom exceptions: `NotFoundException`, `DuplicateSkuException`.

### Step 11: REST Controller
- Goal: Expose CRUD endpoints.
- Actions: Implement `/api/products` endpoints (see section 6).
- Notes: Return `201 Created` with `Location` header on create.

### Step 12: Logging & Correlation
- Goal: Trace requests end-to-end.
- Actions: Add servlet filter: generate `X-Correlation-Id` if absent; put in MDC; append to log pattern.
- Notes: Future: propagate via messaging.

### Step 13: Actuator
- Goal: Health + metrics basis.
- Actions: Enable `/actuator/health`, `/actuator/info`, `/actuator/metrics`; expose health groups if needed.
- Notes: Add build info via `spring-boot-maven-plugin` config.

### Step 14: Dockerfile (Multi-Stage)
- Goal: Create minimal runtime image.
- Actions: Stage 1 build with Maven wrapper; Stage 2 runtime (JRE / distroless) non-root user.
- Notes: Consider layered jar for cache.

### Step 15: Docker Compose
- Goal: One-command local stack (temporary per-service location; future shared repo).
- Actions: Add `docker-compose.yml` under this service for now containing `postgres` and `product-service`.
- Notes: This file WILL be moved later to a dedicated infrastructure or environment repository (e.g. `platform-compose` or root `infrastructure` repo) and become a common multi-service compose configuration once more microservices are added. Design it so service names and networks are generic (e.g. network `platform-net`). Keep environment variables externalizable (e.g. `.env` file) to ease relocation.

### Step 16: Tests
- Goal: Quality baseline.
- Actions: Unit test service (duplicate SKU); Integration test with Testcontainers Postgres (create + fetch).
- Notes: Keep test runtime < 10s.

### Step 17: Makefile (Optional)
- Goal: Simplify commands.
- Actions: Targets: `build`, `test`, `run`, `compose-up`, `compose-down`, `publish`.
- Notes: Pure convenience.

### Step 18: Manual AWS CLI Deployment (Pre-CI)
- Goal: Prove the container runs on AWS Fargate before automating.
- Actions:
  1. Create (or reuse) ECR repo & push image (login with `aws ecr get-login-password`).
  2. Ensure CloudWatch log group `/ecs/product-service` exists.
  3. Create ECS cluster (e.g. `product-platform`).
  4. Create/attach execution role `ecsTaskExecutionRole` (policy: `AmazonECSTaskExecutionRolePolicy`).
  5. (Optional) Provision RDS Postgres or temporarily use a public test instance.
  6. Prepare `taskdef.json` with image tag + env vars (datasource URL, user, password, profile).
  7. Register task definition via `aws ecs register-task-definition`.
  8. Create or reuse VPC/subnet + security group (open 8080 for initial test).
  9. Create ECS service with `--launch-type FARGATE` and `assignPublicIp=ENABLED`.
  10. Retrieve task ENI public IP and call `/actuator/health`.
- Notes: Keep credentials out of taskdef file by later moving DB password to Secrets Manager; minimal CPU 256 / mem 512 for dev. After success, proceed to pipeline automation.

### Step 19: GitLab CI Pipeline
- Goal: Automate build, test, image build/push, optional controlled deployment.
- Actions: Add `.gitlab-ci.yml` with stages `verify`, `docker`, `deploy` (deploy manual initially).
- Branch Strategy: Pipeline runs on `main` and `dev` branches automatically (feature branches run verify + docker but skip deploy by rule). Use `rules` or `only`/`except`:
  ```yaml
  workflow:
    rules:
      - if: $CI_COMMIT_BRANCH
  ```
  In jobs:
  ```yaml
  verify:
    rules:
      - if: '$CI_COMMIT_BRANCH =~ /.+/'
  docker:
    rules:
      - if: '$CI_COMMIT_BRANCH =~ /main|dev|feature\/.+/'
  deploy:
    rules:
      - if: '$CI_COMMIT_BRANCH == "dev"'
        when: manual
      - if: '$CI_COMMIT_BRANCH == "main"'
        when: manual
  ```
- Manual Deploy Job Meaning: A human-triggered job in GitLab UI; it updates the ECS task definition & service using latest image (ensures review / gating). Future phases will enhance with smoke tests, canary, rollbacks.
- Notes: Add cache for `.m2`; store image with tags `latest`, short SHA, branch (`dev`).

### Step 20: ECR Repository Setup
- Goal: Remote image registry.
- Actions: Create ECR repo `product-service`; capture registry URI; set GitLab CI variables (`ECR_REGISTRY`, `ECR_REPOSITORY`).
- Notes: Use least-privilege IAM policy (push only + scan on push). Configure variables: `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_REGION`, `ECR_REGISTRY`, `ECR_REPOSITORY`.

### Step 21: Image Tagging
- Goal: Traceability.
- Actions: Tag image with short SHA + `latest` + semantic version when releasing.
- Notes: Add OCI labels (`org.opencontainers.image.source`, `revision`, `created`).

### Step 22: ECS Fargate Deployment (Refinement)
- Goal: Harden the manual deployment into repeatable commands.
- Actions: Script ECS service update (bash script or make target) that:
  1. Renders taskdef JSON with new image tag.
  2. Registers new task definition.
  3. Calls `aws ecs update-service --force-new-deployment`.
- Notes: Keep infra creation (cluster/VPC) outside pipeline for now.

### Step 23: Secrets & Config
- Goal: Secure credentials & externalize config.
- Actions: Place DB password in Secrets Manager; non-secret params (DB host, name) in SSM Parameter Store; map to env vars in task definition.
- Notes: Spring Boot reads via `SPRING_DATASOURCE_*` environment variables.

### Step 24: Logging Configuration
- Goal: Structured, concise logs.
- Actions: Adjust logback pattern to include correlationId; set log levels (Hibernate SQL warn).
- Notes: Plan JSON encoder for later observability phase.

### Step 25: README & Docs
- Goal: Onboarding clarity.
- Actions: Rewrite README to cover prerequisites, local run, tests, Docker, manual AWS deploy, link to `docs/`.
- Notes: Keep crisp; defer advanced info to future phases.

### Step 26: Verification & Hardening
- Goal: Ensure completeness & readiness for Phase 2.
- Actions: Execute checklist (section 14); resolve gaps; create git tag `v0.1.0` and annotated tag `phase1-complete`.
- Notes: Prepare issues for Phase 2 (security) after closure.

---
## 6. Endpoint Contract (Initial)
| Method | Path | Description | Status Codes |
|--------|------|-------------|--------------|
| POST | /api/products | Create product | 201, 400, 409 |
| GET | /api/products/{id} | Get by UUID | 200, 404 |
| GET | /api/products/sku/{sku} | Get by SKU | 200, 404 |
| GET | /api/products | Page + optional `q` (name/sku contains) | 200 |
| PUT | /api/products/{id} | Update mutable fields | 200, 400, 404, 409 |
| DELETE | /api/products/{id} | Soft or hard delete (Phase 1 hard) | 204, 404 |

Pagination params: `page` (0), `size` (20, max 100), `sort` (field, asc|desc). Query param `q` searches sku OR name (ILIKE).

---
## 7. Data Model & Migration Strategy
Table: product
- id UUID PK
- sku VARCHAR(64) UNIQUE NOT NULL
- name VARCHAR(255) NOT NULL
- description TEXT NULL
- price NUMERIC(10,2) NOT NULL
- currency CHAR(3) NOT NULL
- status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
- created_at TIMESTAMPTZ NOT NULL DEFAULT now()
- updated_at TIMESTAMPTZ NULL

Indexes:
- `product_sku_uq` (unique)
- `idx_product_name` (btree on lower(name)) optional for search performance

Migration Flow:
- V1: create table + indexes
- Future examples: V2 add column, V3 backfill, V4 constraint tighten (zero-downtime discipline)

---
## 8. Error Handling & Response Format
Standard error JSON:
```
{
  "timestamp": "2025-09-29T12:34:56Z",
  "status": 404,
  "error": "NOT_FOUND",
  "message": "Product not found: 123e...",
  "path": "/api/products/123e...",
  "correlationId": "e6c9d3b0-...",
  "fieldErrors": [ {"field":"price","message":"must be positive"} ]
}
```

---
## 9. Logging & Correlation
- Add filter to inject `X-Correlation-Id` if missing.
- Include in MDC key `corrId`.
- Log pattern excerpt: `%d{ISO8601} level=%-5p corrId=%X{corrId} trace=%X{traceId} span=%X{spanId} logger=%c msg="%m"%n`.

---
## 10. Docker & Container Strategy
- Multi-stage build reduces image size.
- Non-root user for runtime.
- Externalize configuration via environment variables.
- Health check: Rely on Actuator `/actuator/health` (later can add container HEALTHCHECK).

---
## 11. CI/CD Initial Pipeline Outline (GitLab)
Pipeline Stages (initial):
1. verify (all branches): Maven build + tests.
2. docker (all branches): Build & push image (branch-specific tag). Feature branches may push to allow integration tests in future ephemeral envs.
3. deploy (manual on dev & main): Human approval triggers ECS service update using most recent image.

Rationale for Manual Deploy: Provides a gating control while AWS familiarity is built. Later will be automated with additional safeguards (smoke tests, health check loop, rollback triggers, environment promotions).

Branch Tags example:
- main: `main`, `latest`, `<short-sha>`
- dev: `dev`, `<short-sha>`
- feature/foo: `feature-foo-<short-sha>` (optional push)

---
## 16. Explanations & Rationale
### ECS vs EC2 (Why ECS?)
| Aspect | EC2 | ECS (on Fargate) |
|--------|-----|------------------|
| Responsibility | You manage OS, patches, scaling | AWS manages compute (Fargate) & scheduling |
| Deployment | Custom scripts / user data | Task definitions & services declarative |
| Scaling | Manual or custom autoscaling | Built-in service autoscaling policies |
| Resource Utilization | Risk of over/under provisioning | Per-task vCPU/Mem billing (Fargate) |
| Load Balancing | Configure ALB/target groups manually | Integrated with service definition |
| Security Surface | Larger (full VM) | Reduced (container runtime abstraction) |
| Operational Overhead | Higher | Lower |
| Abstraction Level | IaaS | Orchestrated containers (CaaS) |

We choose ECS (with Fargate) to avoid managing EC2 host lifecycle, reduce patching/security overhead, get simpler scaling & deployment primitives early, and focus on application learning rather than infrastructure heavy lifting. EC2 would require managing AMIs, capacity, and more custom automation.

### Maven Wrapper (`./mvnw`)
`mvnw` (Unix) / `mvnw.cmd` (Windows) pin a specific Maven version per project. Benefits:
- Consistent builds in CI and all developer machines without requiring a pre-installed Maven.
- Reproducibility: version controlled `./mvn/wrapper/maven-wrapper.properties` sets Maven distribution.
Usage: `./mvnw clean verify` (instead of globally installed `mvn`).

### jq
`jq` is a lightweight JSON processor used to:
- Parse AWS CLI JSON outputs (extract ARNs, image digests, task details).
- Transform JSON (e.g., injecting image tag into a task definition template).
- Validate structured responses in shell scripts (CI deploy scripts, smoke tests).
Examples:
```
aws ecs describe-services --cluster product-platform --services product-service \
  | jq -r '.services[0].deployments[0].status'

cat taskdef.json | jq '.containerDefinitions[0].image'
```
Use jq whenever shell scripting needs reliable JSON field extraction instead of brittle grep/sed.

### Manual Deploy Job (GitLab CI)
A manual job (`when: manual`) appears with a play button in the pipeline UI. It:
- Prevents automatic production (or shared env) changes.
- Allows verification of image & release notes.
- Will evolve to include: health probe loops, rollback on failure, pre/post deployment hooks, and promotion logic (dev → staging → prod).

---
## 17. TODOs & Status
Legend: ✅ = done, ⏳ = in progress/planned, ❌ = blocked/decision pending, (deferred) = consciously postponed

### Completed
- ✅ ~~Step 1: Base package refactor (moved main class to `cloud.retail.platform.product`)~~
- ✅ ~~Step 1: Create core package directories (config, domain, repository, service, dto, web)~~
- ✅ ~~Step 2: Add dependencies (JPA, Validation, Flyway, Postgres, Actuator, Testcontainers, H2 test)~~
- ✅ ~~Step 3: Configuration files (application.yaml, application-local.yaml, application-prod.yaml) & removed application.properties~~
- ✅ ~~Step 4: Product entity (UUID id, sku, name, description, price, currency, status enum, audit fields) + ProductStatus enum~~
- ✅ ~~Step 5: Flyway V1 migration (product table + unique constraints + performance indexes)~~
- ✅ ~~Step 6: ProductRepository (JpaRepository with findBySku, existsBySku, search methods)~~
- ✅ ~~Step 7: ProductService implementation (interface + impl with business logic, SKU uniqueness, @Transactional, custom exceptions, temporary CommandLineRunner)~~
- ✅ ~~Step 8: DTOs & mapping extraction (ProductMapper introduced, service refactored)~~
- ✅ ~~Step 9: Validation annotations added to Create/Update DTOs + defensive mapper defaults~~
- ✅ ~~Step 10: Global exception handler (GlobalExceptionHandler with structured ErrorResponse, logging at appropriate levels, correlation ID ready)~~
- ✅ ~~Step 11: REST controller endpoints (CRUD + search)~~
- ✅ ~~Step 12: Correlation ID logging filter (MDC) + log pattern update~~
- ✅ ~~Step 13: Actuator exposure (health/info/metrics locally; prod exposes health only) + build-info~~
- ✅ ~~Step 14: Multi-stage Dockerfile (builder uses Maven Wrapper; runtime non-root JRE; OCI labels)~~
- ✅ ~~Step 15: docker-compose local stack (.env overrides supported; Postgres 16-alpine with healthcheck; shared network; app on port 8081)~~

### Deferred / Optional (Not Required Yet)
- (deferred) Exception package (created as part of Step 7 with ProductNotFoundException and DuplicateSkuException)
- (deferred) Util package (create only if a genuine cross-cutting helper emerges)

### Technical Debt / Future Improvements
- ⚠️ **Migration timestamp compatibility**: V1 migration currently uses `TIMESTAMP` instead of `TIMESTAMPTZ` for H2 test compatibility. Once Step 16 (Testcontainers integration) is complete, revisit migration to use PostgreSQL-specific `TIMESTAMPTZ` for proper timezone handling in production. H2 tests will then run against real PostgreSQL container.

### Upcoming (Open)
- ⏳ Step 16: Tests (unit + Testcontainers integration) - **Will address TIMESTAMPTZ issue here**
- ⏳ Step 18: Manual AWS CLI deployment validation (after Docker image ready)
- ⏳ Step 19: GitLab CI pipeline (.gitlab-ci.yml) with verify/docker/deploy stages
- ⏳ Step 20: ECR repository setup & CI variable config

### Common Approach We Follow (Step Workflow – Read This First if Joining Mid-Conversation)
This project follows a strict, repeatable workflow for every Step listed in Section 5. Any contributor (human or AI) re-entering later must resume using this exact pattern to avoid scope drift and unintended changes.

Summary Lifecycle per Step:
1. Step Announcement
   - Provide: Step number + title (exactly as in Section 5), purpose, why now (dependency on earlier steps), high‑level scope, list of candidate files to touch, explicit NON-goals.
   - No code changes yet.
2. Scope Approval (Gate 1)
   - Wait for explicit approval (e.g., “approve step N scope”). If not approved, refine and resend.
3. Detailed Change Plan
   - Provide ordered bullet list of concrete edits (create file X, modify class Y: add method Z, etc.). Keep atomic. Still no code.
4. Plan Approval (Gate 2)
   - Wait for explicit approval (e.g., “proceed with implementation of step N”). Only then implement.
5. Implementation
   - Apply ONLY approved changes. Add brief inline comments where clarity helps (avoid noise comments). Do not opportunistically refactor unrelated code.
6. Verification Instructions
   - Supply exact commands & checks (build, run profile, curl endpoints, DB inspection, expected logs). Mention rollback strategy if something fails.
7. User Verification & Feedback Loop
   - If user reports issues: diagnose, propose minimal fix plan, await approval, implement fix, re-issue verification steps.
   - If OK: user confirms completion.
8. Documentation Update
   - Mark the step completed here (add ✅ and strikethrough if not already) and adjust Upcoming / Deferred lists. Add any truly new follow-up as TODO (not stealth changes).
9. Advance
   - Begin next step by returning to (1).

Re-Entry Protocol (For New Session / Assistant):
- Read: Section 5 (for step definitions) + this Common Approach + the Completed/Upcoming lists.
- Identify: The highest numbered step marked completed; select the next open step from Upcoming.
- Resume: Start at Step Announcement (1) for that step.
- Never skip gates or silently modify prior steps without explicit request.

Guardrails:
- No editing phase1.md except when: (a) recording a just‑validated step, (b) updating TODOs explicitly requested, or (c) user asks for doc change.
- Any idea outside current step becomes a Deferred TODO unless explicitly pulled in.
- Step numbers must always align with Section 5; renumbering requires explicit user approval + documented rationale.
- If ambiguity arises, pause and request clarification before acting.

Failure Recovery:
- If conversation context lost: apply Re-Entry Protocol.
- If partial implementation detected (code changed but step not marked ✅): produce an audit summary (what changed vs plan), request confirmation, then either (a) finalize & mark complete or (b) rollback/adjust per user direction.

Definition of Done per Step:
- All planned edits applied.
- Build succeeds (`./mvnw clean verify`).
- Application starts (for runtime-impacting steps) with no new errors.
- Verification steps executed or clearly executable by user.
- Section 17 updated.

Terminology:
- “Scope” = high-level intention (WHAT & WHY).
- “Detailed Plan” = ordered actionable changes (HOW).
- “Implementation” = actual file edits.
- “Verification” = reproducible evidence the change works.

Example (Compressed) Flow for Step 8:
- (1) Announce Step 8 scope (mapper extraction, no controller yet).
- (2) Await approval.
- (3) Provide plan: create ProductMapper, refactor service, remove inline map method, adjust imports.
- (4) Await approval.
- (5) Implement.
- (6) Provide verification: run build, start app, confirm logs, optional manual create call later after controller added.
- (7) User confirms.
- (8) Mark step complete here.

All participants must follow this to keep the audit trail clean and predictable.
