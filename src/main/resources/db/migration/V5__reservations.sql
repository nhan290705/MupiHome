CREATE EXTENSION IF NOT EXISTS btree_gist;
ALTER TABLE promotions ADD COLUMN min_amount numeric default 0, ADD COLUMN max_discount numeric,
 ADD COLUMN user_limit integer, ADD COLUMN property_id bigint references properties,
 ADD COLUMN room_id bigint references rooms, ADD COLUMN deleted_at timestamptz;
CREATE UNIQUE INDEX promo_code_ci ON promotions(lower(code));
ALTER TABLE bookings ADD COLUMN cleaning_minutes int not null default 0,
 ADD COLUMN cancel_before timestamptz,ADD COLUMN property_id bigint references properties;
UPDATE bookings b SET property_id=r.property_id FROM rooms r WHERE b.room_id=r.id;
ALTER TABLE booking_status_history ADD COLUMN actor bigint references users;
ALTER TABLE room_blocks ADD COLUMN kind text not null default 'BLOCKED' check(kind in ('CLEANING','MAINTENANCE','BLOCKED'));
CREATE TABLE room_schedule(
 source text not null,source_id bigint not null,room_id bigint not null references rooms,
 period tstzrange not null,primary key(source,source_id),
 CONSTRAINT nonempty_period CHECK (not isempty(period) and not lower_inf(period) and not upper_inf(period)),
 CONSTRAINT room_exclusion EXCLUDE USING gist(room_id WITH =,period WITH &&)
);
-- A single exclusion domain protects bookings against blocks, including concurrent inserts.
CREATE FUNCTION maintain_schedule() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP <> 'INSERT' THEN
   DELETE FROM room_schedule WHERE source=TG_TABLE_NAME AND source_id=OLD.id;
 END IF;
 IF TG_OP='DELETE' THEN RETURN OLD; END IF;
 IF TG_TABLE_NAME='bookings' THEN
    IF NEW.status IN ('PENDING_PAYMENT','CONFIRMED','CHECKED_IN') THEN
      INSERT INTO room_schedule VALUES('bookings',NEW.id,NEW.room_id,
        tstzrange(NEW.check_in,NEW.check_out+make_interval(mins=>NEW.cleaning_minutes),'[)'));
    END IF;
 ELSIF NEW.status='ACTIVE' THEN
    INSERT INTO room_schedule VALUES('room_blocks',NEW.id,NEW.room_id,tstzrange(NEW.start_at,NEW.end_at,'[)'));
 END IF;
 RETURN NEW;
END $$;
UPDATE bookings SET status='EXPIRED', updated_at=now() WHERE status='PENDING_PAYMENT' AND hold_expires_at<=now();
INSERT INTO room_schedule SELECT 'bookings',id,room_id,tstzrange(check_in,check_out,'[)') FROM bookings
 WHERE status IN ('PENDING_PAYMENT','CONFIRMED','CHECKED_IN');
INSERT INTO room_schedule SELECT 'room_blocks',id,room_id,tstzrange(start_at,end_at,'[)') FROM room_blocks WHERE status='ACTIVE';
CREATE TRIGGER booking_schedule AFTER INSERT OR UPDATE OR DELETE ON bookings FOR EACH ROW EXECUTE FUNCTION maintain_schedule();
CREATE TRIGGER block_schedule AFTER INSERT OR UPDATE OR DELETE ON room_blocks FOR EACH ROW EXECUTE FUNCTION maintain_schedule();
CREATE INDEX expiring ON bookings(hold_expires_at) WHERE status='PENDING_PAYMENT';
CREATE INDEX promotion_claims ON bookings(promotion_id,user_id);
CREATE VIEW busy AS SELECT s.* FROM room_schedule s
 LEFT JOIN bookings b ON s.source='bookings' AND b.id=s.source_id
 WHERE b.status IS DISTINCT FROM 'PENDING_PAYMENT' OR b.hold_expires_at>clock_timestamp();
ALTER TABLE room_prices ADD COLUMN deleted_at timestamptz;
ALTER TABLE surcharges ADD COLUMN deleted_at timestamptz;
ALTER TABLE payments ADD COLUMN request_key text, ADD COLUMN gateway text;
CREATE UNIQUE INDEX payment_key ON payments(booking_id,request_key);
CREATE UNIQUE INDEX payment_pending ON payments(booking_id) WHERE status='PENDING';
CREATE TABLE refunds(id bigint generated always as identity primary key,payment_id bigint references payments not null,
 amount numeric not null check(amount>0),reason text,created_at timestamptz default now(),actor bigint references users);
CREATE TABLE payment_history(id bigint generated always as identity primary key,payment_id bigint not null references payments,
 status text,amount numeric,created_at timestamptz default now());
CREATE FUNCTION record_payment() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 INSERT INTO payment_history(payment_id,status,amount) VALUES(NEW.id,NEW.status,NEW.amount);
 RETURN NEW;
END $$;
CREATE TRIGGER payment_change AFTER INSERT OR UPDATE OF status ON payments FOR EACH ROW EXECUTE FUNCTION record_payment();
CREATE VIEW balances AS
 SELECT b.id booking_id, coalesce(sum(p.amount) filter(where p.status in ('PAID','REFUNDED')),0) -
 coalesce(sum(f.total),0) paid FROM bookings b LEFT JOIN payments p ON p.booking_id=b.id
 LEFT JOIN (select payment_id,sum(amount) total from refunds group by payment_id) f ON f.payment_id=p.id group by b.id;