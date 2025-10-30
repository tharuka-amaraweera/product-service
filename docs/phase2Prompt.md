# Prompt for ChatGPT: Generate Phase 2 – Security & API Gateway Plan

You are a senior solution architect and DevSecOps engineer. Based on the project context below, produce a new document named "phase2.md" inside docs/ that mirrors the rigor, structure, tone, and gating workflow used in docs/phase1.md, but focused on Phase 2 – Security & API Gateway. Your output must be a single Markdown file ready to commit.

Context you must use
- This is a cloud-native microservices learning project in Java 21 + Spring Boot 3.x. The overall multi-phase roadmap and goals are captured in docs/requirement-explanation.md. Phase 2’s purpose is to add security (JWT/OAuth2) and an API Gateway, before expanding services in later phases.
- The Phase 1 plan (docs/phase1.md) is authoritative for structure and style: sections, checklists, step-by-step planning, verification instructions, and the strict “Common Approach We Follow” workflow with gates. Use it as the template for organization, but adapt the content to Phase 2 topics.
- Current state: ProductService is in place (CRUD, Postgres, Flyway, Actuator, Docker, basic logging). No security/gateway yet. GitLab is the CI/CD target. AWS is the deployment target (ECR + ECS initially; API Gateway vs Spring Cloud Gateway to be addressed in Phase 2).

Your objectives
- Produce an end-to-end plan for Phase 2 that can be executed incrementally (with gates) while continuing Phase 1 work. Emphasize hands-on learning of AWS concepts prior to full pipeline automation.
- this should be independent from phase 1 but maintain the same style and structure. (a separate microservice should be created for authentication and authorization)
- Define a minimal-yet-complete security slice: an Authentication service that issues and refreshes JWTs, RBAC enforcement in ProductService, and an API Gateway that validates tokens and routes traffic.
- Provide two gateway deployment options with pros/cons, decision criteria, and a recommended path for initial learning:
  - Option A: Spring Cloud Gateway deployed on ECS Fargate
  - Option B: AWS API Gateway (with Lambda authorizer or JWT authorizer; consider Cognito or custom JWKS)
- Include local dev flow via Docker Compose and a path to AWS (manual first, then CI/CD integration) in a safe, incremental manner.
- Local-first ordering rule: The plan MUST fully implement and verify local functionality (AuthService + Gateway + ProductService integration, tests, docker-compose) before introducing any AWS/Cloud or CI/CD work. Place all cloud-related steps and details in the latter part of the plan.

Required sections and content (mirror phase1.md)
- Ordering requirement: Organize sections and steps so local development, testing, and verification appear first. AWS/Cloud and CI/CD topics must be in later sections.
1. Scope & Success Criteria
   - Define what is in-scope for Phase 2 and what is explicitly out-of-scope (defer extras to later phases).
   - Success criteria covering local dev, basic security flows (login, refresh, authorized access to ProductService), and minimal AWS validation (later section).
2. Architecture (Phase 2 Slice)
   - Text diagram similar to Phase 1, showing: Client → Gateway → ProductService; AuthService for token issuance; validation path; RBAC boundaries.
   - Describe token flow, where validation happens, and trust boundaries.
3. Local Environment Prerequisites
   - Add security/gateway-specific tools (e.g., OpenSSL for keypair generation if needed).
   - Ensure MongoDB is available locally (Docker Compose service preferred) for AuthService persistence.
4. Technology Stack (Phase 2 Only)
   - Spring Security 6, JWT support, OAuth2 Client (for Google sign-in), BCrypt password encoder.
   - Either Spring Authorization Server or a minimal custom AuthService issuing HS256/RS256 JWTs (justify your choice for learning goals).
   - Persistence for users/roles/consents (MongoDB via Spring Data MongoDB; no migrations).
   - Gateway: Spring Cloud Gateway 4.x or AWS API Gateway.
   - Test: JUnit5, Mockito, Testcontainers (MongoDB) or embedded Mongo for unit tests. Optionally WireMock for OAuth2 flows.
5. Step-by-Step Plan
   - Split into two parts to respect the local-first rule:
     - Part A: Local Implementation (must be completed and verified first)
     - Part B: Cloud/AWS & CI/CD (latter part only after Part A passes gates)
   - Provide a numbered sequence of steps, each with Goal / Actions / Notes, following the Phase 1 style. Include at least these themes:
     - Package/module structure for AuthService and Gateway (monorepo module(s) vs separate repo — pick and justify, but keep ProductService unchanged except security integration).
     - Dependencies for AuthService, Gateway, ProductService updates.
     - Configuration (application.yaml profiles), secrets strategy, and key management (HS256 vs RS256; include JWKS if RS256/EC).
     - Domain model (no migrations): users, roles, authorities, credentials (BCrypt), refresh tokens. Define MongoDB indexes via annotations (@Indexed) and enable auto-index creation in dev only.
     - Repository/service/controller for auth endpoints: /api/auth/login, /api/auth/refresh, optional /api/auth/register (internal only), /api/auth/keys or /.well-known/jwks.json when using asymmetric keys.
     - JWT creation/validation, claims (sub, roles, exp, iat), token TTLs, refresh strategy, and clock skew.
     - ProductService security config: JWT filter, method/endpoint RBAC, error handling for 401/403.
     - Gateway setup: routes, filters (strip/add headers), JWT validation (if done at gateway), mapping correlation IDs.
     - Logging & correlation with security context (principal, roles); avoid logging secrets.
     - Actuator exposure and health readiness (gateway, auth, product-service) with secure defaults.
     - Dockerfiles for new services; docker-compose additions for local stack with environment variables (include a MongoDB service for AuthService).
     - Tests: unit tests (password encoding, token issues), integration tests (login → call ProductService via gateway), and negative cases (invalid token, expired, wrong role). Use Testcontainers MongoDB for integration tests.
     - Manual AWS validation plan (pre-CI): pushing images to ECR; running AuthService and Gateway on ECS with env vars from SSM/Secrets Manager; calling health + secured endpoints. For data, either connect to a managed MongoDB Atlas instance or a temporary developer MongoDB accessible to ECS.
     - CI/CD updates: build, test, image build/push for new services; manual deploy job to update ECS tasks (as in Phase 1 style).
