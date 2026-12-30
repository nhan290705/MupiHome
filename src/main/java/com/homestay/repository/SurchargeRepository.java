package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class SurchargeRepository extends ManagedRepository {
    public SurchargeRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "surcharges");
    }

    public List<Map<String, Object>> forRoom(Long roomId, Object propertyId) {
        return rows("select * from surcharges where is_active and deleted_at is null and (room_id is null or room_id=?) and (property_id is null or property_id=?)", roomId, propertyId);
    }

    public List<Map<String, Object>> forRental(String type, Object propertyId, Long roomId) {
        return rows("""
            select * from surcharges where is_active and deleted_at is null and rental_type in ('ALL',?)
            and (property_id is null or property_id=?) and (room_id is null or room_id=?)
            """, type, propertyId, roomId);
    }
}
