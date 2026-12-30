package com.homestay.repository;

import java.util.*;
import java.time.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class RoomBlockRepository extends ManagedRepository {
    public RoomBlockRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "room_blocks");
    }

    public int scheduleCleaning(Object roomId, OffsetDateTime start, OffsetDateTime end) {
        return run("insert into room_blocks(room_id,start_at,end_at,status,kind,reason,created_at) values(?,?,?,'ACTIVE','CLEANING','Dọn sau trả phòng',now())", roomId, start, end);
    }

    public Map<String, Object> roomForBlock(Long id) {
        return one("select room_id from room_blocks where id=?", id);
    }

    public Map<String, Object> create(Long roomId, OffsetDateTime start, OffsetDateTime end, String kind, String reason) {
        return one("insert into room_blocks(room_id,start_at,end_at,kind,status,reason,created_at) values(?,?,?,?,'ACTIVE',?,now()) returning *", roomId, start, end, kind, reason);
    }

    public Map<String, Object> update(Long roomId, OffsetDateTime start, OffsetDateTime end, String kind, String reason, Long id, Long oldRoom) {
        return one("update room_blocks set room_id=?,start_at=?,end_at=?,kind=?,reason=? where id=? and room_id=? and status='ACTIVE' returning *", roomId, start, end, kind, reason, id, oldRoom);
    }

    public Map<String, Object> findById(Long id) {
        return one("select * from room_blocks where id=?", id);
    }

    public Map<String, Object> release(Long id, Long roomId) {
        return one("update room_blocks set status='CANCELLED' where id=? and status='ACTIVE' and room_id=? returning *", id, roomId);
    }

    public List<Map<String, Object>> search(Long room, int limit, int offset) {
        return rows("select *"+" from room_blocks where (?::bigint is null or room_id=?)"+" order by id desc limit ? offset ?", room, room, limit, offset);
    }

    public long countMatching(Long room) {
        return number("select count(*)"+" from room_blocks where (?::bigint is null or room_id=?)", room, room);
    }

    public long countConflicts(Long roomId, OffsetDateTime start, OffsetDateTime end, String source, Long ignoredId) {
        return number("select count(*) from busy where room_id=? and period && tstzrange(?,?,'[)') and not(source=? and source_id=?)", roomId, start, end, source, ignoredId);
    }
}
