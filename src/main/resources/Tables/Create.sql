CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS roles (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(255),
    user_id UUID,
    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS screens (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    screen_name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(255),

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS permissions (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    permission_name VARCHAR(255) NOT NULL,
    screen_id UUID REFERENCES screens(uuid) ON DELETE CASCADE,
    description VARCHAR(255),
    role_id UUID REFERENCES roles(uuid) ON DELETE CASCADE,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS role_permissions_mapping (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_id UUID NOT NULL REFERENCES roles(uuid) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(uuid) ON DELETE CASCADE,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(50),
    password VARCHAR(255) NOT NULL,
    role_id UUID REFERENCES roles(uuid) ON DELETE SET NULL,
    photo VARCHAR(255),
    active BOOLEAN DEFAULT true,
    reset_token VARCHAR(255),
    reset_token_expiry TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS doctor (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID UNIQUE NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    speciality VARCHAR(255),
    degree VARCHAR(255),
    experience VARCHAR(100),
    fees NUMERIC(10,2),
    salary NUMERIC(10,2),
    address1 VARCHAR(255),
    address2 VARCHAR(255),
    about TEXT,

    available BOOLEAN DEFAULT true,
    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS patient (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id VARCHAR(100),
    id_number VARCHAR(100) UNIQUE,
    registration_date DATE DEFAULT CURRENT_DATE,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone_number VARCHAR(20),
    date_of_birth DATE,
    age INTEGER,
    gender VARCHAR(50),
    occupation VARCHAR(255),
    address TEXT,
    lead_source VARCHAR(255),
    assigned_doctor UUID,
    reasons TEXT,
    number_of_sessions INTEGER,
    follow_up_interval INTEGER,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS appointment (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL REFERENCES patient(uuid) ON DELETE CASCADE,
    doctor_id UUID NOT NULL REFERENCES doctor(uuid) ON DELETE CASCADE,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'SCHEDULED',
    cancel_reason TEXT,
    delete_reason TEXT,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS case_sheet (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL REFERENCES patient(uuid),
    visit_date DATE DEFAULT CURRENT_DATE,

    present_complaints TEXT,

    height NUMERIC(5,2),
    weight NUMERIC(5,2),
    blood_pressure VARCHAR(50),
    heart_rate INTEGER,
    respiratory_rate INTEGER,
    temperature NUMERIC(4,1),

    obg_history TEXT,

    appetite VARCHAR(100),
    sleep VARCHAR(100),
    bowel VARCHAR(100),
    micturition VARCHAR(100),
    thirst VARCHAR(100),
    addiction VARCHAR(255),

    gpe TEXT,
    systemic_examination TEXT,
    general_diagnosis TEXT,

    pulse_lu VARCHAR(255),
    pulse_li VARCHAR(255),
    pulse_st VARCHAR(255),
    pulse_sp VARCHAR(255),
    pulse_tw VARCHAR(255),
    pulse_pc VARCHAR(255),
    pulse_ht VARCHAR(255),
    pulse_si VARCHAR(255),
    pulse_liv VARCHAR(255),
    pulse_gb VARCHAR(255),
    pulse_ub VARCHAR(255),
    pulse_kid VARCHAR(255),

    final_diagnosis TEXT,
    doctor_signature VARCHAR(255),

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS therapy (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL UNIQUE,
    duration INTEGER NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,

    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS package (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    package_name VARCHAR(255) NOT NULL UNIQUE,
    price NUMERIC(10,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,

    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS package_therapy (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    package_id UUID NOT NULL REFERENCES package(uuid) ON DELETE CASCADE,
    therapy_id UUID NOT NULL REFERENCES therapy(uuid) ON DELETE CASCADE,
    quantity INTEGER NOT NULL DEFAULT 1,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS follow_ups (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    due_date DATE NOT NULL,
    patient_id UUID NOT NULL REFERENCES patient(uuid) ON DELETE CASCADE,
    patient_name VARCHAR(255) NOT NULL,
    doctor_id UUID,
    doctor_name VARCHAR(255),
    type VARCHAR(100),
    priority VARCHAR(50) DEFAULT 'Medium',
    status VARCHAR(50) DEFAULT 'Pending',
    description TEXT,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS tasks (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    task_description TEXT NOT NULL,
    priority VARCHAR(50) NOT NULL DEFAULT 'Medium',
    status VARCHAR(50) NOT NULL DEFAULT 'Pending',
    task_date DATE NOT NULL DEFAULT CURRENT_DATE,
    user_id UUID REFERENCES users(id),

    active BOOLEAN NOT NULL DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS consultation (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL REFERENCES patient(uuid) ON DELETE CASCADE,
    doctor_id UUID REFERENCES users(id),
    chief_complaint TEXT NOT NULL,
    hpi TEXT,
    observations TEXT NOT NULL,
    diagnosis VARCHAR(500) NOT NULL,
    treatment_plan TEXT NOT NULL,
    
    follow_up_needed BOOLEAN DEFAULT false,
    follow_up_date DATE,
    follow_up_type VARCHAR(100),
    priority VARCHAR(50),
    follow_up_notes TEXT,
    
    status VARCHAR(50) DEFAULT 'Draft',

    active BOOLEAN NOT NULL DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS therapy_assignment (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL REFERENCES patient(uuid) ON DELETE CASCADE,
    assignment_type VARCHAR(50) NOT NULL,
    therapy_id UUID REFERENCES therapy(uuid) ON DELETE SET NULL,
    package_id UUID REFERENCES package(uuid) ON DELETE SET NULL,
    assigned_date DATE DEFAULT CURRENT_DATE,
    status VARCHAR(50) DEFAULT 'Active',

    active BOOLEAN NOT NULL DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS therapy_session (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL REFERENCES patient(uuid) ON DELETE CASCADE,
    therapy_assignment_id UUID NOT NULL REFERENCES therapy_assignment(uuid) ON DELETE CASCADE,
    therapy_id UUID NOT NULL REFERENCES therapy(uuid) ON DELETE CASCADE,
    session_number INTEGER NOT NULL,
    session_date DATE,
    status VARCHAR(50) DEFAULT 'Pending',
    remarks TEXT,

    active BOOLEAN NOT NULL DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS notifications (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(100) DEFAULT 'FOLLOW_UP_REMINDER',
    reference_id UUID,
    due_date DATE,
    is_read BOOLEAN DEFAULT false,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE follow_ups ADD COLUMN IF NOT EXISTS doctor_id UUID;
ALTER TABLE follow_ups ADD COLUMN IF NOT EXISTS doctor_name VARCHAR(255);
ALTER TABLE patient ADD COLUMN IF NOT EXISTS number_of_sessions INTEGER;
ALTER TABLE patient ADD COLUMN IF NOT EXISTS follow_up_interval INTEGER;
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS salary NUMERIC(10,2);

CREATE TABLE IF NOT EXISTS incentive_config (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL REFERENCES doctor(uuid) ON DELETE CASCADE,
    target_amount NUMERIC(12,2) NOT NULL,
    incentive_percentage NUMERIC(5,2) NOT NULL,
    effective_date DATE NOT NULL,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS incentive_approval (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL REFERENCES doctor(uuid) ON DELETE CASCADE,
    period VARCHAR(50) NOT NULL,
    total_revenue NUMERIC(12,2) NOT NULL DEFAULT 0.00,
    target_amount NUMERIC(12,2) NOT NULL DEFAULT 0.00,
    incentive_percentage NUMERIC(5,2) DEFAULT 0.00,
    calculated_incentive NUMERIC(12,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    remarks TEXT,
    action_by UUID,
    action_date TIMESTAMP,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS social_submission (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL REFERENCES doctor(uuid) ON DELETE CASCADE,
    content_type VARCHAR(100) NOT NULL, -- e.g. 'Article', 'Video', 'Testimonial', 'Post'
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    content_caption TEXT NOT NULL,
    url_link TEXT,
    link_description TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'Pending', -- 'Pending', 'Approved', 'Rejected'
    rejection_reason TEXT,
    submission_date DATE DEFAULT CURRENT_DATE,
    reviewed_by UUID,
    reviewed_at TIMESTAMP,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE doctor ADD COLUMN IF NOT EXISTS name VARCHAR(255);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS email VARCHAR(255);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS phone VARCHAR(50);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS photo VARCHAR(255);
ALTER TABLE doctor ADD COLUMN IF NOT EXISTS salary NUMERIC(10,2);

CREATE TABLE IF NOT EXISTS daily_report (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_date DATE NOT NULL,
    doctor_id UUID REFERENCES doctor(uuid) ON DELETE SET NULL,
    doctors_submitted INTEGER DEFAULT 0,
    total_patients INTEGER DEFAULT 0,
    total_consultations INTEGER DEFAULT 0,
    total_therapies INTEGER DEFAULT 0,
    total_follow_ups INTEGER DEFAULT 0,
    total_social INTEGER DEFAULT 0,
    total_box_cash NUMERIC(12,2) DEFAULT 0.00,
    status VARCHAR(50) DEFAULT 'Pending Review',
    summary TEXT,
    reviewed_by UUID,
    reviewed_at TIMESTAMP,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS payroll (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL REFERENCES doctor(uuid) ON DELETE CASCADE,
    period VARCHAR(50) NOT NULL,
    base_salary NUMERIC(12,2) DEFAULT 0.00,
    total_incentive NUMERIC(12,2) DEFAULT 0.00,
    gross_earnings NUMERIC(12,2) DEFAULT 0.00,
    
    consultation_revenue NUMERIC(12,2) DEFAULT 0.00,
    consultation_incentive NUMERIC(12,2) DEFAULT 0.00,
    treatment_revenue NUMERIC(12,2) DEFAULT 0.00,
    treatment_incentive NUMERIC(12,2) DEFAULT 0.00,
    package_revenue NUMERIC(12,2) DEFAULT 0.00,
    package_incentive NUMERIC(12,2) DEFAULT 0.00,
    total_revenue_incentive NUMERIC(12,2) DEFAULT 0.00,
    
    follow_up_count INTEGER DEFAULT 0,
    follow_up_incentive NUMERIC(12,2) DEFAULT 0.00,
    social_count INTEGER DEFAULT 0,
    social_incentive NUMERIC(12,2) DEFAULT 0.00,
    total_activity_incentive NUMERIC(12,2) DEFAULT 0.00,
    
    status VARCHAR(50) DEFAULT 'Pending Review',
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    generated_by VARCHAR(255) DEFAULT 'System',

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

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







