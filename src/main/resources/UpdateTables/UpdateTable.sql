ALTER TABLE patient DROP CONSTRAINT IF EXISTS patient_assigned_doctor_fkey;

ALTER TABLE patient ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE consultation ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE therapy ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE appointment ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE case_sheet ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE follow_ups ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE package ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE package_therapy ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE therapy_assignment ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE therapy_assignment ADD COLUMN IF NOT EXISTS assigned_time TIME DEFAULT CURRENT_TIME;
ALTER TABLE therapy_session ADD COLUMN IF NOT EXISTS user_id UUID;
ALTER TABLE therapy_session ADD COLUMN IF NOT EXISTS session_time TIME DEFAULT CURRENT_TIME;

-- Fix incorrect foreign keys that reference users(id) instead of doctor(uuid)
ALTER TABLE consultation DROP CONSTRAINT IF EXISTS consultation_doctor_id_fkey;
ALTER TABLE consultation ADD CONSTRAINT consultation_doctor_id_fkey FOREIGN KEY (doctor_id) REFERENCES doctor(uuid) ON DELETE SET NULL;

ALTER TABLE follow_ups DROP CONSTRAINT IF EXISTS follow_ups_doctor_id_fkey;
ALTER TABLE follow_ups ADD CONSTRAINT follow_ups_doctor_id_fkey FOREIGN KEY (doctor_id) REFERENCES doctor(uuid) ON DELETE SET NULL;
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
