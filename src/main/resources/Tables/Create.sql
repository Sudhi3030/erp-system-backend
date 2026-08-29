CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(50),
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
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
    id_number VARCHAR(100) UNIQUE,
    registration_date DATE DEFAULT CURRENT_DATE,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone_number VARCHAR(20),
    date_of_birth DATE,
    gender VARCHAR(50),
    occupation VARCHAR(255),
    address TEXT,
    lead_source VARCHAR(255),
    assigned_doctor UUID REFERENCES users(id),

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

CREATE TABLE IF NOT EXISTS roles (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(255),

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
