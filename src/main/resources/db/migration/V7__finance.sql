-- One row per settled payment or refund. No booking/payment fan-out.
CREATE VIEW cash_events AS
 SELECT p.booking_id,p.id payment_id,p.paid_at event_time,p.amount collected,0::numeric refunded
 FROM payments p WHERE p.status in ('PAID','REFUNDED') and p.paid_at is not null
 UNION ALL
 SELECT p.booking_id,p.id,f.created_at,0::numeric,f.amount FROM refunds f JOIN payments p ON p.id=f.payment_id;
CREATE INDEX financial_dates ON payments(paid_at) WHERE status IN ('PAID','REFUNDED');
CREATE INDEX refunds_by_payment ON refunds(payment_id);
CREATE INDEX bookings_created ON bookings(created_at);
CREATE INDEX blocks_by_room ON room_blocks(room_id,start_at,end_at) WHERE status='ACTIVE';