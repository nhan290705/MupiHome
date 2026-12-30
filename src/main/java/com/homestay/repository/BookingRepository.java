package com.homestay.repository;

import java.util.*;
import java.time.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;
import static com.homestay.util.ServiceSupport.*;

import com.homestay.dto.request.Stay;
import com.homestay.dto.request.Reservation;
import com.homestay.dto.response.Quote;

@Repository
public class BookingRepository extends ManagedRepository {
    public BookingRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "bookings");
    }

    static final String CLAIM=" status not in ('CANCELLED','EXPIRED') and (status<>'PENDING_PAYMENT' or hold_expires_at>clock_timestamp())";

    public long countActive(String table, Long id) {
        String fk=table.equals("rooms")?"room_id":"property_id";
        return number("select count(*) from bookings where "+fk+"=? and (status in ('CONFIRMED','CHECKED_IN') or status='PENDING_PAYMENT' and hold_expires_at>clock_timestamp())", id);
    }

    public List<Map<String, Object>> promotionUsage(boolean stats, Long promotionId) {
        String sql=stats?"count(*) uses,coalesce(sum(discount_amount),0) discount":"id,booking_code,status,user_id,discount_amount";
        return rows("select "+sql+" from bookings where promotion_id=? and "+BookingRepository.CLAIM, promotionId);
    }

    public Map<String, Object> insert(long user, Reservation body, int minutes, Stay s, Map<String, Object> r, Quote q) {
        return one("""
          insert into bookings(booking_code,user_id,room_id,property_id,status,created_at,updated_at,hold_expires_at,customer_name,customer_phone,customer_email,
          guest_count,rental_type,check_in,check_out,note,cleaning_minutes,cancel_before,price_details,original_price,surcharge_amount,extra_hour_amount,extra_hour_price,
          extra_hours,discount_amount,total_amount,promotion_id)
          values(?,?,?,?,'PENDING_PAYMENT',now(),now(),clock_timestamp()+make_interval(mins=>?),?,?,?,?,?,?,?,?,?,?,?::jsonb,?,?,?,?,?,?,?,?) returning *
          """, "MUPI-"+UUID.randomUUID(), user, s.roomId(), r.get("propertyId"), minutes, body.customerName(), body.phone(), body.email(), s.guests(), s.rentalType().name(), s.checkIn(), s.checkOut(), body.note(), r.get("cleaningMinutes"), s.checkIn().minusHours(id(r,"cancelHours")), json.writeValueAsString(q), q.basePrice(), q.holidaySurcharge(), q.extraHourFee(), q.extraHourPrice(), q.extraHours(), q.discountAmount(), q.totalAmount(), q.promotionId());
    }

    public Map<String, Object> lockAccessible(Long id, boolean admin, Long userId) {
        return one("select id from bookings where id=? and (? or user_id=?) for update", id, admin, userId);
    }

    public Map<String, Object> findAccessible(Long id, boolean admin, Long userId) {
        return one("""
          select b.*,greatest(0,extract(epoch from (hold_expires_at-clock_timestamp())))::bigint hold_seconds,
          coalesce((select paid from balances where booking_id=b.id),0) paid,
          (select code from promotions where id=b.promotion_id) promotion_code
          from bookings b where b.id=? and (? or user_id=?)
          """, id, admin, userId);
    }

    public Map<String, Object> findByCode(String code, Long userId) {
        return one("select id from bookings where booking_code=? and user_id=?", code, userId);
    }

    private List<Map<String, Object>> search(String condition, int limit, int offset, Object[] args) {
        return rows("select * from bookings where "+condition+" order by id desc limit "+limit+" offset "+offset, args);
    }

    private long countMatching(String condition, Object[] args) {
        return number("select count(*) from bookings where "+condition, args);
    }

    public int expire(Long id) {
        return run("update bookings set status='EXPIRED',updated_at=now() where id=? and status='PENDING_PAYMENT' and hold_expires_at<=clock_timestamp()", id);
    }

    public int transition(String status, String reason, Long id) {
        return run("""
          update bookings set status=?,hold_expires_at=null,updated_at=now(),
          cancel_reason=case when ?='CANCELLED' then ? else cancel_reason end,
          actual_check_in=case when ?='CHECKED_IN' then clock_timestamp() else actual_check_in end,
          actual_check_out=case when ?='CHECKED_OUT' then clock_timestamp() else actual_check_out end where id=?
          """, status, status, reason, status, status, id);
    }

    public int changeStay(long target, long key, Stay s, Map<String, Object> r, Quote q) {
        return run("""
          update bookings set room_id=?,property_id=?,check_in=?,check_out=?,rental_type=?,guest_count=?,cleaning_minutes=?,cancel_before=?,
          original_price=?,surcharge_amount=?,extra_hours=?,extra_hour_price=?,extra_hour_amount=?,discount_amount=?,promotion_id=?,total_amount=?,price_details=?::jsonb,updated_at=now() where id=?
          """, target, r.get("propertyId"), s.checkIn(), s.checkOut(), s.rentalType().name(), s.guests(), r.get("cleaningMinutes"), s.checkIn().minusHours(id(r,"cancelHours")), q.basePrice(), q.holidaySurcharge(), q.extraHours(), q.extraHourPrice(), q.extraHourFee(), q.discountAmount(), q.promotionId(), q.totalAmount(), json.writeValueAsString(q), key);
    }

    public int updateContact(String name, String phone, String email, String note, Long id) {
        return run("update bookings set customer_name=?,customer_phone=?,customer_email=?,note=? where id=?", name, phone, email, note, id);
    }

    public Map<String, Object> statusForCustomer(Long id, Long userId) {
        return one("select status from bookings where id=? and user_id=?", id, userId);
    }

    public long validHold(Object bookingId) {
        return number("select count(*) from bookings where id=? and hold_expires_at>clock_timestamp()", bookingId);
    }

    public Map<String, Object> countClaims(Long userId, Long promoId, Long ignoredId) {
        return one("select count(*) used,count(*) filter(where user_id=?) mine from bookings where promotion_id=? and id<>? and "+BookingRepository.CLAIM, userId, promoId, ignoredId);
    }

    public List<Map<String, Object>> expireHolds(Long room) {
        return rows("""
          update bookings set status='EXPIRED',updated_at=now() where status='PENDING_PAYMENT'
          and hold_expires_at<=clock_timestamp() and (?::bigint is null or room_id=?) returning id
          """, room, room);
    }

    public com.homestay.dto.response.Page list(Long user,int page,int size,String keyword,String status,Long property,OffsetDateTime from,OffsetDateTime to) {
        var w=new Where();
        w.add("user_id=?",user);w.add("status=?",status);w.add("property_id=?",property);
        w.add("check_in<?",to);w.add("check_out>?",from);
        w.add("concat_ws(' ',booking_code,customer_name,customer_phone) ilike '%'||?||'%'",keyword);
        return page(search(w.sql.toString(), size(size), offset(page,size), w.args.toArray()),page,size,countMatching(w.sql.toString(), w.args.toArray()));
    }
}
