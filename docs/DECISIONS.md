# Implementation Decisions

- **Phase scope:** The session will implement MVP Phase 1: Foundation and Authentication. Later MVP and V1/V2 phases remain out of scope until explicitly named.
- **Authentication:** JWT is stateless; logout is an acknowledged client-side token removal response.
- **Seed users:** Demo credentials will be documented in the README and returned as real seed records through Flyway.
- **Database:** MySQL 8 is the required database and Flyway manages schema and seed data.
- **Object storage:** MinIO is included in Docker Compose for later upload features; Phase 1 does not expose upload endpoints.
- **Frontend:** React Router and a shared in-memory auth store backed by local storage provide navigation and role guards.
- **Validation:** Backend DTO validation and frontend form validation are enforced independently.
- **Runtime ports:** Because the environment already uses ports 8080, 5173, and 5174, the Phase 1 runtime uses backend port 8081 and Vite port 5175.
- **Docker limitation:** Docker CLI is not installed in this environment, so MySQL and MinIO containers could not be started. The backend runtime is verified with the H2 stand-in, and Docker Compose remains configured for MySQL and MinIO.
- **All-phase scope:** This build includes MVP Phases 1-5, V1 Phases 6-7, and V2 Phase 8. V2 external integrations use provider interfaces and local stand-ins when credentials are unavailable.
- **Seed catalog:** Brand, model, variant, city, used-car, plan, and integration seed records are original application data, not scraped listings.
- **Images:** No external image assets are bundled. Every image slot uses an explicit "Image coming soon" state.
- **Catalog seed:** The real 269-model catalog imports only allowed classification and price fields. Data status, verification metadata, price dates, source URLs, price status, and prior list prices are excluded.
