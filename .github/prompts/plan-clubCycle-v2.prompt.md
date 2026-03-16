# Club-Cycle Project Plan

## Goal
Implement the Club-Cycle backend as a production-ready Spring Boot API with solid DevOps practices (CI/CD, Docker, deploy). Follow the existing codebase patterns (Spring Data Mongo, layered controllers/services, DTOs, validation).

## Scope (initial implementation)
- Stabilize and improve existing User CRUD API
- Add missing user update semantics, password hashing, and validation
- Add unit/integration tests for user flows
- Introduce basic security foundation (password hashing + placeholder for JWT)
- Build CI workflow to run tests and build docker image
- Ensure Docker + docker-compose can run the app with MongoDB

## Key Deliverables
1. Fix current bugs in `UserController.updateUser` and make it RESTful (use `/api/user/{id}` for update)
2. Implement password hashing on create (BCrypt) and prevent returning password in API
3. Add `UserDto` / `UserMapper` usage patterns (align with README structure; if missing, create)
4. Add service-level error handling (custom exceptions + global handler) rather than RuntimeException
5. Add unit tests for `UserServiceImpl` and integration tests for controller
6. Add GitHub Actions workflow that builds, tests, and builds docker image
7. Ensure docker-compose works (backend + mongo) and document how to run

## Next Actions
1. Review existing code paths and tests to identify immediate bugs (e.g., `List.getLast()` on `List`) and missing patterns.
2. Define required API contracts for User endpoints (create/get/all/update/delete) and align controller with them.
3. Decide on security scope for initial iteration (hash passwords + store; JWT optional but scaffolding can be added).
4. Write missing tests and configure testcontainers-based Mongo setup.

## Verification
- All tests pass (`mvn test`)
- API working locally via `docker compose up` (can create/read/update/delete users)
- CI workflow passes on GitHub (build + tests + docker build)
