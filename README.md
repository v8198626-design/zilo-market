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
| `CAR_IMAGE_API_URL` | empty | Optional licensed-image provider endpoint |
| `CAR_IMAGE_API_KEY` | empty | Optional provider bearer key; keep it in the environment |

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

## Car image resolution and coverage

Migration `V8__car_model_images.sql` adds the nullable `models.image_url` override; `body_type`
already exists and is populated, so no duplicate body-type column or backfill is needed. The
backend chooses images in this order: model override, packaged
`static/cars/<make-slug>/<model-slug>` image (`.png`, `.webp`, `.jpg`, or `.jpeg`), configured
licensed-image API, same-brand/body-type image, then a generated transparent silhouette. The frontend consumes `imageUrl` and
`imageSource` from the catalog response and asks the image endpoint for the next source if a
candidate fails to load. Fallbacks and silhouettes are labeled “Representative image”.

The optional API contract is a GET to `CAR_IMAGE_API_URL` with `make`, `model`, and optional
`variant` query parameters, plus `Authorization: Bearer <CAR_IMAGE_API_KEY>`. It must return
JSON containing `imageUrl`, `licenseUrl`, and optional `attribution`; image and license URLs
must both be HTTP(S). The resolver tries the exact model/variant, then year-tag-stripped names,
then the model without variant. Do not configure providers that scrape CarDekho, CarWale, or
other unlicensed sources.

Administrators can inspect all models and download the real-image to-do list:

```text
GET /api/admin/car-images/audit
GET /api/admin/car-images/missing.csv
```

The audit reports counts for `override`, `local`, `api`, `fallback`, and `silhouette`, and
includes the number of models with no resolved image. To save the CSV and print the counts:

```powershell
$env:WHEELO_ADMIN_TOKEN="<administrator JWT>"
python tools\audit_images.py
Remove-Item Env:\WHEELO_ADMIN_TOKEN
```

`missing_real_images.csv` is written to the current directory and contains make, model, body
type, years, and the fallback reason. To prepare model types for review, set read-only database
access in `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DATABASE`, `MYSQL_USER`, and `MYSQL_PASSWORD`, then
run `python tools\export_body_types.py`; it creates `tools\model_body_type_review.csv` with
current types and matching CSV dimensions/seating evidence. The script does not change model
types.

### Licensed image sourcing checklist

Use manufacturer press/media assets only when their published terms allow this use. For
Wikimedia Commons, check the individual file page and retain the required author, license,
and attribution; do not assume the whole category has one license. Stock images must include
a license covering web display and any required derivative/transparent-background processing.

| Model examples | Preferred source to check | Before importing |
|---|---|---|
| Maruti Suzuki Swift, Baleno | [Maruti Suzuki corporate media](https://www.marutisuzuki.com/corporate/media) | Confirm the specific press asset permits marketplace display |
| Tata Nexon, Harrier | [Tata Motors newsroom](https://www.tatamotors.com/press-releases/) | Confirm image reuse terms and keep any required credit |
| Hyundai Creta, i20 | [Hyundai Motor India newsroom](https://www.hyundai.com/in/en/company/newsroom) | Confirm the asset license covers commercial web use |
| Mahindra Thar, Scorpio-N | [Mahindra newsroom](https://www.mahindra.com/news-room) | Confirm redistribution and editing terms for the chosen asset |
| Any model without reusable press media | [Wikimedia Commons](https://commons.wikimedia.org/) file page or a licensed stock provider | Check the exact file license, attribution, and derivative/commercial-use permissions |

Packaged card photos currently include:

| Model | Source | Rights and attribution |
|---|---|---|
| Porsche 911 | [Porsche 911 press kit](https://newsroom.porsche.com/en/press-kits/911/Highlights.html) | Official Porsche media; commercial use relies on the project owner's confirmed permission |
| Audi A3 | [Audi Media Center image A241703](https://www.audi.com/en/images/detail/audi-a3-sportback-123814) | AUDI AG; public page grants editorial use only, so commercial use relies on the project owner's separate permission |
| Audi A4 | [Wikimedia Commons: Audi A4 2.0 TFSI quattro](https://commons.wikimedia.org/wiki/File:Audi_A4_2.0_TFSI_quattro.jpg) | TTTNIS, CC0 1.0; attribution is not required |

### Car card images

The frontend uses a model image URL from the catalog, then IMAGIN.studio, then a local PNG in
`frontend/public/cars`, and finally a transparent body-type silhouette. Copy
`frontend/.env.example` to `frontend/.env`, add your IMAGIN.studio customer key to
`VITE_CAR_IMAGE_KEY`, and restart Vite. This key is sent to browsers; use only the customer key
intended for client-side requests. IMAGIN.studio images must be used directly from its CDN and
must not be downloaded or modified unless your agreement permits it.

Windows background-removal usage (only for source photos whose license permits modification):

1. Copy licensed photos named like `maruti-suzuki-swift.jpg` into `tools\input\`.
2. Run `python -m pip install -r tools\requirements.txt`.
3. Run `python tools\remove_bg.py`.
4. Transparent PNGs are written to `frontend\public\cars\maruti-suzuki-swift.png`.
5. Existing output files are skipped so images are never overwritten accidentally.

Run `cd frontend; npm run check:images` to count resolved sources and write the silhouette-only
list to `missing_real_images.csv` at the repository root.

The existing database importer can separately copy licensed images into backend static assets
and update `models.image_url`. Do not use it to ingest images from a provider that forbids
downloading or modification. It accepts a separate image directory and skips existing image
files and database overrides by default. Keep the license/attribution record with every source
photo.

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
