## Plan: Inventory and Roadmap for Club-Cycle

TL;DR – The repository currently contains a minimal user management module (CRUD via a single REST controller, service, repository, model, and DTOs) with basic validation. Everything else is placeholder text in the documentation. The next phases of work follow the README roadmap: add comprehensive tests, security (authentication/authorization/password hashing), environment profiles, additional domain modules (roles, events, memberships), and supporting features (email, audit, CI/CD). This plan lays out what exists, what remains, and a step-by-step implementation path.

**Steps**
1. **Audit existing code (already done)**
   - Confirmed only `UserController`, `UserService`, `UserRepository`, `UserModel`, and corresponding DTOs exist; other packages are empty or unpopulated.
   - No security configuration or domain modules beyond user.

2. **Phase 1: Stabilize and test current user module**
   - Write unit tests for `UserServiceImpl` (verify create, update, delete, exists checks, exceptions).
   - Add repository tests using `@DataMongoTest` with Testcontainers (read in `TestcontainersConfiguration.java`).
   - Add controller integration tests with MockMvc or WebTestClient.
   - Document tests under `docs/step06-tdd.md` if not already.

3. **Phase 2: Implement security & infrastructure**
   - Create `config/SecurityConfig.java` and related classes for JWT issuance/validation, password hashing (BCryptPasswordEncoder), CORS, and rate limiting.
   - Add authentication endpoints (`/api/auth/login`, `/api/auth/register`, `/api/auth/refresh`), DTOs, and service logic.
   - Update `UserModel` to store hashed password and refresh token; remove plaintext handling from controller.
   - Ensure `application.properties`/`application.yml` support for JWT secret and expirations.
   - Write security tests and verify user endpoints require authentication as appropriate.
   - Update documentation `docs/step07-security.md`.

4. **Phase 3: Environment configuration**
   - Replace `application.properties` with `application.yml` and add `application-{dev,test,prod}.yml` profiles.
   - Set up `.env` parsing or Spring Cloud Config as per roadmap; ensure sensitive values are externalized.
   - Update `Dockerfile` and `compose.yaml` to rely on environment variables.
   - Populate `docs/step08-env-config.md` with guidance.

5. **Phase 4: Domain expansion**
   - Create new packages and classes for `Role`, `Event`, and `Membership` (model, DTOs, repositories, services, controllers, mappers).  Use `User` module as template.
   - Implement relationship modelling (e.g., Event has organizer User, Membership links User to Event or Club).  Decide on using embedded documents or references given MongoDB.
   - Add RBAC: restrict certain endpoints based on user roles (admin/member), integrate with security config.
   - Update Swagger documentation accordingly.

6. **Phase 5: Ancillary features**
   - Email/notification service (create util or service with SMTP/third-party integration; tests with GreenMail or Mockito).
   - Audit logging (Spring AOP or filter to track changes, store in separate collection).
   - Implement token refresh and session management if not done earlier.

7. **Phase 6: Deployment & CI/CD**
   - Ensure `docs/step09-vps-deployment.md` is current and perform a trial deployment to a VPS.
   - Create GitHub Actions workflow per `docs/step10-github-actions.md` with build, test, containerize, deploy.
   - Add pre-deploy test validation step documented in `docs/step11-ci-test-check.md`.

8. **Verification**
   - Manual sanity checks and e2e tests for each new module.
   - Run `mvn test` to ensure coverage targets are met; use `mvnw sonar:sonar` or Qodana for static analysis.
   - Ensure container build works via `docker build` and `docker-compose up`.
   - Perform security scans and review Swagger UI at `/docs`.

**Relevant files**
- `src/main/java/com/example/Club_Cycle/controller/UserController.java` – existing endpoints, serve as template.
- `src/main/java/com/example/Club_Cycle/service/impl/UserServiceImpl.java` – business logic.
- Configuration will expand under `src/main/java/com/example/Club_Cycle/config/` (new files).
- Test folders under `test/java/com/example/Club_Cycle/` for unit/integration tests.
- `README.md` – roadmap and guidelines.
- `docs/` – create or update step documents.

**Decisions**
- Password hashing vs plaintext: transition immediately to BCrypt to match documentation.
- Data modelling for new domains must suit MongoDB; lean towards references to avoid deep nesting.
- Authorization: use JWT roles and method security (`@PreAuthorize`) rather than custom if possible.

**Further Considerations**
1. Clarify whether the application will eventually support relational DB (JPA) or remain Mongo-only; affects repository abstraction.
2. Determine expected API versioning strategy and path design for extensibility.
3. Decide on rate-limiting library (Bucket4j, Spring RateLimiter) early in security work.

---

Please review this plan and let me know if any priorities should shift or if you'd like to start with a particular phase.
