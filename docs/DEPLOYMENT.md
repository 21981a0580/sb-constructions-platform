# Deployment, Security & Testing Guide

## Production Deployment Options
1. **Unified Docker Container (Render / AWS ECS / Cloud Run):**
   - Multi-stage `Dockerfile` compiles the React TypeScript frontend, embeds it into Spring Boot's static bundle, and serves the public site, Customer Portal, Admin Portal, `/api/v1/**`, and `/swagger-ui.html` over HTTPS.
   - Connect managed PostgreSQL via `SPRING_PROFILES_ACTIVE=postgres`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`.
2. **Split Frontend + Backend (Vercel + Render/AWS):**
   - Deploy `/frontend` on Vercel/Netlify setting `VITE_API_BASE_URL=https://api.sbconstructions.in/api/v1`.
   - Set `CORS_ALLOWED_ORIGINS=https://sbconstructions.in` on the backend.

## First-Time Administrator Setup (Zero Hardcoded Credentials)
- **Option A (Recommended for CI/CD):** Set `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` in Render / AWS Secrets Manager before first boot.
- **Option B (Interactive One-Time Setup):** Navigate to `/admin/setup` immediately after first deployment to create the initial administrator account. Once created, `/api/v1/auth/bootstrap-admin` permanently returns `403 Forbidden`.

## Automated Testing
- **Backend (JUnit 5 + Spring Boot Test + MockMvc):** `cd backend && mvn test`
  - Verifies public catalog & salary non-disclosure, bootstrap lock, RBAC (`ROLE_ADMIN` vs `ROLE_CUSTOMER`), cross-customer data isolation, 22-stage milestone seeding, BigDecimal quotation GST/discount math, OpenPDF `%PDF` binary output, file upload allowlist/rejection, and refresh token rotation/revocation.
- **Frontend (Vitest + React Testing Library):** `cd frontend && npm test`
