-- Additive recurring-booking metadata. Existing bookings are preserved.
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS recurrence_group_id uuid;
ALTER TABLE bookings ADD COLUMN IF NOT EXISTS recurrence_index integer;
CREATE INDEX IF NOT EXISTS ix_bookings_recurrence_group ON bookings(recurrence_group_id) WHERE recurrence_group_id IS NOT NULL;
