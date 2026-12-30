CREATE VIEW room_catalog AS
 SELECT r.*,p.slug property_slug,b.slug branch_slug,b.name city,p.latitude,p.longitude,p.address,p.cancel_hours,
 (select image_url from room_images where room_id=r.id order by sort_order,id limit 1) cover_url,
 rating,rating_count
 FROM rooms r JOIN properties p ON p.id=r.property_id JOIN branches b ON b.id=p.branch_id
 LEFT JOIN LATERAL (select round(avg(v.rating),2) rating,count(*) rating_count from reviews v join bookings k on k.id=v.booking_id
 where k.room_id=r.id and v.visible and v.deleted_at is null) scores ON true
 WHERE r.status='ACTIVE' AND p.status='ACTIVE' AND b.status='ACTIVE' AND p.deleted_at is null AND r.deleted_at is null;
CREATE VIEW property_catalog AS
 SELECT p.*,b.slug branch_slug,b.name city,
 (select image_url from property_images where property_id=p.id order by sort_order,id limit 1) cover_url,
 (select count(*) from rooms where property_id=p.id and status='ACTIVE' and deleted_at is null) room_count,
 (select min(price_daily) from rooms where property_id=p.id and status='ACTIVE' and deleted_at is null) min_price,
 (select max(price_daily) from rooms where property_id=p.id and status='ACTIVE' and deleted_at is null) max_price,
 rating,rating_count
 FROM properties p JOIN branches b ON b.id=p.branch_id
 LEFT JOIN LATERAL (select round(avg(v.rating),2) rating,count(*) rating_count from reviews v join bookings k on k.id=v.booking_id
 where k.property_id=p.id and v.visible and v.deleted_at is null) scores ON true
 WHERE p.status='ACTIVE' AND b.status='ACTIVE' AND p.deleted_at is null;
CREATE VIEW guest_reviews AS SELECT v.id,v.rating,v.comment,v.reply,v.created_at,b.room_id,b.property_id
 FROM reviews v JOIN bookings b ON b.id=v.booking_id JOIN room_catalog r ON r.id=b.room_id
 WHERE v.visible AND v.deleted_at IS NULL;
CREATE INDEX review_booking_visible ON reviews(booking_id) WHERE visible AND deleted_at IS NULL;
CREATE INDEX booking_room_date ON bookings(room_id,check_in);
CREATE INDEX notification_owner ON notifications(user_id,created_at);
CREATE UNIQUE INDEX booking_code_unique ON bookings(booking_code);
CREATE UNIQUE INDEX payment_ref_unique ON payments(transaction_ref);