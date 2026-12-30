package com.homestay.repository;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

public abstract class AmenityLinkRepository extends JdbcRepository {
    private final String fk;
    private final String links;

    protected AmenityLinkRepository(JdbcTemplate jdbc, ObjectMapper json, String owner) {
        super(jdbc, json);
        fk = owner + "_id";
        links = owner + "_amenities";
    }

    public int clear(Long id) {
        return run("delete from "+links+" where "+fk+"=?", id);
    }

    public int link(Long id, Long amenityId) {
        return run("insert into "+links+"("+fk+",amenity_id) values(?,?)", id, amenityId);
    }

    public List<Map<String, Object>> list(Long id) {
        return rows("select a.* from amenities a join "+links+" l on a.id=l.amenity_id where l."+fk+"=?", id);
    }
}
