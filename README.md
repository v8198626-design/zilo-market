# Wheelo Marketplace

MVP Phase 1 provides JWT authentication, role-based access, and responsive React pages for users and dealers.

## Requirements

- Java 21
- Node.js 20 or newer
- MySQL 8
- Docker Desktop or Docker Engine, when running the full stack with containers

## Environment variables

Backend:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/wheelo?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` | MySQL JDBC URL |
| `DB_USERNAME` | `wheelo` | Database user |
| `DB_PASSWORD` | `wheelo` | Database password |
| `JWT_SECRET` | Development key | JWT signing secret; replace in production |
| `JWT_EXPIRATION_MS` | `86400000` | Access-token lifetime |
| `CORS_ALLOWED_ORIGIN` | `http://localhost:5173` | Allowed frontend origin |

Frontend:

| Variable | Default | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8081` | Spring Boot API origin |

## Run with Docker infrastructure

```powershell
docker compose up -d mysql minio
cd backend
$env:JAVA_HOME="C:\tools\jdk21\jdk-21.0.9+10"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd spring-boot:run
```

In another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Initialize a local MySQL database

Run the initialization script as a MySQL administrator:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p < scripts\mysql-init.sql
```

The script creates the `wheelo` database and `wheelo` application user if they do not exist. Spring Boot then applies all Flyway migrations automatically on startup.

## Demo accounts

All demo accounts use password `Password123!`.

- User: `user@wheelo.local`
- Dealer: `dealer@wheelo.local`
- Admin: `admin@wheelo.local`

## Backend tests

```powershell
cd backend
$env:JAVA_HOME="C:\tools\jdk21\jdk-21.0.9+10"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd clean test
```

Tests use H2 and execute Flyway migrations automatically.

## Import car variants

The importer reads `backend/src/main/resources/data/additional_car_variants.csv` on startup when the `variants` table is empty. To re-import or update rows in an existing database, enable it for that run:

```powershell
cd backend
$env:JAVA_HOME="C:\tools\jdk21\jdk-21.0.9+10"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
$env:APP_IMPORT_CARS_ENABLED="true"
.\mvnw.cmd spring-boot:run
Remove-Item Env:\APP_IMPORT_CARS_ENABLED
```

Rows are upserted by make, model, variant, fuel, and transmission. The importer logs read, inserted, updated, and skipped-row counts; missing numeric specifications are stored as `NULL`.

## Frontend checks

```powershell
cd frontend
npm run build
npm run lint
npm test
```

## Public marketplace routes

- `/new-cars`
- `/used-cars`
- `/compare`
- `/emi-calculator`
- `/enquiry`
- `/dealer/plans`
- `/ai-assistant`
- `/experiences`

## Dealer and admin routes

- `/dealer/dashboard`
- `/dealer/inventory`
- `/dealer/leads`
- `/dealer/test-drives`
- `/dealer/bookings`
- `/dealer/subscription`
- `/dealer/widgets`
- `/admin`
- `/admin/leads`
- `/admin/payments`
- `/admin/audit`
