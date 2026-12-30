package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.response.Catalog.*;
import org.springframework.jdbc.core.simple.JdbcClient;

@Repository
public class PropertyImageRepository extends ImageLinkRepository {
    public PropertyImageRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "property");
    }

    public List<String> propertyImages(long id) {
        return JdbcClient.create(jdbc).sql("SELECT image_url FROM property_images WHERE property_id=? ORDER BY sort_order,id")
                .param(id).query(String.class).list();
    }
}
