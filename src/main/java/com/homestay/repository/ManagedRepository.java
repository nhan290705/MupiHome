package com.homestay.repository;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;
import static com.homestay.util.ServiceSupport.*;

import java.util.stream.Collectors;

/** Shared operations for the fixed set of admin resources. */
public abstract class ManagedRepository extends JdbcRepository {
    private final String table;

    protected ManagedRepository(JdbcTemplate jdbc, ObjectMapper json, String table) {
        super(jdbc, json);
        this.table = table;
    }

    public String table() {
        return table;
    }

    private List<Map<String, Object>> list(String condition, int limit, int offset, Object[] args) {
        return rows("select * from " + table + " t where " + condition
                + " order by id desc limit " + limit + " offset " + offset, args);
    }

    private long count(String condition, Object[] args) {
        return number("select count(*) from " + table + " t where " + condition, args);
    }

    public Map<String, Object> get(long id) {
        return one("select * from " + table + " where id=?", id);
    }

    public Map<String, Object> lock(long id) {
        return one("select * from " + table + " where id=? for update", id);
    }

    public Map<String, Object> save(Long key, Map<String, Object> values) {
        var args = new ArrayList<>(values.values());
        String sql;
        if (key == null) {
            sql = "insert into " + table + "(" + String.join(",", values.keySet()) + ") values("
                    + String.join(",", Collections.nCopies(args.size(), "?")) + ")";
        } else {
            sql = "update " + table + " set " + values.keySet().stream()
                    .map(k -> k + "=?").collect(Collectors.joining(",")) + " where id=?";
            args.add(key);
        }
        return one(sql + " returning *", args.toArray());
    }

    public com.homestay.dto.response.Page list(int page,int n,String keyword,String filter,Object value) {
        var w=new Where();
        w.add("to_jsonb(t)::text ilike '%'||?||'%'",keyword);
        if("extra".equals(filter))w.add("price_extra_hour is not null");else if(filter!=null)w.add(filter+"=?",value);
        return page(list(w.sql.toString(), size(n), offset(page,n), w.args.toArray()),page,n,count(w.sql.toString(), w.args.toArray()));
    }
}
