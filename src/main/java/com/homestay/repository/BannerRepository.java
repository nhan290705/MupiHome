package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class BannerRepository extends JdbcRepository {
    public BannerRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public List<Map<String, Object>> active() {
        return rows("select * from banners where is_active order by sort_order,id");
    }
}
