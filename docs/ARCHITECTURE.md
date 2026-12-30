# System Architecture — SB Constructions Platform

## Modular Monolith Architecture
The backend (`com.sbconstructions`) follows strict layered separation:
- **Controller Layer (`/api/v1/auth`, `/api/v1/public`, `/api/v1/customer`, `/api/v1/admin`)** — DTO-only request/response boundaries with Bean Validation (`@Valid`) and OpenAPI 3 documentation.
- **Security Layer** — `AuthRateLimitFilter` → `JwtAuthenticationFilter` → Spring Security `SecurityFilterChain` + `@EnableMethodSecurity` (`@PreAuthorize`).
- **Service Layer** — Transaction boundaries (`@Transactional`), `BigDecimal` financial calculations (`RoundingMode.HALF_UP`), 22-stage lifecycle automation, OpenPDF generation, CSV reporting, secure file storage, and audit/notification dispatch.
- **Repository & Entity Layer** — Spring Data JPA with UUID primary keys, Flyway-validated schema (`hibernate.ddl-auto=validate`), soft deletes, and indexed foreign keys.

## 22-Stage Construction Lifecycle
1. Initial Enquiry → 2. Customer Consultation → 3. Site Inspection → 4. Requirement Gathering → 5. Architectural Planning → 6. 2D Design → 7. 3D Visualization → 8. Design Approval → 9. Cost Estimation → 10. Quotation → 11. Contract Agreement → 12. Site Preparation → 13. Foundation → 14. Structural Work → 15. Brickwork → 16. Roofing → 17. Electrical Work → 18. Plumbing → 19. Interior Design → 20. Painting and Finishing → 21. Quality Inspection → 22. Final Handover.
