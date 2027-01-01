# AgentShield

**AI Agent Permission & Action Control Platform**

AgentShield sits between AI agents and the actions they want to take. Every agent gets its own API key, every action is checked against a per-agent permission policy, risky actions wait for a human to approve them, and everything is written to an audit log.

## How it works

1. **Register an agent.** You get back an API key once; only its SHA-256 hash is stored. Keys can be rotated.
2. **Set policies.** For each agent and action type, choose `ALLOW`, `DENY`, or `REQUIRE_APPROVAL`. With no policy set, the action is **denied by default**.
3. **Agent submits an action** with its key in the `X-Agent-API-Key` header.
   - `ALLOW` → executed right away (`ALLOWED` → `EXECUTED`)
   - `DENY` → rejected
   - `REQUIRE_APPROVAL` → parked as `PENDING_APPROVAL` until a human approves or rejects it (pending requests expire after 24 hours)
4. **Audit.** Every request, decision, and execution is recorded.

Supported action types: `READ_EMAIL`, `SEND_EMAIL`, `READ_FILE`, `DELETE_FILE`, `UPDATE_DATABASE`, `EXECUTE_REPORT`. Execution is simulated for now.

## Tech stack

- Java 21, Spring Boot 3.4
- Spring Web, Spring Data JPA, Bean Validation, Spring Security
- PostgreSQL 16 (Docker Compose), H2 for tests
- Lombok, springdoc OpenAPI (Swagger UI)
- JUnit 5, Spring Security Test, Testcontainers

## Getting started

Prerequisites: Java 21, Maven, Docker.

```bash
# 1. Copy the environment template and set the required secrets
cp .env.example .env
export AGENTSHIELD_DB_PASSWORD='choose-a-db-password'
export AGENTSHIELD_JWT_SECRET="$(openssl rand -base64 48)"
export AGENTSHIELD_SEED_DEMO_USERS=true

# 2. Start PostgreSQL
docker compose up -d

# 3. Run the app
mvn spring-boot:run
```

### Configuration

| Variable | Required | Default | Notes |
|---|---|---|---|
| `AGENTSHIELD_DB_PASSWORD` | yes | none | Also used by `docker compose` for the Postgres container |
| `AGENTSHIELD_JWT_SECRET` | yes | none | At least 32 bytes; startup fails with a clear message otherwise |
| `AGENTSHIELD_DB_URL` | no | `jdbc:postgresql://localhost:5432/agentshield` | |
| `AGENTSHIELD_DB_USERNAME` | no | `agentshield` | |
| `AGENTSHIELD_JWT_EXPIRATION_MS` | no | `86400000` (24 h) | |
| `AGENTSHIELD_APPROVAL_EXPIRATION_HOURS` | no | `24` | Hours before a pending approval expires |
| `PORT` | no | `8080` | |

The app runs on `http://localhost:8080`.

- Dashboard: `http://localhost:8080/`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health check: `GET /health`

PostgreSQL schema updates are versioned with Flyway. Existing installations are
baselined at version 0 so new migrations can be applied without recreating data.

Demo users are disabled by default. For local development, set `AGENTSHIELD_SEED_DEMO_USERS=true` to create `demo@agentshield.com` and `admin@agentshield.com`; override their passwords with `AGENTSHIELD_DEMO_USER_PASSWORD` / `AGENTSHIELD_DEMO_ADMIN_PASSWORD`. Do not enable demo-user seeding in shared or production environments.

## Authentication

Everything under `/api/v1` needs a signed-in user, except:

- `POST /api/v1/auth/login`, `GET /health`, `GET /api/v1/health`, Swagger UI and `/api-docs`
- `POST /api/v1/agent-actions`, where agents authenticate with their `X-Agent-API-Key`

Log in to get a JWT and send it as a bearer token:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@agentshield.com","password":"Password123!"}' | jq -r .accessToken)

