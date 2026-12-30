package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class NotificationRepository extends JdbcRepository {
    public NotificationRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public void notify(long booking,String type,String message){
        run("insert into notifications(user_id,booking_id,kind,message) select user_id,id,?,? from bookings where id=? on conflict do nothing",type,message,booking);
    }

    public int update(boolean remove, Long id, Long userId) {
        return run("update notifications set "+(remove?"deleted_at":"read_at")+"=now() where id=? and user_id=? and deleted_at is null", id, userId);
    }

    public int markAllRead(Long userId) {
        return run("update notifications set read_at=now() where user_id=? and read_at is null and deleted_at is null", userId);
    }

    public long unread(Long userId) {
        return number("select count(*) from notifications where user_id=? and read_at is null and deleted_at is null", userId);
    }

    public int createReminders() {
        return run("""
          insert into notifications(user_id,booking_id,kind,message)
          select user_id,id,'REMINDER','Sắp đến giờ nhận phòng.' from bookings
          where status='CONFIRMED' and check_in between now() and now()+interval '24 hours' on conflict do nothing
          """);
    }
}
