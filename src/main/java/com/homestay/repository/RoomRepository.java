package com.homestay.repository;

import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.response.Catalog.*;
import org.springframework.jdbc.core.simple.JdbcClient;

@Repository
public class RoomRepository extends ManagedRepository {
    public RoomRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "rooms");
    }

    public List<Room> rooms(String branch, String property, String code, BigDecimal min, BigDecimal max,
                            int limit, int offset) {
        return JdbcClient.create(jdbc).sql(ROOMS + """
                AND (:branch='' OR b.slug=:branch) AND (:property='' OR p.slug=:property)
                AND (:code='' OR upper(r.room_code)=upper(:code))
                AND (CAST(:min AS numeric) IS NULL OR r.price_daily>=:min)
                AND (CAST(:max AS numeric) IS NULL OR r.price_daily<=:max)
                ORDER BY p.slug, r.room_code, r.id LIMIT :limit OFFSET :offset
                """).param("branch",branch).param("property",property).param("code",code)
                .param("min",min).param("max",max).param("limit",limit).param("offset",offset)
                .query(Room.class).list();
    }

    public Optional<Room> room(long id) {
        return JdbcClient.create(jdbc).sql(ROOMS + " AND r.id=?").param(id).query(Room.class).optional();
    }

    private static final String ROOMS = """
            SELECT r.id, r.room_code, r.name, p.slug AS property_slug, b.slug AS branch_slug,
                   r.description, r.area, r.max_guests, r.bed_count, r.price_daily,
                   r.price_3_hours AS "price3Hours", r.price_extra_hour, r.allow_daily,
                   r.allow_3_hours AS "allow3Hours",
                   (SELECT image_url FROM room_images WHERE room_id=r.id
                    ORDER BY sort_order, id LIMIT 1) AS cover_url
            FROM rooms r JOIN properties p ON p.id=r.property_id JOIN branches b ON b.id=p.branch_id
            WHERE r.status='ACTIVE' AND p.status='ACTIVE' AND b.status='ACTIVE'
            """;

    public List<Map<String, Object>> lockByProperty(Long propertyId) {
        return rows("select id from rooms where property_id=? order by id for update", propertyId);
    }

    public Map<String, Object> requireProperty(Long propertyId, Long roomId) {
        return one("select id from rooms where property_id=? and id=?", propertyId, roomId);
    }

    public Map<String, Object> duplicate(String suffix, Long id) {
        return one("""
           insert into rooms(property_id,room_code,slug,name,status,description,area,bed_type,bed_count,max_guests,allow_daily,allow_3_hours,
           price_daily,price_3_hours,price_extra_hour,weekend_price,policies,cleaning_minutes,created_at,updated_at)
           select property_id,room_code||?,slug||?,name,'INACTIVE',description,area,bed_type,bed_count,max_guests,allow_daily,allow_3_hours,
           price_daily,price_3_hours,price_extra_hour,weekend_price,policies,cleaning_minutes,now(),now() from rooms where id=? returning *
           """, suffix, suffix, id);
    }

    public List<Map<String, Object>> timeline(OffsetDateTime from, OffsetDateTime to, Long room, Long property) {
        return rows("""
          select r.id,r.name,r.status,r.property_id,p.status as property_status,h.status as branch_status,s.source_id,
          greatest(lower(s.period),?::timestamptz) as first,least(upper(s.period),?::timestamptz) as last,
          b.id as booking_id,b.check_out,
          coalesce(k.kind,case b.status when 'PENDING_PAYMENT' then 'ON_HOLD' when 'CHECKED_IN' then 'OCCUPIED' else 'BOOKED' end) as state
          from rooms r join properties p on p.id=r.property_id join branches h on h.id=p.branch_id
          left join busy s on s.room_id=r.id and s.period && tstzrange(?,?,'[)')
          left join bookings b on s.source='bookings' and b.id=s.source_id
          left join room_blocks k on s.source='room_blocks' and k.id=s.source_id
          where r.deleted_at is null and p.deleted_at is null and (?::bigint is null or r.id=?) and (?::bigint is null or r.property_id=?)
          order by r.id,lower(s.period)
          """, from, to, from, to, room, room, property, property);
    }

    public List<Map<String, Object>> listByProperty(Long propertyId) {
        return rows("select * from room_catalog where property_id=? order by id", propertyId);
    }

    public List<Map<String, Object>> similar(Object propertyId, Object roomId) {
        return rows("select * from room_catalog where property_id=? and id<>? order by id limit 10", propertyId, roomId);
    }

    public List<Map<String, Object>> featured() {
        return rows("select * from room_catalog where is_featured order by id");
    }

    public Map<String, Object> requireVisible(Long roomId) {
        return one("select id from room_catalog where id=?", roomId);
    }

    public Map<String, Object> findProperty(Long roomId) {
        return one("select property_id from room_catalog where id=?", roomId);
    }

    public void requireId(long id) {
        one("select id from rooms where id=?", id);
    }

    public Map<String, Object> findVisible(Long roomId) {
        return one("select * from room_catalog where id=?", roomId);
    }
}