curl http://localhost:8080/api/v1/agents -H "Authorization: Bearer $TOKEN"
```

HTTP Basic with the same email and password also works; the dashboard uses it, so the browser asks for credentials on first load. Unauthenticated calls get a JSON `401`.

## API overview

| Area | Method & path | Purpose |
|---|---|---|
| Auth | `POST /api/v1/auth/login` | Exchange email + password for a JWT |
| Agents | `POST /api/v1/agents` | Register an agent (returns its API key) |
| | `GET /api/v1/agents` · `GET /api/v1/agents/{agentId}` | List / view agents |
| | `PUT /api/v1/agents/{agentId}` · `DELETE /api/v1/agents/{agentId}` | Update / remove an agent |
| | `POST /api/v1/agents/{agentId}/rotate-api-key` | Issue a new API key |
| Policies | `POST /api/v1/agents/{agentId}/policies` | Set the decision for one action type (one policy per action type; posting again replaces it) |
| | `GET /api/v1/agents/{agentId}/policies` | List an agent's policies |
| | `DELETE /api/v1/agents/{agentId}/policies/{policyId}` | Remove a policy (`404` if the policy is not this agent's) |
| Actions | `POST /api/v1/agent-actions` | Agent submits an action (`X-Agent-API-Key` header) |
| | `GET /api/v1/agent-actions` · `GET /api/v1/agent-actions/{requestId}` | List / view action requests |
| Approvals | `GET /api/v1/approvals/pending` | Actions waiting on a human |
| | `POST /api/v1/approvals/{requestId}/approve` · `.../reject` | Decide on a pending action |
| Audit | `GET /api/v1/audit-logs` | Full audit trail |

## Action request lifecycle

Each submitted action gets a `decision` from the agent's policy and moves through these statuses:

| Status | Meaning | Next |
|---|---|---|
| `ALLOWED` | Policy is `ALLOW`; runs immediately | `EXECUTED` |
| `REJECTED` | Policy is `DENY` (or no policy), or a human rejected it | final |
| `PENDING_APPROVAL` | Policy is `REQUIRE_APPROVAL`; waiting for the owner | `APPROVED`, `REJECTED` or `EXPIRED` |
| `APPROVED` | A human approved it; runs immediately | `EXECUTED` |
| `EXPIRED` | Nobody decided within `AGENTSHIELD_APPROVAL_EXPIRATION_HOURS` | final |
| `EXECUTED` | The simulated action ran and its result was recorded | final |
| `FAILED` | Reserved for executor failures; the simulated executor does not produce it yet | final |

An expired request is marked `EXPIRED` when someone tries to approve or reject it, and the call returns `400`. A request can only be executed once.

## Example

```bash
# Agent asks to send an email
curl -X POST http://localhost:8080/api/v1/agent-actions \
  -H "Content-Type: application/json" \
  -H "X-Agent-API-Key: <your-agent-key>" \
  -d '{
        "actionType": "SEND_EMAIL",
        "description": "Send weekly report to the team",
        "parameters": {"to": "team@example.com"},
        "idempotencyKey": "weekly-report-2027-01-01"
      }'
```

Request body limits: `description` up to 500 characters, `parameters` up to 50 entries, `idempotencyKey` up to 255 characters. Send the same `idempotencyKey` when retrying so a network retry does not create a second action; if you omit it, the server generates one.

## Error responses

Every error comes back as JSON in the same shape:

```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "One or more fields have invalid values",
  "timestamp": "2026-12-01T10:15:30",
  "path": "/api/v1/agents",
  "fieldErrors": [
    { "field": "name", "message": "Agent name is required" }
  ]
}
```

`fieldErrors` lists each invalid field for request-body validation failures and is `null` for every other error.

| Status | `error` | When |
|---|---|---|
| `400` | `Validation Failed` | A request body field is missing or invalid |
| `400` | `Bad Request` | Unreadable JSON, a bad or out-of-range parameter, or a broken rule such as deciding an approval that is no longer pending or has expired |
| `401` | `Unauthorized` | No or invalid user credentials, or a failed login |
| `403` | `Forbidden` | The resource belongs to another user, or the agent API key is missing or wrong |
| `404` | `Not Found` | The agent, policy or action request does not exist |
| `500` | `Internal Server Error` | Anything unexpected; details are logged, not returned |

## Running tests

```bash
mvn test
```

Tests run with the `test` profile (`src/test/resources/application-test.yml`): an in-memory H2 database and fixed test secrets, so no Docker or environment variables are needed.

## Troubleshooting

| Symptom | Likely cause and fix |
|---|---|
| Startup fails mentioning `agentshield.jwt.secret` | `AGENTSHIELD_JWT_SECRET` is unset or shorter than 32 bytes. Generate one with `openssl rand -base64 48`. |
| Startup cannot connect to PostgreSQL | The database is not running or `AGENTSHIELD_DB_PASSWORD` differs from the one Postgres was first started with. Run `docker compose up -d`; if you changed the password, recreate the volume with `docker compose down -v`. |
| `401` on `/api/v1/...` | No user credentials. Log in at `POST /api/v1/auth/login` and send `Authorization: Bearer <token>`, or use HTTP Basic. |
| `403` from `POST /api/v1/agent-actions` | The `X-Agent-API-Key` header is missing or the key is wrong. Keys are shown only once; rotate the key to get a new one. |
| Action comes back `REJECTED` | The agent has no policy for that action type (default deny) or its policy is `DENY`. |

## Roadmap

- Role-based access (`ADMIN` / `USER`)
- Real action executors in place of the simulated one
- Database migrations (Flyway) instead of `ddl-auto: update`
