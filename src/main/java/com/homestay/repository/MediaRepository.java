package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class MediaRepository extends JdbcRepository {
    public MediaRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public Map<String, Object> requireIcon(String url) {
        return one("select id from media where image_url=? and deleted_at is null for share", url);
    }

    public Map<String, Object> lockForUse(Long id) {
        return one("select image_url from media where id=? and deleted_at is null for share", id);
    }

    public List<Map<String, Object>> list(int limit, int offset) {
        return rows("select * from media where deleted_at is null order by id desc limit ? offset ?", limit, offset);
    }

    public long countActive() {
        return number("select count(*) from media where deleted_at is null");
    }

    public Map<String, Object> findActive(Long id) {
        return one("select * from media where id=? and deleted_at is null", id);
    }

    public Map<String, Object> create(String url) {
        return one("insert into media(image_url) values(?) returning *", url);
    }

    public Map<String, Object> lockForDeletion(Long id) {
        return one("select image_url from media where id=? and deleted_at is null for update", id);
    }

    public long countReferences(String url) {
        return number("""
          select count(*) from (select image_url from room_images union all select image_url from property_images
          union all select image_url from banners union all select avatar_url from users union all select icon_url from amenities) x where image_url=?
          """, url);
    }

    public int softDelete(Long id) {
        return run("update media set deleted_at=now() where id=?", id);
    }

    public long countByUrl(String url) {
        return number("select count(*) from media where image_url=? and deleted_at is null", url);
    }
}
