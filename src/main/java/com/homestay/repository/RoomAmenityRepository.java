package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.response.Catalog.*;
import org.springframework.jdbc.core.simple.JdbcClient;

@Repository
public class RoomAmenityRepository extends AmenityLinkRepository {
    public RoomAmenityRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "room");
    }

    public List<Amenity> roomAmenities(long id) {
        return JdbcClient.create(jdbc).sql("""
                SELECT a.id,a.name,a.icon_url FROM amenities a JOIN room_amenities x ON x.amenity_id=a.id
                WHERE x.room_id=? ORDER BY a.name,a.id
                """).param(id).query(Amenity.class).list();
    }

    public int copyTo(Object target, Long source) {
        return run("insert into room_amenities(room_id,amenity_id) select ?,amenity_id from room_amenities where room_id=?", target, source);
    }
}
