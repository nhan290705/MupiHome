package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.response.Catalog.*;
import org.springframework.jdbc.core.simple.JdbcClient;

@Repository
public class AmenityRepository extends ManagedRepository {
    public AmenityRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "amenities");
    }

    public List<Amenity> amenities() {
        return JdbcClient.create(jdbc).sql("SELECT id, name, icon_url FROM amenities ORDER BY name, id").query(Amenity.class).list();
    }

    public Map<String, Object> requireActive(Long id) {
        return one("select id from amenities where id=? and is_active and deleted_at is null", id);
    }

    public List<Map<String, Object>> active(String type, long key) {
        return rows("select id,name,icon_url from amenities where is_active and deleted_at is null "+
          (type==null?"":"and id in (select amenity_id from "+type+"_amenities where "+type+"_id=?)")+" order by name", type==null?new Object[]{}:new Object[]{key});
    }
}
