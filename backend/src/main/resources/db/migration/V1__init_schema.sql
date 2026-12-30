-- =====================================================================
-- SB CONSTRUCTIONS ENTERPRISE PLATFORM - V1 INITIAL SCHEMA (POSTGRESQL)
-- Normalized relational schema with UUID PKs, FKs, indexes & audit cols
-- =====================================================================

CREATE TABLE roles (
    id UUID PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE,
    description VARCHAR(200)
);

CREATE TABLE users (
    id UUID PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(30),
    password_hash VARCHAR(255) NOT NULL,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE password_reset_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(120) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE customers (
    id UUID PRIMARY KEY,
    user_id UUID UNIQUE REFERENCES users(id) ON DELETE SET NULL,
    customer_code VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    address VARCHAR(400),
    city VARCHAR(80),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    notes VARCHAR(1000),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE employees (
    id UUID PRIMARY KEY,
    employee_code VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    address VARCHAR(400),
    designation VARCHAR(60) NOT NULL,
    department VARCHAR(80) NOT NULL,
    joining_date DATE NOT NULL,
    salary NUMERIC(14, 2) NOT NULL,
    profile_image_url VARCHAR(500),
    work_history VARCHAR(1500),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE services (
    id UUID PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    title VARCHAR(140) NOT NULL,
    category VARCHAR(80) NOT NULL,
    short_description VARCHAR(400) NOT NULL,
    full_description VARCHAR(2500) NOT NULL,
    image_url VARCHAR(500),
    starting_price_label VARCHAR(80),
    display_order INTEGER NOT NULL DEFAULT 0,
    published BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE enquiries (
    id UUID PRIMARY KEY,
    enquiry_code VARCHAR(30) NOT NULL UNIQUE,
    customer_id UUID REFERENCES customers(id) ON DELETE SET NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    service_type VARCHAR(100) NOT NULL,
    project_location VARCHAR(200),
    estimated_budget VARCHAR(80),
    message VARCHAR(2000) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'NEW',
    assigned_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    follow_up_date DATE,
    internal_notes VARCHAR(1500),
    converted_project_id UUID,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE projects (
    id UUID PRIMARY KEY,
    project_code VARCHAR(30) NOT NULL UNIQUE,
    title VARCHAR(180) NOT NULL,
    category VARCHAR(80) NOT NULL,
    customer_id UUID NOT NULL REFERENCES customers(id),
    location VARCHAR(220) NOT NULL,
    description VARCHAR(2000),
    budget NUMERIC(14, 2) NOT NULL,
    start_date DATE,
    target_end_date DATE,
    current_stage VARCHAR(80) NOT NULL DEFAULT 'Initial Enquiry',
    progress_percent INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANNING',
    internal_notes VARCHAR(2000),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE project_assignments (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    role_on_project VARCHAR(80) NOT NULL,
    assigned_at TIMESTAMP NOT NULL,
    UNIQUE (project_id, employee_id)
);

CREATE TABLE project_milestones (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    stage_order INTEGER NOT NULL,
    stage_name VARCHAR(100) NOT NULL,
    description VARCHAR(600),
    due_date DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    progress_percent INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE project_updates (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    title VARCHAR(180) NOT NULL,
    content VARCHAR(2000) NOT NULL,
    photo_url VARCHAR(500),
    customer_visible BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE project_documents (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    title VARCHAR(180) NOT NULL,
    category VARCHAR(60) NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(120) NOT NULL,
    file_size BIGINT NOT NULL,
    shared_with_customer BOOLEAN NOT NULL DEFAULT FALSE,
    uploaded_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE architectural_designs (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    title VARCHAR(180) NOT NULL,
    design_type VARCHAR(60) NOT NULL,
    version_number INTEGER NOT NULL DEFAULT 1,
    approval_status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    review_comment VARCHAR(1000),
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(120) NOT NULL,
    file_size BIGINT NOT NULL,
    shared_with_customer BOOLEAN NOT NULL DEFAULT FALSE,
    uploaded_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE quotations (
    id UUID PRIMARY KEY,
    quotation_number VARCHAR(40) NOT NULL UNIQUE,
    customer_id UUID NOT NULL REFERENCES customers(id),
    project_id UUID REFERENCES projects(id) ON DELETE SET NULL,
    title VARCHAR(180) NOT NULL,
    subtotal NUMERIC(14, 2) NOT NULL,
    discount_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,
    gst_percent NUMERIC(5, 2) NOT NULL DEFAULT 18.00,
    gst_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,
    total_amount NUMERIC(14, 2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    valid_until DATE,
    notes VARCHAR(1200),
    customer_remarks VARCHAR(800),
    shared_with_customer BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE quotation_items (
    id UUID PRIMARY KEY,
    quotation_id UUID NOT NULL REFERENCES quotations(id) ON DELETE CASCADE,
    item_type VARCHAR(40) NOT NULL,
    description VARCHAR(300) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    quantity NUMERIC(12, 2) NOT NULL,
    unit_price NUMERIC(14, 2) NOT NULL,
    line_total NUMERIC(14, 2) NOT NULL
);

CREATE TABLE invoices (
    id UUID PRIMARY KEY,
    invoice_number VARCHAR(40) NOT NULL UNIQUE,
    customer_id UUID NOT NULL REFERENCES customers(id),
    project_id UUID REFERENCES projects(id) ON DELETE SET NULL,
    title VARCHAR(180) NOT NULL,
    subtotal NUMERIC(14, 2) NOT NULL,
    gst_percent NUMERIC(5, 2) NOT NULL DEFAULT 18.00,
    gst_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,
    total_amount NUMERIC(14, 2) NOT NULL,
    paid_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ISSUED',
    due_date DATE,
    notes VARCHAR(1000),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE invoice_items (
    id UUID PRIMARY KEY,
    invoice_id UUID NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    description VARCHAR(300) NOT NULL,
    quantity NUMERIC(12, 2) NOT NULL,
    unit_price NUMERIC(14, 2) NOT NULL,
    line_total NUMERIC(14, 2) NOT NULL
);

CREATE TABLE payments (
    id UUID PRIMARY KEY,
    payment_reference VARCHAR(60) NOT NULL UNIQUE,
    invoice_id UUID NOT NULL REFERENCES invoices(id),
    customer_id UUID NOT NULL REFERENCES customers(id),
    project_id UUID REFERENCES projects(id) ON DELETE SET NULL,
    amount NUMERIC(14, 2) NOT NULL,
    payment_method VARCHAR(40) NOT NULL,
    payment_date DATE NOT NULL,
    notes VARCHAR(600),
    recorded_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE expenses (
    id UUID PRIMARY KEY,
    project_id UUID REFERENCES projects(id) ON DELETE SET NULL,
    expense_category VARCHAR(50) NOT NULL,
    vendor_name VARCHAR(140),
    description VARCHAR(400) NOT NULL,
    amount NUMERIC(14, 2) NOT NULL,
    expense_date DATE NOT NULL,
    recorded_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE portfolio_projects (
    id UUID PRIMARY KEY,
    slug VARCHAR(120) NOT NULL UNIQUE,
    title VARCHAR(180) NOT NULL,
    category VARCHAR(80) NOT NULL,
    location VARCHAR(180) NOT NULL,
    description VARCHAR(2500) NOT NULL,
    highlights VARCHAR(1200),
    cover_image_url VARCHAR(500) NOT NULL,
    before_image_url VARCHAR(500),
    after_image_url VARCHAR(500),
    floor_plan_url VARCHAR(500),
    render_3d_url VARCHAR(500),
    area_sqft VARCHAR(60),
    project_status VARCHAR(40) NOT NULL DEFAULT 'COMPLETED',
    completion_date DATE,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    published BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE portfolio_images (
    id UUID PRIMARY KEY,
    portfolio_project_id UUID NOT NULL REFERENCES portfolio_projects(id) ON DELETE CASCADE,
    image_url VARCHAR(500) NOT NULL,
    caption VARCHAR(200),
    image_type VARCHAR(40) NOT NULL DEFAULT 'GALLERY',
    display_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE testimonials (
    id UUID PRIMARY KEY,
    client_name VARCHAR(120) NOT NULL,
    project_title VARCHAR(160),
    location VARCHAR(120),
    rating INTEGER NOT NULL DEFAULT 5,
    quote VARCHAR(1200) NOT NULL,
    published BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(800) NOT NULL,
    category VARCHAR(40) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE activity_logs (
    id UUID PRIMARY KEY,
    actor_email VARCHAR(160) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(80),
    details VARCHAR(1000),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE site_settings (
    setting_key VARCHAR(80) PRIMARY KEY,
    setting_value VARCHAR(2000) NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Indexes for high-frequency lookups
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_customers_user_id ON customers(user_id);
CREATE INDEX idx_employees_designation ON employees(designation);
CREATE INDEX idx_enquiries_status ON enquiries(status);
CREATE INDEX idx_projects_customer_id ON projects(customer_id);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_milestones_project_id ON project_milestones(project_id);
CREATE INDEX idx_designs_project_id ON architectural_designs(project_id);
CREATE INDEX idx_quotations_customer_id ON quotations(customer_id);
CREATE INDEX idx_invoices_customer_id ON invoices(customer_id);
CREATE INDEX idx_payments_customer_id ON payments(customer_id);
CREATE INDEX idx_expenses_project_id ON expenses(project_id);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_activity_logs_created_at ON activity_logs(created_at);
