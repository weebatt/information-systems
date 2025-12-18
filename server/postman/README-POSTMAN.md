IS Distributed Transactions – Postman Tests

What’s included
- postman/DistributedTransactions.postman_collection.json – collection with hard tests for distributed transactions.
- postman/DistributedTransactions.postman_environment.json – local environment with variables and sample payload.
- postman/sample_import.json – sample file used by the multipart import test.

Prerequisites
- Run the stack via docker-compose: `docker compose up -d gateway_standalone`
- Gateway is exposed on `http://localhost:8082` (see docker-compose.yml).
- Default users: `admin:admin` and `user:user` (Basic Auth).

How to use
1) Import both the collection and the environment into Postman.
2) Select the “IS Server Local” environment.
3) Open and run requests top to bottom. They are ordered to set baselines, run scenarios, and assert outcomes.
   - For multipart test (request: "Import: Success (multipart form-data)"), Postman may require you to reselect the file on first run. If it cannot resolve the path, choose `postman/sample_import.json` from the repo.

Scenarios covered
- Success path: imports JSON, asserts job = SUCCESS and stored file equals original bytes.
- Business-logic failure (between storage and DB): uses header `X-Debug-Fail-After-Storage: true` to trigger RuntimeException. The request must return 500. Tests then verify no new job was committed and storage got rolled back by synchronization.
- Storage failure: stop MinIO, run the request, expect 400 with `{"error":"Storage error"}` and then verify last job has `status = FAILED` and `fileKey = null`.
- DB failure: stop Postgres, run the request, expect 500, and verify no new job was committed (history count unchanged).
- Parallel requests: fires N concurrent imports (N set by `concurrency` env var) with unique names; asserts all N respond 202/SUCCESS and the last N jobs in history have `status = SUCCESS`.

How to simulate failures
- Storage down: `docker compose stop minio` (then re-start after: `docker compose start minio`).
- DB down: `docker compose stop pg` (then re-start after: `docker compose start pg`). Wait ~2–5s after re-start.

Environment variables
- `baseUrl` – default `http://localhost:8082` through the Nginx gateway.
- `user`/`pass` – defaults `user/user` used for requests.
- `adminUser`/`adminPass` – defaults `admin/admin` (not strictly required).
- `concurrency` – integer, how many parallel imports to run (default 5).
- `importJson` – JSON string for the import body. Must be a JSON array of organizations.

Notes
- The collection uses JSON body import endpoint: `POST /organizations/import` (application/json). A multipart variant also exists in the API.
- Runtime failure is triggered via header only for this scenario and will automatically clear after the request.
- Request transactions are managed by RequestTxFilter in standalone mode; on 500 responses it rolls back DB changes, and a JTA synchronization cleans up the stored object in MinIO.

Parallel behavior and conflict examples
- Lost update avoidance for a single import: Each import runs in a single DB transaction; either all rows for that import are persisted and the job is marked SUCCESS, or all DB writes are rolled back and the stored file is deleted (via TransactionSynchronizationRegistry) if the HTTP response is 5xx.
- Storage/DB split-brain prevention: If storage write succeeds but a RuntimeException occurs before DB writes, TSR cleans MinIO on rollback. If storage fails before DB writes, the code marks the job as FAILED and commits that state (HTTP 400), leaving no orphan fileKey.
- Concurrent unique checks: The service pre-validates uniqueness for `name` in application code. Under very high concurrency, two imports trying to insert the same `name` may pass the pre-check simultaneously. Because the database only enforces uniqueness on `full_name` at schema level, duplicate `name` values are theoretically possible in a race. The provided parallel test uses unique suffixes to avoid false negatives while still stressing transactional boundaries. If strict uniqueness for `name` is required under contention, add a DB constraint on `name` or rework validation to rely on the constraint with proper exception handling.
