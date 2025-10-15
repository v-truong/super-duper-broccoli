Spring Auth module

Endpoints (all under /api/v1/auth):
- POST /register
- POST /login
- POST /token/refresh
- POST /logout
- POST /device/bind
- GET /device
- DELETE /device/{id}

Run locally (H2 in-memory):

Requirements: Java 17, Maven

```bash
./mvnw -q -DskipTests package
java -jar target/spring-auth-0.0.1-SNAPSHOT.jar
```

Production:
- configure Postgres via external properties or env vars
- replace dev RSA keys in `src/main/resources/keys`
