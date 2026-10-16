-- ============================================================================
-- MASTER DATA INITIALIZATION SCRIPT
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ----------------------------------------------------------------------------
-- 1. ROLES
-- ----------------------------------------------------------------------------
INSERT INTO roles (uuid, role_name, description, active, is_delete, created_at, modified_at)
VALUES 
    ('7c6757c9-78f7-4977-a8d4-f1b708c56135', 'ADMIN', 'Administrator Role', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('9f19a4f1-dc56-413b-8a3a-1dc7a7851df0', 'DOCTOR', 'Doctor Role', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('fee197be-d08b-4e97-85a5-4dac38735752', 'RECEPTIONIST', 'Receptionist Role', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (uuid) DO UPDATE 
SET role_name = EXCLUDED.role_name,
    description = EXCLUDED.description,
    active = EXCLUDED.active,
    is_delete = EXCLUDED.is_delete,
    modified_at = CURRENT_TIMESTAMP;

-- ----------------------------------------------------------------------------
-- 2. SCREENS
-- ----------------------------------------------------------------------------
INSERT INTO screens (uuid, screen_name, description, active, is_delete, created_at, modified_at)
VALUES
    ('56293502-11e8-41da-9b56-c7875f03e9a6', 'Dashboard', 'Main dashboard overview', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('c0486834-d922-4afe-8cb4-f82093304753', 'Patients', 'Patient management screen', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('c8a755f0-327a-402c-994a-0897763bf17e', 'Doctors', 'Doctor management screen', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('e6ab3648-ec91-443e-978b-1f81a837c9fd', 'Appointments', 'Appointment scheduling and tracking', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('003991b1-43e2-4295-992d-a8a4f6998bf0', 'Users', 'User and role management', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (screen_name) DO UPDATE
SET description = EXCLUDED.description,
    active = EXCLUDED.active,
    is_delete = EXCLUDED.is_delete,
    modified_at = CURRENT_TIMESTAMP;

-- ----------------------------------------------------------------------------
-- 3. PERMISSIONS
-- ----------------------------------------------------------------------------
INSERT INTO permissions (uuid, permission_name, screen_id, description, active, is_delete, created_at, modified_at)
VALUES
    ('6bc1b02c-4735-4ed6-815c-2332994a8f57', 'READ', '56293502-11e8-41da-9b56-c7875f03e9a6', 'View dashboard metrics', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('272d750e-fb94-493a-a3e4-a14acd4773c3', 'CREATE', 'c0486834-d922-4afe-8cb4-f82093304753', 'Add new patients', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('80a80078-1b38-4d05-bece-5e6be881d446', 'READ', 'c0486834-d922-4afe-8cb4-f82093304753', 'View patient list and details', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('ca15881f-b089-42a7-a541-4e104108524b', 'UPDATE', 'c0486834-d922-4afe-8cb4-f82093304753', 'Edit patient information', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('710101b8-fcba-40d4-a417-ca3181d6c12f', 'DELETE', 'c0486834-d922-4afe-8cb4-f82093304753', 'Delete patients', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('a39a6e11-2d4c-4d02-a6c9-1808142f4864', 'CREATE', 'c8a755f0-327a-402c-994a-0897763bf17e', 'Add new doctors', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('83d34ed6-1aa2-44d7-9b04-fc282a7e7ce8', 'READ', 'c8a755f0-327a-402c-994a-0897763bf17e', 'View doctor list and details', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('49540024-8cc9-4b51-8809-946959db4170', 'UPDATE', 'c8a755f0-327a-402c-994a-0897763bf17e', 'Edit doctor information', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('a79d3f0b-c648-4aed-83ea-609723401d8f', 'DELETE', 'c8a755f0-327a-402c-994a-0897763bf17e', 'Delete doctors', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('35afb45b-be6b-488f-9e1f-75151d7eeccd', 'CREATE', 'e6ab3648-ec91-443e-978b-1f81a837c9fd', 'Schedule appointments', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('037982eb-8262-47c0-aa0d-d0867b8cf57b', 'READ', 'e6ab3648-ec91-443e-978b-1f81a837c9fd', 'View appointments', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('a9accc5c-8334-401d-a6fb-73beabc13a8f', 'UPDATE', 'e6ab3648-ec91-443e-978b-1f81a837c9fd', 'Reschedule or modify appointments', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('e503f86d-4d84-40f2-a23d-fd0668ac2045', 'DELETE', 'e6ab3648-ec91-443e-978b-1f81a837c9fd', 'Cancel appointments', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('4c2efb39-dfed-457c-bc56-ef15652b2c4d', 'CREATE', '003991b1-43e2-4295-992d-a8a4f6998bf0', 'Add new users', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('3c4606f6-dc1c-45a6-b8b6-8b0377bac858', 'READ', '003991b1-43e2-4295-992d-a8a4f6998bf0', 'View users and roles', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('612ae730-7b7a-4eed-967a-a0087c2c4d6b', 'UPDATE', '003991b1-43e2-4295-992d-a8a4f6998bf0', 'Edit users and roles', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('a100701f-b8d0-4fea-86a4-90f0942df489', 'DELETE', '003991b1-43e2-4295-992d-a8a4f6998bf0', 'Deactivate users', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (uuid) DO NOTHING;

-- ----------------------------------------------------------------------------
-- 4. ROLE PERMISSION MAPPING (ADMIN: full permissions, DOCTOR: clinical permissions)
-- ----------------------------------------------------------------------------
INSERT INTO role_permissions_mapping (uuid, role_id, permission_id, active, is_delete, created_at, modified_at)
SELECT gen_random_uuid(), '7c6757c9-78f7-4977-a8d4-f1b708c56135', p.uuid, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM permissions p
WHERE NOT EXISTS (
    SELECT 1 FROM role_permissions_mapping rpm 
    WHERE rpm.role_id = '7c6757c9-78f7-4977-a8d4-f1b708c56135' AND rpm.permission_id = p.uuid
);

INSERT INTO role_permissions_mapping (uuid, role_id, permission_id, active, is_delete, created_at, modified_at)
SELECT gen_random_uuid(), '9f19a4f1-dc56-413b-8a3a-1dc7a7851df0', p.uuid, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM permissions p
WHERE p.uuid IN (
    '272d750e-fb94-493a-a3e4-a14acd4773c3',
    '35afb45b-be6b-488f-9e1f-75151d7eeccd',
    'a39a6e11-2d4c-4d02-a6c9-1808142f4864'
)
AND NOT EXISTS (
    SELECT 1 FROM role_permissions_mapping rpm
    WHERE rpm.role_id = '9f19a4f1-dc56-413b-8a3a-1dc7a7851df0' AND rpm.permission_id = p.uuid
);

-- ----------------------------------------------------------------------------
-- 5. USERS (ADMIN & DOCTOR)
-- ----------------------------------------------------------------------------
-- Admin: email: sudhiksha3030@gmail.com, username: Sudhiksha, password: Password@0112 (BCrypt hash)
INSERT INTO users (id, name, email, phone, password, role_id, active, created_at, updated_at)
VALUES (
    '031c1b2c-634a-4165-9477-20c4185ce887',
    'Sudhiksha',
    'sudhiksha3030@gmail.com',
    '8754500351',
    '$2a$10$hb0Z5Hab4Rxk4x.JgnPCUuJ6Qm9h3DGoXw4H/ndFVzWk20h2FJW92',
    '7c6757c9-78f7-4977-a8d4-f1b708c56135',
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
)
ON CONFLICT (email) DO UPDATE
SET name = EXCLUDED.name,
    password = EXCLUDED.password,
    role_id = EXCLUDED.role_id,
    active = true,
    updated_at = CURRENT_TIMESTAMP;

-- Doctor: email: sudhiksha2830@gmail.com, username: Navaneedhan, password: Password@0112 (BCrypt hash)
INSERT INTO users (id, name, email, phone, password, role_id, active, created_at, updated_at)
VALUES (
    'dba300f4-4900-4395-995e-42332fbe0b10',
    'Navaneedhan',
    'sudhiksha2830@gmail.com',
    '9677458950',
    '$2a$10$hb0Z5Hab4Rxk4x.JgnPCUuJ6Qm9h3DGoXw4H/ndFVzWk20h2FJW92',
    '9f19a4f1-dc56-413b-8a3a-1dc7a7851df0',
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
)
ON CONFLICT (email) DO UPDATE
SET name = EXCLUDED.name,
    password = EXCLUDED.password,
    role_id = EXCLUDED.role_id,
    active = true,
    updated_at = CURRENT_TIMESTAMP;

-- ----------------------------------------------------------------------------
-- 6. DOCTOR PROFILE
-- ----------------------------------------------------------------------------
UPDATE doctor 
SET user_id = 'dba300f4-4900-4395-995e-42332fbe0b10',
    name = 'Navaneedhan',
    email = 'sudhiksha2830@gmail.com',
    phone = '9677458950',
    speciality = 'General physician',
    degree = 'BNYS',
    experience = '6 Year',
    fees = 250.00,
    salary = 25000.00,
    address1 = 'Karuvampalayam',
    address2 = 'Tiruppur',
    about = 'Experienced Naturopathy and Yoga Physician',
    available = true,
    active = true,
    is_delete = false,
    modified_at = CURRENT_TIMESTAMP
WHERE uuid = '12e6f0c9-1a3b-42d2-9e9e-283a8de28a54' OR user_id = 'dba300f4-4900-4395-995e-42332fbe0b10';

INSERT INTO doctor (
    uuid, user_id, name, email, phone, speciality, degree, experience, fees, salary, address1, address2, about, available, active, is_delete, created_at, modified_at
)
SELECT 
    '12e6f0c9-1a3b-42d2-9e9e-283a8de28a54',
    'dba300f4-4900-4395-995e-42332fbe0b10',
    'Navaneedhan',
    'sudhiksha2830@gmail.com',
    '9677458950',
    'General physician',
    'BNYS',
    '6 Year',
    250.00,
    25000.00,
    'Karuvampalayam',
    'Tiruppur',
    'Experienced Naturopathy and Yoga Physician',
    true,
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM doctor WHERE uuid = '12e6f0c9-1a3b-42d2-9e9e-283a8de28a54' OR user_id = 'dba300f4-4900-4395-995e-42332fbe0b10'
);

-- ----------------------------------------------------------------------------
-- 7. THERAPIES
-- ----------------------------------------------------------------------------
INSERT INTO therapy (name, duration, price, active, is_delete, created_at, modified_at)
VALUES
    ('Hipbath', 30, 500.00, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Accupunture', 30, 500.00, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Mud therapy', 30, 500.00, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Physiotherapy', 15, 300.00, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Steam Bath', 20, 500.00, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Acupuncture', 30, 300.00, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Online yoga', 60, 2500.00, true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (name) DO UPDATE
SET duration = EXCLUDED.duration,
    price = EXCLUDED.price,
    active = EXCLUDED.active,
    modified_at = CURRENT_TIMESTAMP;
