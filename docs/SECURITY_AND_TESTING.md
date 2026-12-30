# Security & Quality Documentation

- **Password Hashing:** BCrypt (strength 12).
- **JWT Access + Refresh Rotation:** Short-lived signed HMAC-SHA256 JWT access tokens paired with SHA-256 hashed refresh tokens rotated on every refresh and revoked on logout.
- **Authentication Rate Limiting:** Per-IP sliding window limit on `/api/v1/auth/**` returning HTTP `429 Too Many Requests`.
- **Financial Integrity:** All quotation, discount, GST, invoice, payment, and expense calculations use `java.math.BigDecimal` with `RoundingMode.HALF_UP`.
- **Zero Entity Exposure:** Every REST controller exchanges immutable Java record DTOs.
- **Zero Public Leakage:** Employee salaries, private customer records, and project `internalNotes` are strictly excluded from public and customer responses.
