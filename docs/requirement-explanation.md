# Cloud-Native Retail Platform (Mini E-Commerce)

(Original requirements document relocated from repository root to `docs/` for consistency.)

## Overview
This project is a **cloud-native microservices system** implemented in **Java + Spring Boot**.  
It evolves incrementally to cover multiple **architectural concepts, DevOps practices, and cloud deployments**.

The goal is not to build a production-ready e-commerce platform, but to **learn specific tools and patterns** through hands-on implementation.

The system includes:
- **Users** (internal staff and external customers → security scenarios)
- **Products, Prices, Stock** (data persistence with RDBMS + NoSQL)
- **Orders** (event-driven, async communication)
- **Notifications** (real-time communication)
- **Analytics** (data lake, reporting, GDPR)

Microservices will be:
- **Containerized** (Docker, Docker Compose)
- **Deployed on AWS** (ECS → EKS)
- **Secured** (Spring Security, JWT, OAuth2, API Gateway)
- **Observable** (logs, metrics, traces, dashboards)
- **Automated** (CI/CD, Infra-as-Code)

---
## Functional Requirements

### Phase 1 – Bootstrap & DevOps Foundations
**Objectives**
- Learn DevOps basics, containerization, CI/CD, AWS deployment.
- Set up a minimal service (`ProductService`) and deploy it end-to-end.

**Deliverables**
- **Spring Boot ProductService**
    - Minimal CRUD (REST endpoints).
    - Connected to Postgres (AWS RDS).
    - Schema migrations via Flyway.
    - Use Spring Data JPA.

- **DevOps / Cloud**
    - Dockerfile (multi-stage, slim image).
    - Docker Compose (local Postgres + app).
    - GitHub Actions pipeline: build → test → SonarQube scan → push Docker image to AWS ECR → deploy to ECS Fargate.
    - Use IAM roles, Secrets Manager, and Parameter Store for DB credentials.
    - Logging: send to CloudWatch.

✅ Dependency for later phases: You now have a working “hello-world microservice” deployed with AWS best practices.

---
### Phase 2 – Security & API Gateway
**Objectives**
- Learn Spring Security basics.
- Implement auth service (can be used standalone or as library).
- Introduce API Gateway pattern.

**Deliverables**
- **AuthService**
    - Expose endpoints for login/refresh.
    - Issue JWT tokens (with roles: internal vs external).
    - Use BCrypt password encoding.
    - Store users in DB (internal staff) + integrate with external IdP (Google OAuth2).

- **Gateway**
    - Deploy Spring Cloud Gateway (or AWS API Gateway).
    - Configure JWT validation in gateway.
    - Internal services require a valid token → apply RBAC.

- **Best practices**
    - Principle of least privilege in IAM and app roles.
    - External users (OAuth2 + stronger session/refresh tokens).
    - Internal users (simpler DB-backed login).

✅ Dependency for later phases: All services now run behind a secured gateway.

---
### Phase 3 – Expand Services & Data Layer Variety
**Objectives**
- Learn relational vs NoSQL tradeoffs.
- Use multiple persistence types for different scenarios.

**Deliverables**
- **PriceService** → relational DB (Postgres).
- **StockService** → Cassandra (wide-column store).
- **SearchService** → Elasticsearch (product search).
- **Cache** → Redis (caching product catalog).

- **Data migration practice**
    - Load seed data with Spring Batch.
    - Test query performance → optimize with indexes, caching.

✅ Dependency for later phases: You now handle multiple DB paradigms, with caching + batch.

---
### Phase 4 – API Design & Real-Time Communication
**Objectives**
- Add GraphQL and real-time channels.
- Document APIs.

**Deliverables**
- **GraphQL**
    - Add GraphQL endpoint in ProductService.
    - Queries: get product by id, list products with filters.
    - Mutations: update stock, change price.

