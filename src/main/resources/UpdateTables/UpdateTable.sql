-- Doctor table fixes
ALTER TABLE doctor ALTER COLUMN user_id DROP NOT NULL;
ALTER TABLE doctor DROP CONSTRAINT IF EXISTS doctor_user_id_key;
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS name VARCHAR(255);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS email VARCHAR(255);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS phone VARCHAR(50);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS photo VARCHAR(255);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS salary NUMERIC(10,2);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS created_by UUID;
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS modified_by UUID;
ALTER TABLE patient ADD COLUMN IF NOT EXISTS user_id UUID;


-- Backfill doctor details from users if missing
UPDATE doctor d
SET name = COALESCE(d.name, u.name),
    email = COALESCE(d.email, u.email),
    phone = COALESCE(d.phone, u.phone),
    photo = COALESCE(d.photo, u.photo)
FROM users u
WHERE d.user_id = u.id AND (d.name IS NULL OR d.email IS NULL OR d.phone IS NULL);

-- Patient table fixes
ALTER TABLE patient ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE patient ADD COLUMN IF NOT EXISTS created_by UUID;
ALTER TABLE patient ADD COLUMN IF NOT EXISTS modified_by UUID;
ALTER TABLE patient ALTER COLUMN phone_number TYPE VARCHAR(50);
ALTER TABLE patient DROP CONSTRAINT IF EXISTS patient_phone_number_key;
ALTER TABLE patient DROP CONSTRAINT IF EXISTS patient_email_key;

-- Roles table user_id
ALTER TABLE roles ADD COLUMN IF NOT EXISTS user_id UUID;

-- Indexes for per-user duplicate checking
CREATE INDEX IF NOT EXISTS idx_patient_user_email ON patient (user_id, LOWER(email)) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_patient_user_phone ON patient (user_id, phone_number) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_doctor_created_by_email ON doctor (created_by, LOWER(email)) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_doctor_created_by_phone ON doctor (created_by, phone) WHERE is_delete = false;

ALTER TABLE patient DROP CONSTRAINT IF EXISTS patient_assigned_doctor_fkey;

ALTER TABLE patient ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE consultation ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE therapy ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE appointment ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE case_sheet ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE follow_ups ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE follow_ups ADD COLUMN IF NOT EXISTS description TEXT;
ALTER TABLE package ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE package_therapy ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE therapy_assignment ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE therapy_assignment ADD COLUMN IF NOT EXISTS assigned_time TIME DEFAULT CURRENT_TIME;
ALTER TABLE therapy_assignment ADD COLUMN IF NOT EXISTS doctor_fees NUMERIC(10,2) DEFAULT 0.00;
ALTER TABLE therapy_assignment ADD COLUMN IF NOT EXISTS medicine_id UUID;
ALTER TABLE therapy_assignment ADD COLUMN IF NOT EXISTS medicine_quantity INTEGER DEFAULT 0;
ALTER TABLE therapy_assignment ADD COLUMN IF NOT EXISTS medicine_price NUMERIC(10,2) DEFAULT 0.00;
ALTER TABLE therapy_session ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE therapy_session ADD COLUMN IF NOT EXISTS session_time TIME DEFAULT CURRENT_TIME;

-- Fix incorrect foreign keys that reference users(id) instead of doctor(uuid)
ALTER TABLE consultation DROP CONSTRAINT IF EXISTS consultation_doctor_id_fkey;
ALTER TABLE consultation ADD CONSTRAINT consultation_doctor_id_fkey FOREIGN KEY (doctor_id) REFERENCES doctor(uuid) ON DELETE SET NULL;

