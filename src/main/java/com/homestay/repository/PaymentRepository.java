package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;
import static com.homestay.util.ServiceSupport.*;

@Repository
public class PaymentRepository extends JdbcRepository {
    public PaymentRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public List<Map<String, Object>> forBooking(Long bookingId) {
        return rows("select * from payments where booking_id=? order by id desc", bookingId);
    }

    public int cancelPending(Long bookingId) {
        return run("update payments set status='CANCELLED' where booking_id=? and status='PENDING'", bookingId);
    }

    public List<Map<String, Object>> prior(Long bookingId, String key) {
        return rows("select * from payments where booking_id=? and request_key=?", bookingId, key);
    }

    public Map<String, Object> create(Long bookingId, String key, Object amount, String gateway, String reference) {
        return one("""
          insert into payments(booking_id,request_key,amount,status,provider,gateway,transaction_ref,created_at)
          values(?,?,?,'PENDING','CASH',?,?,now()) returning *
          """, bookingId, key, amount, gateway, reference);
    }

    public Map<String, Object> findAccessible(Long id, boolean admin, Long userId) {
        return one("select p.* from payments p join bookings b on b.id=p.booking_id where p.id=? and (? or b.user_id=?)", id, admin, userId);
    }

    private List<Map<String, Object>> search(String condition, int limit, int offset, Object[] args) {
        return rows("select p.*,b.booking_code "+" from payments p join bookings b on p.booking_id=b.id where "+condition+" order by p.id desc limit "+limit+" offset "+offset, args);
    }

    private long countMatching(String condition, Object[] args) {
        return number("select count(*) "+" from payments p join bookings b on p.booking_id=b.id where "+condition, args);
    }

    public Map<String, Object> lockById(Long id) {
        return one("select * from payments where id=? for update", id);
    }

    public int setStatus(String status, Long id) {
        return run("update payments set status=?,paid_at=case when ?='PAID' then clock_timestamp() end where id=?", status, status, id);
    }

    public int markRefunded(Long id) {
        return run("update payments set status='REFUNDED' where id=?", id);
    }

    public List<Map<String, Object>> history(Long id) {
        return rows("select * from payment_history where payment_id=? order by id", id);
    }

    public com.homestay.dto.response.Page list(boolean admin,Long booking,String status,int page,int size) {
        var w=new Where();
        if(!admin)w.add("b.user_id=?",me());
        w.add("p.booking_id=?",booking);w.add("p.status=?",status);
        return page(search(w.sql.toString(), size(size), offset(page,size), w.args.toArray()),page,size,countMatching(w.sql.toString(), w.args.toArray()));
    }
}
