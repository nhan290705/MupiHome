package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class ReviewRepository extends ManagedRepository {
    public ReviewRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "reviews");
    }

    public List<Map<String, Object>> forTarget(String type, Long id) {
        return rows("select * from guest_reviews where "+type+"_id=? order by created_at desc", id);
    }

    public List<Map<String, Object>> latest() {
        return rows("select * from guest_reviews order by created_at desc limit 12");
    }

    public List<Map<String, Object>> byLocation(boolean room, Long id) {
        return rows("select * from guest_reviews where "+(room?"room":"property")+"_id=? order by created_at desc", id);
    }

    public int remove(Long id, Long userId) {
        return run("update reviews set deleted_at=now() where id=? and deleted_at is null and booking_id in (select id from bookings where user_id=?)", id, userId);
    }

    public Map<String, Object> create(Long bookingId, int rating, String comment) {
        return one("insert into reviews(booking_id,rating,comment,created_at) values(?,?,?,now()) returning *", bookingId, rating, comment);
    }

    public Map<String, Object> update(int rating, String comment, Long id, Long bookingId) {
        return one("update reviews set rating=?,comment=? where id=? and booking_id=? and deleted_at is null returning *", rating, comment, id, bookingId);
    }
}
