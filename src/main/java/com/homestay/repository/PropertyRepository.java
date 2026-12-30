package com.homestay.repository;

import java.util.*;
import java.time.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.response.Catalog.*;
import org.springframework.jdbc.core.simple.JdbcClient;

@Repository
public class PropertyRepository extends ManagedRepository {
    public PropertyRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "properties");
    }

    public List<Property> properties(String branch) {
        return JdbcClient.create(jdbc).sql(PROPERTIES + " AND (:branch='' OR b.slug=:branch) ORDER BY p.slug")
                .param("branch", branch).query(Property.class).list();
    }

    public Optional<Property> property(String slug) {
        return JdbcClient.create(jdbc).sql(PROPERTIES + " AND p.slug=?").param(slug).query(Property.class).optional();
    }

    private static final String PROPERTIES = """
            SELECT p.id, p.slug, p.name, b.slug AS branch_slug, p.address, p.description,
                   p.latitude, p.longitude, p.timezone, p.daily_check_in, p.daily_check_out,
                   (SELECT image_url FROM property_images WHERE property_id=p.id
                    ORDER BY sort_order, id LIMIT 1) AS cover_url
            FROM properties p JOIN branches b ON b.id=p.branch_id
            WHERE p.status='ACTIVE' AND b.status='ACTIVE'
            """;

    public LocalTime checkoutTime(Object propertyId) {
        return jdbc.queryForObject("select daily_check_out from properties where id=?", LocalTime.class, propertyId);
    }

    public Map<String, Object> lockActive(Long id) {
        return one("select id from properties where id=? and deleted_at is null for share", id);
    }

    public List<Map<String, Object>> featured() {
        return rows("select * from property_catalog where is_featured order by id");
    }
}