ALTER TABLE follow_ups DROP CONSTRAINT IF EXISTS follow_ups_doctor_id_fkey;
-- ALTER TABLE follow_ups ADD CONSTRAINT follow_ups_doctor_id_fkey FOREIGN KEY (doctor_id) REFERENCES doctor(uuid) ON DELETE SET NULL;
-- Invoices
CREATE TABLE IF NOT EXISTS invoices (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL REFERENCES patient(uuid),
    invoice_number VARCHAR(255) NOT NULL UNIQUE,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    tax DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    discount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    amount_paid DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    notes TEXT,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    user_id UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Payments
CREATE TABLE IF NOT EXISTS payments (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_id UUID NOT NULL REFERENCES invoices(uuid),
    patient_id UUID NOT NULL REFERENCES patient(uuid),
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL, -- e.g., CASH, CARD, UPI, BANK_TRANSFER
    transaction_id VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'COMPLETED', -- COMPLETED, PENDING, FAILED
    notes TEXT,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    user_id UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Backfill follow_ups doctor from consultation or patient
UPDATE follow_ups f
SET doctor_id = COALESCE(f.doctor_id, c.doctor_id, p.assigned_doctor),
    doctor_name = COALESCE(f.doctor_name, d.name, u.name, 'Doctor')
FROM patient p
LEFT JOIN doctor d ON d.uuid = p.assigned_doctor OR d.user_id = p.assigned_doctor
LEFT JOIN users u ON u.id = p.assigned_doctor OR u.id = d.user_id
LEFT JOIN (
    SELECT DISTINCT ON (patient_id) patient_id, doctor_id 
    FROM consultation 
    WHERE is_delete = false AND doctor_id IS NOT NULL 
    ORDER BY patient_id, created_at DESC
) c ON c.patient_id = p.uuid
WHERE f.patient_id = p.uuid 
  AND (f.doctor_name IS NULL OR f.doctor_name = '' OR f.doctor_id IS NULL);

-- Patient table new columns
ALTER TABLE patient ADD COLUMN IF NOT EXISTS patient_id VARCHAR(100);
ALTER TABLE patient ADD COLUMN IF NOT EXISTS age INTEGER;

-- Case sheet table new columns
ALTER TABLE case_sheet ADD COLUMN IF NOT EXISTS general_diagnosis TEXT;

-- Website Appointment Enquiries
CREATE TABLE IF NOT EXISTS website_appointment_enquiries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    phone_number VARCHAR(50) NOT NULL,
    appointment_date DATE NOT NULL,
    preferred_time VARCHAR(50) NOT NULL,
    service VARCHAR(100) NOT NULL,
    message TEXT,
    source VARCHAR(50) NOT NULL DEFAULT 'WEBSITE',
    status VARCHAR(50) NOT NULL DEFAULT 'NEW',
    whatsapp_status VARCHAR(50) NOT NULL DEFAULT 'NOT_VERIFIED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_website_enquiries_status ON website_appointment_enquiries(status);
CREATE INDEX IF NOT EXISTS idx_website_enquiries_created_at ON website_appointment_enquiries(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_website_enquiries_phone ON website_appointment_enquiries(phone_number);

-- ============================================================================
-- MEDICINE INVENTORY & MANAGEMENT MODULE
-- ============================================================================

CREATE TABLE IF NOT EXISTS medicine_category (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID
);

CREATE TABLE IF NOT EXISTS medicine (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    medicine_name VARCHAR(255) NOT NULL,
    generic_name VARCHAR(255),
    category VARCHAR(100),
    brand_name VARCHAR(255),
    manufacturer VARCHAR(255),
    description TEXT,
    unit VARCHAR(50) NOT NULL,
    purchase_price DECIMAL(12, 2) DEFAULT 0.00,
    selling_price DECIMAL(12, 2) DEFAULT 0.00,
    minimum_stock_level INTEGER DEFAULT 10,
    max_stock INTEGER DEFAULT 0,
    stock INTEGER DEFAULT 0,
    total_stock INTEGER DEFAULT 0,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID
);

CREATE INDEX IF NOT EXISTS idx_medicine_name ON medicine(medicine_name);
CREATE INDEX IF NOT EXISTS idx_medicine_active ON medicine(active, is_delete);

CREATE TABLE IF NOT EXISTS medicine_batch (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    medicine_id UUID NOT NULL REFERENCES medicine(uuid),
    batch_number VARCHAR(100) NOT NULL,
    expiry_date DATE NOT NULL,
    manufacturing_date DATE,
    purchase_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    selling_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    initial_quantity INTEGER NOT NULL DEFAULT 0,
    available_quantity INTEGER NOT NULL DEFAULT 0,
    supplier_name VARCHAR(255),
    purchase_reference VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID
);

CREATE INDEX IF NOT EXISTS idx_batch_medicine ON medicine_batch(medicine_id, is_delete);
CREATE INDEX IF NOT EXISTS idx_batch_expiry ON medicine_batch(expiry_date);
CREATE INDEX IF NOT EXISTS idx_batch_available_qty ON medicine_batch(available_quantity);

CREATE TABLE IF NOT EXISTS medicine_stock_movement (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    medicine_id UUID NOT NULL REFERENCES medicine(uuid),
    batch_id UUID REFERENCES medicine_batch(uuid),
    movement_type VARCHAR(50) NOT NULL, -- PURCHASE, PATIENT_ISSUE, DAMAGE, EXPIRY, MANUAL_ADJUSTMENT
    quantity INTEGER NOT NULL,
    balance_after INTEGER NOT NULL,
    unit_price DECIMAL(12, 2),
    reference_id UUID,
    reference_type VARCHAR(50),
    reason TEXT,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID
);

CREATE INDEX IF NOT EXISTS idx_movement_medicine ON medicine_stock_movement(medicine_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_movement_type ON medicine_stock_movement(movement_type);

CREATE TABLE IF NOT EXISTS medicine_purchase (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_name VARCHAR(255),
    invoice_number VARCHAR(255) NOT NULL,
    purchase_date DATE NOT NULL,
    subtotal DECIMAL(12, 2) DEFAULT 0.00,
    tax DECIMAL(12, 2) DEFAULT 0.00,
    discount DECIMAL(12, 2) DEFAULT 0.00,
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    payment_status VARCHAR(50) DEFAULT 'PAID',
    notes TEXT,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID
);

CREATE INDEX IF NOT EXISTS idx_purchase_invoice ON medicine_purchase(invoice_number);

CREATE TABLE IF NOT EXISTS medicine_purchase_item (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    purchase_id UUID NOT NULL REFERENCES medicine_purchase(uuid),
    medicine_id UUID NOT NULL REFERENCES medicine(uuid),
    batch_number VARCHAR(100) NOT NULL,
    expiry_date DATE NOT NULL,
    manufacturing_date DATE,
    quantity INTEGER NOT NULL,
    purchase_price DECIMAL(12, 2) NOT NULL,
    selling_price DECIMAL(12, 2) NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID
);

CREATE TABLE IF NOT EXISTS patient_medicine_issue (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    issue_number VARCHAR(100) NOT NULL UNIQUE,
    patient_id UUID NOT NULL REFERENCES patient(uuid),
    consultation_id UUID REFERENCES consultation(uuid),
    invoice_id UUID REFERENCES invoices(uuid),
    issue_date DATE NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total_cogs DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(50) DEFAULT 'COMPLETED',
    notes TEXT,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID
);

CREATE INDEX IF NOT EXISTS idx_issue_patient ON patient_medicine_issue(patient_id);
CREATE INDEX IF NOT EXISTS idx_issue_date ON patient_medicine_issue(issue_date);

CREATE TABLE IF NOT EXISTS patient_medicine_issue_item (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    issue_id UUID NOT NULL REFERENCES patient_medicine_issue(uuid),
    medicine_id UUID NOT NULL REFERENCES medicine(uuid),
    batch_id UUID REFERENCES medicine_batch(uuid),
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    cost_price DECIMAL(12, 2) NOT NULL,
    total_price DECIMAL(12, 2) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID
);

ALTER TABLE medicine ADD COLUMN IF NOT EXISTS stock INTEGER DEFAULT 0;
ALTER TABLE medicine ADD COLUMN IF NOT EXISTS total_stock INTEGER DEFAULT 0;
ALTER TABLE medicine ADD COLUMN IF NOT EXISTS max_stock INTEGER DEFAULT 0;
UPDATE medicine SET total_stock = COALESCE(stock, 0) WHERE total_stock = 0 AND COALESCE(stock, 0) > 0;
UPDATE medicine SET stock = COALESCE(total_stock, 0) WHERE stock = 0 AND COALESCE(total_stock, 0) > 0;
UPDATE medicine SET max_stock = GREATEST(COALESCE(total_stock, 0), COALESCE(stock, 0)) WHERE COALESCE(max_stock, 0) = 0 AND GREATEST(COALESCE(total_stock, 0), COALESCE(stock, 0)) > 0;
ALTER TABLE patient_medicine_issue_item ALTER COLUMN batch_id DROP NOT NULL;

-- ============================================================================
-- PERFORMANCE INDEXES FOR FAST DASHBOARD, LIST, AND REVENUE QUERIES
-- ============================================================================
CREATE INDEX IF NOT EXISTS idx_patient_created_at ON patient(created_at DESC) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_patient_assigned_doctor ON patient(assigned_doctor) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_appointment_doctor_date ON appointment(doctor_id, appointment_date) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_consultation_patient ON consultation(patient_id, created_at DESC) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_consultation_doctor ON consultation(doctor_id, created_at DESC) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_invoices_patient_date ON invoices(patient_id, issue_date DESC) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_invoices_issue_date ON invoices(issue_date) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_payments_invoice_date ON payments(invoice_id, payment_date) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_follow_ups_due_date ON follow_ups(due_date ASC) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_therapy_session_patient ON therapy_session(patient_id, session_date DESC) WHERE is_delete = false;
CREATE INDEX IF NOT EXISTS idx_therapy_assignment_patient ON therapy_assignment(patient_id, assigned_date DESC) WHERE is_delete = false;





