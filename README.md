# LearnHub — Microservices E-Learning Platform

A full-stack learning project built to practice Angular + Spring Boot microservices,
and used as the hands-on base for DevOps practice (Docker, Ansible, Terraform, Kubernetes, CI/CD).

## Architecture

```
                    ┌─────────────────┐
                    │  Angular Client  │  (to be built next)
                    └────────┬────────┘
                             │  (talks ONLY to the Gateway)
                    ┌────────▼────────┐
                    │   API Gateway    │  :8080
                    │ (Spring Cloud    │
                    │    Gateway)      │
                    └────────┬────────┘
                             │ routes by path, resolves service
                             │ location via Eureka lookup
              ┌──────────────┼──────────────┐
              │              │              │
       ┌──────▼─────┐ ┌──────▼──────┐ ┌─────▼──────────┐
       │User Service│ │Course Service│ │Enrollment       │
       │  :8081     │ │   :8082      │ │Service  :8083   │
       └──────┬─────┘ └──────┬──────┘ └─────┬───────────┘
              │              │              │
              └──────────────┼──────────────┘
                              │  all register themselves here
                    ┌─────────▼─────────┐
                    │  Discovery Server  │  :8761 (Eureka)
                    │  (dashboard UI)    │
                    └────────────────────┘
```

- **Discovery Server** (`:8761`) — Eureka registry. Every service registers on startup;
  others look each other up by name instead of hardcoded host:port. Dashboard at
  http://localhost:8761 shows all registered instances — genuinely useful for debugging
  "why can't service A reach service B" during your DevOps practice too.
- **API Gateway** (`:8080`) — single entry point for the Angular frontend. Routes
  `/api/users/**` → User Service, `/api/courses/**` → Course Service,
  `/api/enrollments/**` → Enrollment Service, resolving each target via Eureka.
- **User Service** (`:8081`) — registration, login (JWT issuer), profile, roles
- **Course Service** (`:8082`) — courses, lessons (YouTube integration), quiz questions
- **Enrollment Service** (`:8083`) — enrollments, lesson progress, quiz attempts, PDF certificates
  - Calls Course Service (by Eureka name, load-balanced RestTemplate) to validate courses & fetch quiz answers
  - Calls User Service (same way) to fetch student name for certificates

No cross-service foreign keys — each service only stores IDs from other services and
fetches details via REST when needed. This is the core microservices pattern.

**Why this matters for your Kubernetes learning later:** Eureka + Gateway solve service
discovery and routing in plain Spring Boot / VM-based deployments. Once you move to K8s,
you'll see that K8s Services + DNS handle discovery natively, and Ingress handles routing
— so you'll be reimplementing these same two problems using Kubernetes-native tools instead.
Doing it the Spring Cloud way first makes that transition click much faster.

## Running locally (office laptop — H2, zero install)

Each service defaults to the `office` Spring profile (H2 file-based DB, no installation needed).

**Startup order matters** — Discovery Server must be up first, everything else registers
with it on boot. Gateway can start anytime after (it'll retry lookups), but starting it
last avoids confusing "service unavailable" errors while others are still booting.
Frontend last of all, once the Gateway is reachable.

```bash
# Terminal 1 - MUST start first
cd discovery-server
mvn spring-boot:run

# Terminal 2, 3, 4 - any order, after discovery-server is up
cd user-service
mvn spring-boot:run

cd course-service
mvn spring-boot:run

cd enrollment-service
mvn spring-boot:run

# Terminal 5 - start after the above are up
cd api-gateway
mvn spring-boot:run

# Terminal 6 - Angular frontend (see frontend/README.md)
cd frontend
npm install
ng serve
```

Services will be available at:
- Discovery Server (Eureka dashboard): http://localhost:8761
- API Gateway (single entry point for frontend): http://localhost:8080
- User Service: http://localhost:8081
- Course Service: http://localhost:8082
- Enrollment Service: http://localhost:8083
- Angular Frontend: http://localhost:4200

Once everything is registered, you can call APIs either directly on each service's port
(as in the Postman collection below) **or** through the gateway on :8080 — the Angular
app always uses the gateway. Check http://localhost:8761 to confirm all 3 services +
gateway show up as "UP".

H2 console (per service): `http://localhost:<port>/h2-console`
JDBC URL: `jdbc:h2:file:./data/learnhub-<service>`

## Running on personal laptop (PostgreSQL via Docker)

```bash
docker run --name learnhub-postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:16-alpine

# create the 3 databases
docker exec -it learnhub-postgres psql -U postgres -c "CREATE DATABASE learnhub_user;"
docker exec -it learnhub-postgres psql -U postgres -c "CREATE DATABASE learnhub_course;"
docker exec -it learnhub-postgres psql -U postgres -c "CREATE DATABASE learnhub_enrollment;"
```

Then run each service with the `personal` profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=personal
```

## Free external APIs used

- **YouTube Data API v3** (Course Service) — fetches video duration when instructor adds a lesson.
  Get a free key: https://console.cloud.google.com/apis/credentials (enable "YouTube Data API v3").
  Set it in `course-service/src/main/resources/application.properties` → `youtube.api.key`
  Free tier: 10,000 units/day, more than enough for a learning project.

## Testing the APIs (Postman)

A ready-to-import Postman collection is included: `LearnHub.postman_collection.json`

Quick test flow:
1. `POST /api/users/register` (role: INSTRUCTOR) on User Service
2. `POST /api/users/login` → copy the JWT token
3. `POST /api/courses` on Course Service (with `Authorization: Bearer <token>`)
4. `POST /api/courses/{id}/lessons` — paste a YouTube URL
5. Register a second user (role: STUDENT), login, get a token
6. `POST /api/enrollments` on Enrollment Service with the course id
7. `PUT /api/enrollments/{id}/lessons/{lessonId}/complete`
8. `POST /api/enrollments/{id}/quiz/submit`
9. `GET /api/enrollments/{id}/certificate` → downloads PDF

## Next steps (in order)

1. ✅ Backend services scaffolded (you are here)
2. ✅ Discovery Server (Eureka) + API Gateway added
3. ✅ Angular frontend scaffolded (Angular Material, standalone components)
4. Run everything end-to-end, fix inevitable first-run bugs (great debugging practice)
4. **DevOps phase begins:**
   - Dockerize each service (Dockerfile per service)
   - docker-compose for local multi-container orchestration (see `docker-compose.yml`)
   - Ansible playbooks to provision a VM / server
   - Terraform to provision cloud infra (or local VMs)
   - Kubernetes: Deployments, Services, ConfigMaps, Secrets, Ingress, PVCs for DB
   - CI/CD pipeline (Jenkins or GitHub Actions) to build/test/deploy on each push

## Notes

- `jwt.secret` **must be identical** across all 3 services' `application.properties` —
  User Service issues the token, the other two only validate it.
- This project was NOT compiled/tested in the sandbox that generated it (no internet
  access to Maven Central there). Run `mvn clean install` yourself to catch and fix
  any typos before diving in — treat that as your first real debugging exercise.
