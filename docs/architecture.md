# DDO+ Backend – Architecture

## Package structure

- **com.example.ddoplus** – Root package
  - **config** – Global config (CORS, JPA, Security, Swagger, WebMvc)
  - **security** – JWT, principal, password encoding
  - **common** – Shared DTOs, exceptions, utilities
  - **auth** – Login, tokens, protected endpoints
  - **user** – User and role entities/repositories
  - **project** – Projects, sub-projects, project resources
  - **employee** – Employees
  - **customer** – Customers
  - **master** – Business units, currency, payment terms, project roles
  - **allocation** – Resource allocation requests
  - **scheduler** – Scheduled jobs

## Design

- Feature-based packages with flat structure: controller, service, repository, entity, dto, mapper (where used).
- Centralized security and exception handling.
- No business logic or API contracts were changed in this refactor.
