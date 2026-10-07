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
ALTER TABLE therapy_session ADD COLUMN IF NOT EXISTS user_id UUID;

-- Fix incorrect foreign keys that reference users(id) instead of doctor(uuid)
ALTER TABLE consultation DROP CONSTRAINT IF EXISTS consultation_doctor_id_fkey;
ALTER TABLE consultation ADD CONSTRAINT consultation_doctor_id_fkey FOREIGN KEY (doctor_id) REFERENCES doctor(uuid) ON DELETE SET NULL;

ALTER TABLE follow_ups DROP CONSTRAINT IF EXISTS follow_ups_doctor_id_fkey;
ALTER TABLE follow_ups ADD CONSTRAINT follow_ups_doctor_id_fkey FOREIGN KEY (doctor_id) REFERENCES doctor(uuid) ON DELETE SET NULL;
