# LeaveFlow

[![CI](https://github.com/nahawandmanai/leave-flow/actions/workflows/ci.yml/badge.svg)](https://github.com/nahawandmanai/leave-flow/actions/workflows/ci.yml)

A small full-stack HR application for **submitting, approving and tracking employee leave requests**.
It's an event-driven microservices project built with **Java / Spring Boot, RabbitMQ, React, StencilJS,
Docker, Kubernetes and AWS (EKS)**.

![LeaveFlow screenshot](docs/screenshot.png)

## Tech stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Web, Spring Data JPA, Bean Validation, Spring AMQP, Actuator |
| Messaging | RabbitMQ (topic exchange, durable queue, retries, dead-letter queue) |
| Frontend | React 19, TypeScript, Vite |
| Design system | StencilJS web components (`lf-status-badge`, `lf-stat-card`), used inside the React app |
| Testing | JUnit 5, Mockito, MockMvc, Stencil spec tests, Vitest + Testing Library |
| Containers | Docker (multi-stage builds), Docker Compose |
| Orchestration | Kubernetes (Kustomize base + AWS overlay, probes, resource limits, secrets) |
| Cloud | AWS: Amazon EKS, Amazon ECR, Network Load Balancer, GitHub OIDC → IAM role |
| CI/CD | GitHub Actions (build, tests, manifest validation, Docker build, manual EKS deployment) |

## Architecture

```mermaid
flowchart LR
    UI["React app<br/>+ StencilJS components"] -->|REST /api/leaves| LS["leave-service<br/>Spring Boot + JPA"]
    UI -->|REST /api/notifications| NS["notification-service<br/>Spring Boot"]
    LS -->|"leave.submitted / leave.decided"| EX(("RabbitMQ<br/>topic exchange<br/>leave.events"))
    EX -->|"binding leave.#"| Q[["queue<br/>notification.leave-events"]]
    Q --> NS
    Q -.->|after 3 failed attempts| DLQ[["dead-letter queue"]]
```

1. An employee submits a leave request in the React app.
2. **leave-service** validates and stores it, then publishes a `LeaveEvent` to the `leave.events` topic exchange
   (`leave.submitted`, or `leave.decided` after a manager approves or rejects it).
3. **notification-service** consumes the events from its own queue and turns them into readable notifications,
   which the UI shows in the *Notifications* panel.
4. A message that still fails after 3 attempts goes to a **dead-letter queue**, so it isn't lost or retried forever.

The two services don't share code: each owns its own `LeaveEvent` class, and the JSON message is the only contract
between them.

## Run it locally (Docker Compose)

Requirements: Docker.

```bash
docker compose up --build
```

- App: http://localhost:3000
- RabbitMQ management console: http://localhost:15672 (user `leaveflow`, password `leaveflow`)

### Development mode

```bash
docker compose up rabbitmq                                         # broker only
cd backend/leave-service && mvn spring-boot:run                    # http://localhost:8080
cd backend/notification-service && mvn spring-boot:run             # http://localhost:8081
cd ui-components && npm install && npm run build                   # build the web components
cd web && npm install && npm run dev                               # http://localhost:5173
```

## Run it on Kubernetes (local cluster)

With [kind](https://kind.sigs.k8s.io/) (or minikube):

```bash
kind create cluster --name leave-flow

docker build -t leave-flow/leave-service:latest backend/leave-service
docker build -t leave-flow/notification-service:latest backend/notification-service
docker build -t leave-flow/web:latest -f web/Dockerfile .
kind load docker-image leave-flow/leave-service:latest leave-flow/notification-service:latest leave-flow/web:latest --name leave-flow

kubectl apply -k k8s/base
kubectl -n leave-flow get pods
kubectl -n leave-flow port-forward service/web 3000:80   # then open http://localhost:3000
```

The manifests include readiness and liveness probes (Spring Boot Actuator), resource requests and limits,
and the RabbitMQ credentials in a Kubernetes Secret.

## Deploy it on AWS (Amazon EKS)

See **[infra/aws/README.md](infra/aws/README.md)**. It covers creating the ECR registries and an EKS cluster
with `eksctl`, deploying with the `k8s/overlays/aws` overlay (images from ECR, public Network Load Balancer),
the `Deploy to AWS (EKS)` GitHub Actions workflow (GitHub OIDC, no stored AWS keys), and cleanup.

## Tests

```bash
cd backend/leave-service && mvn test          # domain rules, service (Mockito), REST API (MockMvc)
cd backend/notification-service && mvn test   # message formatting, listener, in-memory store
cd ui-components && npm test                  # Stencil spec tests
cd web && npm test                            # Vitest + Testing Library
```

GitHub Actions runs all of these on every push, validates the Kubernetes manifests and builds the Docker images.

## Project structure

```
backend/
  leave-service/          REST API, JPA entity with business rules, RabbitMQ publisher
  notification-service/   RabbitMQ consumer (retries + dead-letter queue), notifications API
ui-components/            StencilJS web component library
web/                      React + TypeScript app (Vite), served by nginx in production
k8s/base/                 Kubernetes manifests (Kustomize)
k8s/overlays/aws/         EKS overlay: ECR images, AWS load balancer
infra/aws/                eksctl cluster config, ECR setup script, AWS guide
.github/workflows/        CI and AWS deployment
```

## Design choices

- **Business rules live in the entity:** only a `PENDING` request can be approved or rejected
  (`LeaveRequest.approve()` / `reject()`), and the API answers `409 Conflict` otherwise.
- **The broker is hidden behind an interface** (`LeaveEventPublisher`), so the service logic is unit tested
  with Mockito and no running RabbitMQ.
- **Topic exchange:** other services (payroll, calendar…) could subscribe to `leave.*` events later
  without changing leave-service.
- **Web components for the design system:** the StencilJS components are framework-agnostic, so the same
  badge and card could be used from Angular or plain HTML.

## Possible next steps

- Authentication with Spring Security and OAuth 2.0 / OpenID Connect (Keycloak or Amazon Cognito)
- PostgreSQL (Amazon RDS) instead of the in-memory H2 database
- Transactional outbox, so the database write and the published event can never get out of sync
- Amazon MQ for RabbitMQ instead of the in-cluster broker

## Author

**Nahawand Manai**, Full Stack Java Developer · [GitHub](https://github.com/nahawandmanai) · [LinkedIn](https://www.linkedin.com/in/nahawand-manai-63ba17186/)