- **Real-time**
    - WebSockets (notify stock change).
    - Server-Sent Events (order tracking).
    - Webhooks (external system callbacks).

- **Documentation**
    - Springdoc OpenAPI/Swagger for REST.
    - GraphQL Playground / Voyager for GraphQL.

---
### Phase 5 – Scalability & Messaging
**Objectives**
- Introduce async, event-driven communication.

**Deliverables**
- Add Kafka for messaging between services.
    - Example: OrderService publishes `OrderPlaced`.
    - StockService subscribes and decrements stock.
    - NotificationService subscribes and pushes WebSocket update.
- Demonstrate horizontal scaling by running multiple service instances.
- Make services stateless (sessions handled via Redis/JWT).

---
### Phase 6 – Monitoring & Observability
**Objectives**
- Add full observability stack.

**Deliverables**
- Spring Boot Actuator + Micrometer.
- Prometheus + Grafana dashboards.
- ELK (Elasticsearch + Logstash + Kibana).
- OpenTelemetry + Jaeger tracing.
- Health checks integrated with Kubernetes.

---
### Phase 7 – Advanced DevOps & Cloud Practices
**Objectives**
- Learn advanced deployment strategies, Kubernetes, IaC.

**Deliverables**
- Kubernetes manifests (Deployments, Services, Ingress).
- Helm charts for packaging.
- CI/CD updates: deploy to EKS instead of ECS.
- Apply blue-green deployment and canary releases.
- Use CloudFormation/Terraform for infra (VPC, RDS, EKS, ALB).

---
### Phase 8 – Testing & Quality Assurance
**Objectives**
- Add testing layers and quality gates.

**Deliverables**
- Unit tests (JUnit5, Mockito).
- Integration tests (Testcontainers for Postgres/Kafka).
- Performance tests (JMeter/Gatling).
- Static analysis with SonarQube.
- All tests integrated in GitHub Actions CI/CD.

---
### Phase 9 – Advanced Topics
- **Concurrency in Java** → async order processor with `CompletableFuture` + Virtual Threads.
- **Data analytics** → export events to a mock data lake (S3 + Athena queries).
- **GDPR/Compliance** → implement “delete my data” endpoint.
- **Housekeeping** → DB archiving jobs (Spring Scheduler, Quartz).

---
## Non-Functional Requirements
- **Scalability:** Horizontal scaling behind load balancers.
- **Security:** JWT/OAuth2, least privilege IAM, encryption in transit/at rest.
- **Observability:** Logs, metrics, traces centralized and queryable.
- **Automation:** CI/CD pipelines for builds, tests, deployments.
- **Portability:** Must run locally (Docker Compose) and on AWS (ECS/EKS).

---
## Incremental Development Plan
**Order & Dependencies**
1. Phase 1 – DevOps/bootstrap loop.
2. Phase 2 – Security (must wrap future services).
3. Phase 3 – Multi-DB before GraphQL/real-time.
4. Phase 4 – API design + real-time.
5. Phase 5 – Messaging + scaling.
6. Phase 6 – Observability.
7. Phase 7 – Kubernetes + IaC.
8. Phase 8 – Testing/QA.
9. Phase 9 – Advanced exploration.

---
## Guidelines for Copilot
- Use **Spring Boot 3.x** + **Java 21**.
- Constructor injection preferred.
- Use **records** for DTOs.
- REST → plural nouns, proper HTTP codes.
- Secure with **Spring Security**.
- Configs:
    - YAML over properties.
    - Multi-stage Docker builds with slim JDK.
    - Declarative GitHub Actions workflows.
- Tests:
    - JUnit5, Mockito, Testcontainers.

---
## Expected Deliverables per Phase
- Source code for each service (separate modules/repos).
- Dockerfiles + Docker Compose.
- GitHub Actions workflows.
- AWS deployment configs (ECS/EKS, Terraform/CloudFormation).
- Monitoring dashboards.
- Test reports.

---

