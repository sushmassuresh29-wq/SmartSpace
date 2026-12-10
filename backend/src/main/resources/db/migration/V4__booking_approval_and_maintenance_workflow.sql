-- Additive workflow columns; existing bookings and maintenance rows are retained.
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS rejection_reason varchar(500);
ALTER TABLE bookings DROP CONSTRAINT IF EXISTS bookings_status_check;
ALTER TABLE bookings ADD CONSTRAINT bookings_status_check
  CHECK (status IN ('PENDING','CONFIRMED','CANCELLED','COMPLETED','REJECTED'));

ALTER TABLE maintenance_issues
  ADD COLUMN IF NOT EXISTS assigned_to uuid REFERENCES users(id),
  ADD COLUMN IF NOT EXISTS resolution_details text,
  ADD COLUMN IF NOT EXISTS updated_at timestamptz NOT NULL DEFAULT now();
CREATE INDEX IF NOT EXISTS ix_maintenance_assignee_status ON maintenance_issues(assigned_to,status);
