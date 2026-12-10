-- Additive campus communication modules. Existing users, bookings, equipment and notifications are preserved.
CREATE TABLE IF NOT EXISTS campus_events (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  title varchar(180) NOT NULL,
  description text NOT NULL,
  event_type varchar(40) NOT NULL DEFAULT 'GENERAL',
  location varchar(180) NOT NULL,
  start_at timestamptz NOT NULL,
  end_at timestamptz NOT NULL,
  capacity integer,
  registration_required boolean NOT NULL DEFAULT true,
  published boolean NOT NULL DEFAULT true,
  created_by uuid NOT NULL REFERENCES users(id),
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT campus_events_time_check CHECK (end_at > start_at),
  CONSTRAINT campus_events_capacity_check CHECK (capacity IS NULL OR capacity > 0)
);
CREATE INDEX IF NOT EXISTS ix_campus_events_start ON campus_events(start_at);
CREATE INDEX IF NOT EXISTS ix_campus_events_published ON campus_events(published, start_at);

CREATE TABLE IF NOT EXISTS event_registrations (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  event_id uuid NOT NULL REFERENCES campus_events(id) ON DELETE CASCADE,
  user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  registered_at timestamptz NOT NULL DEFAULT now(),
  status varchar(20) NOT NULL DEFAULT 'REGISTERED' CHECK (status IN ('REGISTERED','CANCELLED')),
  UNIQUE(event_id, user_id)
);
CREATE INDEX IF NOT EXISTS ix_event_registrations_event ON event_registrations(event_id, status);
CREATE INDEX IF NOT EXISTS ix_event_registrations_user ON event_registrations(user_id, registered_at DESC);

CREATE TABLE IF NOT EXISTS notice_posts (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  title varchar(180) NOT NULL,
  body text NOT NULL,
  category varchar(40) NOT NULL DEFAULT 'GENERAL',
  priority varchar(20) NOT NULL DEFAULT 'NORMAL' CHECK (priority IN ('NORMAL','IMPORTANT','URGENT')),
  pinned boolean NOT NULL DEFAULT false,
  published boolean NOT NULL DEFAULT true,
  expires_at timestamptz,
  created_by uuid NOT NULL REFERENCES users(id),
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_notice_posts_visible ON notice_posts(published, pinned, created_at DESC);
