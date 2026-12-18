# Complete Wheelo Marketplace Build

## Phase 1 - Authentication and Foundation
- [x] React + Vite + TypeScript frontend workspace.
- [x] Java 21 Spring Boot backend workspace.
- [x] Docker Compose MySQL 8 and MinIO services.
- [x] Flyway auth schema and H2 test stand-in.
- [x] Roles, users, dealer profiles, seed accounts, BCrypt, JWT, and Spring Security.
- [x] Register, dealer register, login, me, and logout endpoints.
- [x] Home, login, register, dealer register, profile, dealer, admin, denied, and not-found pages.
- [x] Login and protected-route frontend tests.

## Phase 2 - New Car Catalog and Search
- [x] Create Flyway tables `brands`, `models`, `variants`, and `cities`.
- [x] Seed 12 original brands.
- [x] Seed about 40 original models across brands.
- [x] Seed 3 variants for every model.
- [x] Seed 12 Indian cities.
- [x] Implement `GET /api/catalog/brands`.
- [x] Implement `GET /api/catalog/models?brandId=&cityId=&q=`.
- [x] Implement `GET /api/catalog/models/{slug}`.
- [x] Implement `GET /api/catalog/variants/{id}`.
- [x] Implement `GET /api/catalog/cities`.
- [x] Implement `/new-cars` catalog page with loading, error, and empty states.
- [x] Implement `/new-cars/{brand}/{model}` detail page.
- [x] Implement brand, budget, fuel, transmission, and city filters.
- [x] Implement server-side pagination and sorting.
- [x] Implement catalog API tests and frontend catalog tests.
- [x] Replace synthetic catalog seed with 36 real manufacturer brands.
- [x] Import 269 real model records with category, body type, electric status, indicative start price, approximation, and price note fields.
- [x] Exclude data status, verified start price, price date, source URL, price status, and prior list price fields from the catalog database.

## Phase 3 - Used Cars and Search
- [x] Create Flyway tables `used_cars` and `used_car_images`.
- [x] Implement used-car inventory fields and provenance.
- [x] Implement `POST /api/used-cars` dealer/admin listing creation.
- [x] Implement `PUT /api/used-cars/{id}` listing update.
- [x] Implement `DELETE /api/used-cars/{id}` listing removal.
- [x] Implement `GET /api/used-cars` with search, budget, year, fuel, transmission, city, and owner filters.
- [x] Implement `GET /api/used-cars/{slug}` listing detail.
- [x] Implement `/used-cars` listing page.
- [x] Implement `/used-cars/{slug}` listing detail page.
- [x] Implement used-car create/edit dealer pages.
- [x] Implement used-car API and frontend tests.

## Phase 4 - Compare, EMI, and Leads
- [x] Create Flyway table `leads`.
- [x] Implement compare selection state for up to four variants.
- [x] Implement `/compare` comparison page with specifications.
- [x] Implement API `POST /api/compare` for server-side variant comparison.
- [x] Implement EMI calculator with principal, interest, tenure, and amortization.
- [x] Implement `/emi-calculator` EMI calculator page.
- [x] Implement `POST /api/leads/test-drive`.
- [x] Implement `POST /api/leads/general`.
- [x] Implement lead form validation, loading, error, success, and empty states.
- [x] Implement test-drive and enquiry dialogs/pages.
- [x] Implement lead API tests and frontend form tests.

## Phase 5 - Dealer Inventory and CRM
- [x] Create Flyway tables `inventory_items`, `leads`, `test_drives`, and `bookings`.
- [x] Implement dealer inventory CRUD endpoints.
- [x] Implement `GET /api/dealer/dashboard`.
- [x] Implement `GET /api/dealer/leads`.
- [x] Implement `PATCH /api/dealer/leads/{id}/status`.
- [x] Implement `POST /api/dealer/test-drives`.
- [x] Implement `GET /api/dealer/test-drives`.
- [x] Implement dealer inventory page.
- [x] Implement dealer leads/CRM page.
- [x] Implement dealer test-drive calendar/list page.
- [x] Implement dealer booking page.
- [x] Implement dealer dashboard metrics and empty/loading/error states.
- [x] Implement CRM and dealer API tests.

## Phase 6 - Subscriptions and Payments
- [x] Create Flyway tables `plans`, `subscriptions`, and `payment_events`.
- [x] Seed 2 dealer subscription plans.
- [x] Implement `GET /api/plans`.
- [x] Implement `POST /api/payments/razorpay/order`.
- [x] Implement Razorpay signature verification webhook.
- [x] Implement `POST /api/subscriptions/activate` test mode.
- [x] Implement `GET /api/dealer/subscription`.
- [x] Implement `/dealer/plans` pricing page.
- [x] Implement checkout and payment status states.
- [x] Implement provider interface and local test stand-in.
- [x] Implement subscription/payment tests.

## Phase 7 - Admin Panel
- [x] Create Flyway tables `audit_logs` and `dealer_documents`.
- [x] Implement `GET /api/admin/dealers`.
- [x] Implement `PATCH /api/admin/dealers/{id}/approval`.
- [x] Implement `GET /api/admin/users`.
- [x] Implement `PATCH /api/admin/users/{id}/status`.
- [x] Implement `GET /api/admin/leads`.
- [x] Implement `GET /api/admin/payments`.
- [x] Implement `GET /api/admin/audit-log`.
- [x] Implement admin dealer approval page.
- [x] Implement admin user and lead management pages.
- [x] Implement admin audit and payment pages.
- [x] Implement admin API and frontend tests.

## Phase 8 - AI, Voice, WhatsApp, Widgets, 360, and AR
- [x] Create Flyway tables `chat_sessions`, `chat_messages`, `widgets`, and `content_assets`.
- [x] Implement AI provider interface and local deterministic provider stand-in.
- [x] Implement `POST /api/ai/chat`.
- [x] Implement `GET /api/ai/suggestions`.
- [x] Implement voice assistant browser integration and fallback state.
- [x] Implement WhatsApp provider interface and local stand-in.
- [x] Implement `POST /api/integrations/whatsapp/send`.
- [x] Implement embeddable widget generation endpoint.
- [x] Implement widget configuration and embed-code page.
- [x] Implement 360/AR asset metadata with explicit unavailable state.
- [x] Implement AI assistant, voice, WhatsApp, widget, 360, and AR UI states.
- [x] Implement V2 provider and API tests.

## Cross-cutting
- [x] Configure MinIO upload provider interface and local metadata stand-in.
- [x] Implement admin/dealer image upload endpoints.
- [x] Add `"Image coming soon"` image fallback for every image.
- [x] Generate SEO metadata and prerender routes.
- [x] Add loading, error, validation, success, and empty states to every page.
- [x] Make every page responsive.
- [x] Verify every endpoint with tests or curl.
- [x] Add README setup, environment variables, Docker, and run commands.
- [x] Final audit for prohibited markers and empty handlers.
- [x] Create complete final ZIP.
