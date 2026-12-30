# SB CONSTRUCTIONS — Enterprise Full-Stack Business Platform

Unified enterprise web platform for **SB CONSTRUCTIONS** built with **Java 21 LTS, Spring Boot 3.3, Spring Security (JWT + Refresh Token Rotation), Spring Data JPA, Flyway + PostgreSQL, OpenPDF, OpenAPI/Swagger, React 18, TypeScript, Tailwind CSS, TanStack Query, and Recharts**.

## Three Isolated User Experiences
1. **Luxury Public Architectural Website (`/`, `/about`, `/services`, `/projects`, `/gallery`, `/team`, `/testimonials`, `/contact`, `/faq`, `/privacy`, `/terms`)** — White, charcoal, sand beige, and gold identity featuring the Founder & Managing Director spotlight, 12+ construction services, searchable project portfolio, live enquiry CRM capture, and WhatsApp integration.
2. **Customer Portal (`/customer`)** — Registration/login, private 22-stage project milestone tracking, customer-visible site updates, shared architectural designs & document downloads, quotation review/approve/reject with PDF download, invoices, payment history, outstanding balance, and notifications. Strict server-side customer data isolation.
3. **Enterprise Admin Portal (`/admin`)** — Executive KPI & Recharts analytics, Audit logs, **Admin-only Employee HR (with restricted salary visibility)**, Customer CRM, Enquiry pipeline with 1-click conversion to 22-stage projects, 22-Stage Project Lifecycle management, Architectural Design versioning & approval vault, BigDecimal BOQ Quotations + PDF, Tax Invoices + Payments + Expenses, Website CMS, and CSV report exports.

## Security Architecture
- **No Hardcoded Admin Credentials:** On first deployment, initialize the primary administrator via environment variables (`BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_PASSWORD`) OR via the one-time `/admin/setup` screen (permanently locked once 1 admin exists).
- **JWT + Refresh Token Rotation:** Stateless Bearer access tokens + hashed revocable refresh tokens rotated on every refresh.
- **Rate Limiting:** Per-IP sliding-window rate limiter on `/api/v1/auth/**`.
- **Strict Authorization & Isolation:** Public APIs never expose employee salaries or private customer data; customer endpoints resolve ownership strictly from the authenticated JWT principal.
- **Secure Private File Storage:** Extension allowlist (`.jpg,.jpeg,.png,.webp,.pdf,.dwg,.dxf,.docx,.xlsx`), 20MB limit, UUID filename sanitization, and authorized download streaming.

## Repository Structure
```text
sb-constructions-platform/
├── backend/                  # Java 21 + Spring Boot 3.3 modular monolith + Flyway migrations + JUnit 5 tests
├── frontend/                 # React + TypeScript + Vite + Tailwind + Vitest
├── database/                 # PostgreSQL ER diagram & Flyway migration reference
├── docs/                     # Architecture, API, Deployment, Security & Testing guides
├── infra/                    # Cloud deployment blueprints (Render, Vercel/Netlify, AWS notes)
├── .github/workflows/ci.yml  # Automated JUnit 5, Vitest, Vite build & Docker build CI
├── Dockerfile                # Multi-stage Java 21 + React production container
├── docker-compose.yml        # PostgreSQL 16 + Redis 7 + SB Constructions Platform
├── render.yaml               # Render Docker Blueprint
└── .env.example              # Environment variable template (never commit real secrets)
```

## Quick Start (Local Docker Compose + PostgreSQL 16)
```bash
cp .env.example .env
# Edit .env with your DB_PASSWORD, JWT_SECRET, and BOOTSTRAP_ADMIN_* values
docker compose up --build
```
- **Website:** `http://localhost:8080`
- **Swagger / OpenAPI Docs:** `http://localhost:8080/swagger-ui.html`
- **Health Check:** `http://localhost:8080/actuator/health`
- **One-Time Admin Setup:** `http://localhost:8080/admin/setup`

## Documentation
- [System Architecture](docs/ARCHITECTURE.md)
- [Database ER Diagram & Migrations](database/ER_DIAGRAM.md)
- [Deployment & DevOps Guide](docs/DEPLOYMENT.md)
- [Security & Testing Guide](docs/SECURITY_AND_TESTING.md)
