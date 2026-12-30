package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.response.Catalog.*;
import org.springframework.jdbc.core.simple.JdbcClient;

@Repository
public class PropertyAmenityRepository extends AmenityLinkRepository {
    public PropertyAmenityRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "property");
    }

    public List<Amenity> propertyAmenities(long id) {
        return JdbcClient.create(jdbc).sql("""
                SELECT a.id,a.name,a.icon_url FROM amenities a JOIN property_amenities x ON x.amenity_id=a.id
                WHERE x.property_id=? ORDER BY a.name,a.id
                """).param(id).query(Amenity.class).list();
    }
}
