-- Additive equipment reservation details; existing equipment booking rows remain intact.
ALTER TABLE equipment_bookings
  ADD COLUMN IF NOT EXISTS quantity integer NOT NULL DEFAULT 1,
  ADD COLUMN IF NOT EXISTS purpose varchar(300) NOT NULL DEFAULT 'Equipment reservation',
  ADD COLUMN IF NOT EXISTS rejection_reason varchar(500);

ALTER TABLE equipment_bookings DROP CONSTRAINT IF EXISTS equipment_bookings_quantity_check;
ALTER TABLE equipment_bookings ADD CONSTRAINT equipment_bookings_quantity_check CHECK (quantity > 0);
ALTER TABLE equipment_bookings DROP CONSTRAINT IF EXISTS equipment_bookings_status_check;
ALTER TABLE equipment_bookings ADD CONSTRAINT equipment_bookings_status_check
  CHECK (status IN ('PENDING','CONFIRMED','ISSUED','RETURNED','CANCELLED','REJECTED'));
CREATE INDEX IF NOT EXISTS ix_equipment_booking_active_window
  ON equipment_bookings(equipment_id, start_time, end_time)
  WHERE status IN ('PENDING','CONFIRMED','ISSUED');
