# Database ER Diagram & Flyway Migrations

All schema changes are versioned via Flyway (`backend/src/main/resources/db/migration/V1__init_schema.sql`) and validated by Hibernate (`ddl-auto: validate`).

```mermaid
erDiagram
    users ||--o{ user_roles : has
    roles ||--o{ user_roles : assigned
    users ||--o{ refresh_tokens : issues
    users ||--o{ password_reset_tokens : requests
    users ||--o| customers : links
    users ||--o{ notifications : receives
    customers ||--o{ enquiries : submits
    customers ||--o{ projects : owns
    customers ||--o{ quotations : receives
    customers ||--o{ invoices : billed
    customers ||--o{ payments : pays
    employees ||--o{ project_assignments : assigned
    projects ||--o{ project_assignments : staffed_by
    projects ||--o{ project_milestones : tracks_22_stages
    projects ||--o{ project_updates : logs
    projects ||--o{ project_documents : stores
    projects ||--o{ architectural_designs : versions
    projects ||--o{ expenses : incurs
    quotations ||--o{ quotation_items : line_items
    invoices ||--o{ invoice_items : line_items
    invoices ||--o{ payments : settled_by
    portfolio_projects ||--o{ portfolio_images : gallery
```
