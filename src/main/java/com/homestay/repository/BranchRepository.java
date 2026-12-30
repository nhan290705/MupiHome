package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.response.Catalog.*;
import org.springframework.jdbc.core.simple.JdbcClient;

@Repository
public class BranchRepository extends JdbcRepository {
    public BranchRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public List<Branch> branches() {
        return JdbcClient.create(jdbc).sql("SELECT id, slug, name, region FROM branches WHERE status='ACTIVE' ORDER BY slug")
                .query(Branch.class).list();
    }

    public List<Map<String, Object>> active() {
        return rows("select * from branches where status='ACTIVE' order by slug");
    }
}