6. Endpoint Contract (Initial)
   - Define REST endpoints for AuthService; outline Gateway public paths; document expected responses and error codes. Include example JWT payload and headers.
7. Data Model (MongoDB)
   - Collections: users, roles (or role names embedded in user), refresh_tokens (or embedded in user document).
   - Suggested fields: users { _id, username/email (unique), passwordHash (BCrypt), roles[], createdAt, updatedAt }; refresh_tokens { _id, userId, token, expiresAt }.
   - Indexes: unique index on username/email; TTL index on refresh_tokens.expiresAt if using a separate collection.
   - No migration tooling. Rely on Spring Data MongoDB schema flexibility and index annotations. Auto-create indexes only in dev.
8. Error Handling & Response Format
   - Standardized error payload consistent with Phase 1, extended with auth-specific errors (invalid credentials, token expired, token invalid, insufficient scope).
9. Logging & Correlation
   - Correlation ID propagation through gateway and downstream; MDC fields for user, roles. Redaction policy for sensitive data.
10. Docker & Container Strategy
   - Multi-stage builds; non-root users; health checks; configs via env vars.
11. CI/CD Initial Pipeline Outline (GitLab)
   - New jobs for AuthService and Gateway; caching, tags; rules for branches; image tagging strategy consistent with Phase 1.
12. AWS Deployment Targets (Phase 2 Depth)
   - ECS Fargate tasks for AuthService and Gateway; CloudWatch logs; roles/permissions (execution vs task role); parameters/secrets wiring.
   - If choosing AWS API Gateway path, detail authorizer setup (JWT authorizer with JWKS or Lambda authorizer), stage deployment, mapping to ECS service behind ALB; or justify starting with Spring Cloud Gateway first for local parity.
   - For MongoDB in AWS: connect to MongoDB Atlas (recommended for simplicity) or a reachable dev MongoDB; store connection URI in Secrets Manager.
13. Versioning & Tagging
   - Describe tagging of releases and images, plus OCI labels.
14. Verification Checklist
   - Local-first verification: curl or HTTP client flows for login → get token → call gateway → reach ProductService; include failure cases to validate RBAC.
   - Cloud verification (at the end): minimal smoke tests against ECS/API Gateway once deployed.
15. Future (Out-of-Scope for Phase 2)
   - Defer advanced topics (multi-tenant, fine-grained scopes, PKCE, device flow, federated identity mapping, refresh token rotation, Key Management Service integration, etc.).
16. Explanations & Rationale
   - Provide trade-offs for key decisions (Spring Authorization Server vs custom; HS256 vs RS256; Gateway choice; storing refresh tokens; sessionlessness; MongoDB vs relational for AuthService).
17. TODOs & Status
   - Adopt the exact checklist style from Phase 1, with ✅/⏳/❌ legends and the “Common Approach We Follow” workflow and gates. Include the Re-Entry Protocol block adapted for Phase 2.

Constraints and guidelines you must follow
- Use Spring Boot 3.x, Java 21, constructor injection, records for DTOs, YAML configs.
- Secure defaults: deny-by-default, limit exposed Actuator endpoints in prod.
- Passwords hashed with BCrypt; secrets in AWS Secrets Manager; non-secrets in SSM Parameter Store.
- Use Spring Data MongoDB for persistence; no migration tool. Enable auto-index creation only in dev.
- Tests with JUnit5, Mockito, Testcontainers (MongoDB where integration is needed).
- Keep the writing concise but precise; favor checklists and bullet points. Include ASCII diagrams where helpful.
- Only include code snippets where essential to clarify structure; do not dump full classes.
- Ordering constraint: Do not introduce AWS/Cloud or CI/CD steps until after local development and tests are complete. Place all cloud content in the latter part of the plan and clearly label it as Part B.

Output format
- A single Markdown file named phase2.md with the sections above, written in the same tone and structure as docs/phase1.md.
- Clearly separate Local Implementation (Part A) from Cloud/AWS & CI/CD (Part B). Ensure Part B appears after all local sections.
- Include a brief "Re-Entry Protocol (For New Session / Assistant)" tailored to Phase 2, maintaining gate discipline.
- Provide a short “Learning AWS First” subsection in the plan that sequences hands-on tasks: IAM roles, ECR push, ECS task/service basics, API Gateway or Gateway-on-ECS deployment, Secrets Manager + SSM wiring, CloudWatch logs, and JWT authorizer/JWKS — this subsection belongs in Part B.

If ambiguities arise
- Prefer sensible defaults aligned with learning value, and clearly state assumptions. Only ask questions if absolutely necessary; otherwise proceed and document chosen assumptions.
