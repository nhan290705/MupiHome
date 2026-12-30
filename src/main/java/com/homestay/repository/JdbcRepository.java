package com.homestay.repository;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.mapper.RowMapper;
import com.homestay.util.ServiceSupport;

abstract class JdbcRepository {
    protected final JdbcTemplate jdbc;
    protected final ObjectMapper json;

    protected JdbcRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    protected int run(String sql,Object...args){return jdbc.update(sql,args);}
    protected long number(String sql,Object...args){return jdbc.queryForObject(sql,Long.class,args);}
    protected List<Map<String, Object>> rows(String sql,Object...args){
        return jdbc.query(sql,new RowMapper(json),args);
    }
    protected Map<String, Object> one(String sql,Object...args){return rows(sql,args).stream().findFirst().orElseThrow(ServiceSupport::missing);}
}
