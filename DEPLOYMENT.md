# Docker deployment

Run all commands from the folder containing Dockerfile and pom.xml.

## Runtime configuration

Copy `.env.example` to `.env`, or set the same variables in your hosting provider's secret settings. Never commit actual values. Spring does not load `.env` automatically; Docker loads it via `--env-file`.

Required: `DB_URL` (JDBC PostgreSQL URL), `DB_USERNAME`, `DB_PASSWORD`, `LOTTE_PRIVATE_KEY`, `LOTTE_JWT_SECRET_KEY`.

`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` are supported alternatives to the `DB_*` variables. On a remote database, set TLS options according to the provider; use certificate verification for production. The database host must be reachable from the container; `localhost` refers to the container itself.

Generate two independent secrets locally (PowerShell). Paste each result into your local `.env` or your hosting provider's secret settings:

```powershell
# LOTTE_PRIVATE_KEY: 32 ASCII characters = 32 UTF-8 bytes for the current AES code.
[Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(16))
# LOTTE_JWT_SECRET_KEY: a separate random value.
[Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Optional: `PORT` (default 8080), `JAVA_TOOL_OPTIONS` for JVM settings. The image uses Java 21 and the executable WAR defined in pom.xml, and runs as UID 10001.

```powershell
Copy-Item .env.example .env
# Edit .env and fill all required values before running.
docker build -t lotte-chicken-backend .
docker run --rm --env-file .env -p 8080:8080 lotte-chicken-backend
```

When changing `PORT`, change the container side of `-p` accordingly. For Render, select the Docker runtime and configure the required environment variables in the dashboard; `PORT` is read at startup. Serve browser traffic over HTTPS because refresh cookies are Secure.

## Database and administrator

Flyway manages schema changes; Hibernate only validates. Automatic baselining is disabled to avoid silently adopting an unknown production schema. Back up an existing database and reconcile its Flyway history before deployment. Do not edit previously applied migrations.

V18 disables `EMP-ADMIN-001` only if its password still matches the public seed hash. Before allowing public access, provision a unique administrator password with BCrypt through a trusted database procedure, then activate that administrator. Existing administrators with a different hash are preserved. Never restore the old seed password.

## Git exposure found during this review

Database password, JWT signing secret and AES key were committed in `d6284d2`. Treat them as exposed: rotate the database credential and both keys in every environment where they were used. JWT rotation invalidates existing sessions; AES rotation invalidates existing encrypted reset tokens.

Removing values from the working tree does not remove them from earlier commits. Rotate first. If Git history must be cleaned, coordinate a history rewrite with collaborators before pushing; no history rewrite or force push is performed by this change. Old build artifacts and previously published images may also contain the previous configuration; rebuild after rotation.

`.gitignore` protects local environment files and key files. `.dockerignore` permits only pom.xml and main sources into the build context, excluding local secret overrides and key files. Do not place real credentials in source code or new configuration files.

Authorization headers, refresh cookies and decrypted reset-token contents must not be logged. Swagger remains enabled for existing API workflows; restrict its public availability as needed for your deployment.