package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class FavoriteRepository extends JdbcRepository {
    public FavoriteRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public int add(Long userId, Long roomId) {
        return run("insert into favorites(user_id,room_id) values(?,?)", userId, roomId);
    }

    public int remove(Long userId, Long roomId) {
        return run("delete from favorites where user_id=? and room_id=?", userId, roomId);
    }

    public long count(Long userId, Long roomId) {
        return number("select count(*) from favorites where user_id=? and room_id=?", userId, roomId);
    }
}
