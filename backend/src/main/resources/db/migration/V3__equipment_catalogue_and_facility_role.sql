-- Additive migration: preserves existing rows and existing identifiers.
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check;
ALTER TABLE users ADD CONSTRAINT users_role_check
  CHECK (role IN ('STUDENT','FACULTY','ADMIN','FACILITY_MANAGER'));

ALTER TABLE equipment
  ADD COLUMN IF NOT EXISTS model varchar(120),
  ADD COLUMN IF NOT EXISTS manufacturer varchar(120),
  ADD COLUMN IF NOT EXISTS description text,
  ADD COLUMN IF NOT EXISTS quantity integer NOT NULL DEFAULT 1,
  ADD COLUMN IF NOT EXISTS available_quantity integer NOT NULL DEFAULT 1,
  ADD COLUMN IF NOT EXISTS condition_status varchar(30) NOT NULL DEFAULT 'GOOD',
  ADD COLUMN IF NOT EXISTS location varchar(180),
  ADD COLUMN IF NOT EXISTS image_url varchar(500),
  ADD COLUMN IF NOT EXISTS updated_at timestamptz NOT NULL DEFAULT now();

ALTER TABLE equipment
  ADD CONSTRAINT equipment_quantity_nonnegative CHECK (quantity >= 0 AND available_quantity >= 0 AND available_quantity <= quantity);
CREATE INDEX IF NOT EXISTS ix_equipment_type_status ON equipment(equipment_type,status);
CREATE INDEX IF NOT EXISTS ix_equipment_name_lower ON equipment(lower(name));
