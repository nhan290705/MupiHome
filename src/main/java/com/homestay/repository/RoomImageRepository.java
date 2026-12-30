package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.response.Catalog.*;
import org.springframework.jdbc.core.simple.JdbcClient;

@Repository
public class RoomImageRepository extends ImageLinkRepository {
    public RoomImageRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "room");
    }

    public List<String> roomImages(long id) {
        return JdbcClient.create(jdbc).sql("SELECT image_url FROM room_images WHERE room_id=? ORDER BY sort_order,id")
                .param(id).query(String.class).list();
    }

    public int copyTo(Object target, Long source) {
        return run("insert into room_images(room_id,image_url,sort_order) select ?,image_url,sort_order from room_images where room_id=?", target, source);
    }
}
