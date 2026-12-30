ALTER TABLE properties ADD COLUMN deleted_at timestamptz, ADD COLUMN policies text,
 ADD COLUMN is_featured boolean NOT NULL DEFAULT false, ADD COLUMN cancel_hours integer NOT NULL DEFAULT 0 CHECK(cancel_hours>=0);
ALTER TABLE rooms ADD COLUMN deleted_at timestamptz, ADD COLUMN slug text, ADD COLUMN policies text,
 ADD COLUMN cleaning_minutes integer NOT NULL DEFAULT 0 CHECK(cleaning_minutes between 0 and 1440),
 ADD COLUMN bed_type text, ADD COLUMN weekend_price numeric;
UPDATE rooms SET slug='room-'||id;
ALTER TABLE rooms ALTER COLUMN slug SET NOT NULL;
CREATE UNIQUE INDEX room_slug ON rooms(lower(slug));
CREATE UNIQUE INDEX room_code_property ON rooms(property_id,lower(room_code));
ALTER TABLE amenities ADD COLUMN is_active boolean DEFAULT true, ADD COLUMN deleted_at timestamptz;
CREATE TABLE media(id bigint generated always as identity primary key,image_url text unique not null,
 created_at timestamptz not null default now(), deleted_at timestamptz);
INSERT INTO media(image_url) SELECT image_url FROM room_images WHERE image_url IS NOT NULL UNION SELECT image_url FROM property_images WHERE image_url IS NOT NULL;
ALTER TABLE reviews ADD COLUMN visible boolean DEFAULT true, ADD COLUMN reply text, ADD COLUMN deleted_at timestamptz;
CREATE TABLE favorites(user_id bigint references users,room_id bigint references rooms,primary key(user_id,room_id));
CREATE TABLE audit_logs(id bigint generated always as identity primary key,actor bigint references users,
 action text not null,resource text not null,resource_id bigint,details jsonb,created_at timestamptz default now());
CREATE TABLE notifications(id bigint generated always as identity primary key,user_id bigint not null references users,
 booking_id bigint references bookings,kind text,message text,created_at timestamptz default now(),read_at timestamptz,deleted_at timestamptz);
CREATE UNIQUE INDEX reminder_once ON notifications(booking_id) WHERE kind='REMINDER';
CREATE INDEX booking_user ON bookings(user_id,created_at);
CREATE INDEX payment_booking ON payments(booking_id);
CREATE INDEX room_images_idx ON room_images(room_id,sort_order);
CREATE INDEX room_property_idx ON rooms(property_id);