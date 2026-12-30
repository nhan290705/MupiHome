package com.homestay.repository;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

public abstract class ImageLinkRepository extends JdbcRepository {
    private final String fk;
    private final String images;

    protected ImageLinkRepository(JdbcTemplate jdbc, ObjectMapper json, String owner) {
        super(jdbc, json);
        fk = owner + "_id";
        images = owner + "_images";
    }

    public List<Map<String, Object>> list(Long id) {
        return rows("select * from "+images+" where "+fk+"=? order by sort_order,id", id);
    }

    public int append(Long id, String url) {
        return run("insert into "+images+"("+fk+",image_url,sort_order) select ?,?,coalesce(max(sort_order),0)+1 from "+images+" where "+fk+"=?", id, url, id);
    }

    public int unlink(Long id, Long imageId) {
        return run("delete from "+images+" where "+fk+"=? and id=?", id, imageId);
    }

    public int reorder(int position, Long id) {
        return run("update "+images+" set sort_order=? where id=?", position, id);
    }
}
