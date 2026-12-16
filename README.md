# SkillSwap — Learn. Teach. Exchange.
Student-to-student skill exchange for **Jain College of Engineering, Belagavi** (configurable).
Java 21 + Spring Boot + Spring Security + JPA + PostgreSQL + Flyway | React + TypeScript + Three.js / React Three Fiber | Maven.

## Run locally
Prereqs: Java 21, Maven, Node 20+, PostgreSQL 15+.
```sql
CREATE DATABASE skillswap; CREATE USER skillswap WITH PASSWORD 'skillswap_dev_only';
GRANT ALL PRIVILEGES ON DATABASE skillswap TO skillswap;
```
Backend:
```bash
cd backend
SEED_DEV_ACCOUNTS=true mvn spring-boot:run   # dev only seeding
```
Frontend:
```bash
cd frontend && npm install && npm run dev   # http://localhost:5173
```
Dev demo accounts (only with SEED_DEV_ACCOUNTS=true, never in production):
student1@skillswap.dev / Student@123 · student2@skillswap.dev / Student@123 ·
verifier@skillswap.dev / Verifier@123 · admin@skillswap.dev / Admin@123

## Tests
```bash
cd backend && mvn test        # integration flow test (H2 test profile)
cd frontend && npm run build  # type-check + production build
```

## Configuration (env vars)
DB_URL, DB_USER, DB_PASSWORD, JWT_SECRET (set a real secret in production),
COLLEGE_NAME, CREDIT_REWARD (placeholder default 10 — undecided),
MAIL_MODE=dev-log (tokens logged/returned for local testing only; configure a real
provider before production — email is NOT actually sent in dev-log mode),
ADMIN_EMAIL + ADMIN_PASSWORD (secure first-admin bootstrap),
SEED_DEV_ACCOUNTS (dev only).

## Architecture
backend: controller → service (CoreService: credits ledger, tokens, notifications, audit)
→ Spring Data JPA repositories → PostgreSQL. DTO records in, view maps out; entities never serialized.
Frontend talks only to /api (Vite proxy in dev). 3D home: 7 floating glass windows
(Three.js/R3F), hover raises, click previews, click again opens, Back returns.
Messaging unlocks only after swap acceptance; no admin endpoint can read private messages.
Credit wallet is an append-only ledger (credit_transactions) with unique reference+type,
optimistic locking on wallet, server-side prices, two-participant session completion.

## Known limitations / undecided (do not present as final)
- Production email provider not configured (dev-log mode only).
- Credit reward value, dispute flow, ID-inspection procedure: placeholders awaiting decision.
- WebSocket endpoint (/ws, STOMP) exists; chat UI currently uses REST. Wire STOMP client next.
- Flyway V1 creates core tables; Hibernate ddl-auto=update reconciles the rest in dev.
  For production generate a full migration and set ddl-auto=validate.
- No deployment configured. Not hack-proof; security basics implemented (BCrypt, JWT,
  role/ownership checks, lockout after 5 failed logins, CORS allowlist, validation).

## Verified in the build environment (12 Dec 2026)
- Frontend: `npm run build` passed (TypeScript + Vite, Three.js/R3F bundle).
- Backend: `mvn test` BUILD SUCCESS — FlowIntegrationTest passed (register, email verify,
  duplicate-email rejection, admin forbidden for students, skill ownership, direct exchange,
  duplicate request rejection, messaging locked before acceptance / unlocked after,
  session two-party completion, exactly-once 10-credit teacher reward). Test profile uses H2.
- PostgreSQL 16.2 binaries were started locally, but this sandbox blocks direct TCP from
  Java processes, so the live backend↔PostgreSQL run could not be executed here.
  On your machine: create the DB (above), then `SEED_DEV_ACCOUNTS=true mvn spring-boot:run`.
