package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class BookingStatusHistoryRepository extends JdbcRepository {
    public BookingStatusHistoryRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public int record(Long bookingId, Long actor, String oldStatus, String status, String reason) {
        return run("insert into booking_status_history(booking_id,actor,old_status,new_status,reason,changed_at) values(?,?,?,?,?,now())", bookingId, actor, oldStatus, status, reason);
    }

    public List<Map<String, Object>> forBooking(Long bookingId) {
        return rows("select * from booking_status_history where booking_id=? order by id", bookingId);
    }

    public int recordExpiration(Long bookingId) {
        return run("insert into booking_status_history(booking_id,old_status,new_status,changed_at) values(?,'PENDING_PAYMENT','EXPIRED',now())", bookingId);
    }
}
