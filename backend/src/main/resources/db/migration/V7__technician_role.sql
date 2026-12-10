-- Allow a dedicated technician role for maintenance assignment/alerts; existing users are unchanged.
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check;
ALTER TABLE users ADD CONSTRAINT users_role_check
  CHECK (role IN ('STUDENT','FACULTY','ADMIN','FACILITY_MANAGER','TECHNICIAN'));
