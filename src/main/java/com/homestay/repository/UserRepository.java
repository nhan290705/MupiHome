package com.homestay.repository;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;
import static com.homestay.util.ServiceSupport.*;

@Repository
public class UserRepository extends JdbcRepository {
    public UserRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    static final String SAFE="id,username,full_name,email,phone,avatar_url,status,role,created_at,updated_at";

    public Map<String, Object> requireCustomer(Long id) {
        return one("select id from users where id=? and role='CUSTOMER' and status='ACTIVE'", id);
    }

    public Map<String, Object> profile(boolean admin, Long userId) {
        return one("select "+SAFE+(admin?"":",latitude,longitude,location_updated_at")+" from users where id=?"+(admin?" and role='CUSTOMER'":""), userId);
    }

    public int updateProfile(String name, String phone, Long userId) {
        return run("update users set full_name=?,phone=?,updated_at=now() where id=?", name, phone, userId);
    }

    public int updateAvatar(Object url, Long userId) {
        return run("update users set avatar_url=?,updated_at=now() where id=?", url, userId);
    }

    public int updateLocation(BigDecimal latitude, BigDecimal longitude, Long userId) {
        return run("update users set latitude=?,longitude=?,location_updated_at=now(),updated_at=now() where id=?", latitude, longitude, userId);
    }

    public int setStatus(String status, Long userId) {
        return run("update users set status=?,auth_version=auth_version+1,updated_at=now() where id=?", status, userId);
    }

    private List<Map<String, Object>> search(String condition, int limit, int offset, Object[] args) {
        return rows("select "+SAFE+" from users where "+condition+" order by id desc limit "+limit+" offset "+offset, args);
    }

    private long countMatching(String condition, Object[] args) {
        return number("select count(*) from users where "+condition, args);
    }

    public Map<String, Object> statistics(Long userId) {
        return one("select count(*) bookings,sum(paid) paid from bookings b join balances p on b.id=p.booking_id where user_id=?", userId);
    }

    public List<Map<String, Object>> history(String type, Long userId, int limit, int offset) {
        return rows("select *"+historySource(type)+" order by id desc limit ? offset ?", userId, limit, offset);
    }

    public long countHistory(String type, Long userId) {
        return number("select count(*)"+historySource(type), userId);
    }

    private String historySource(String type) {
        String sql=switch(type){
            case "reviews"->"select v.* from reviews v join bookings b on v.booking_id=b.id where b.user_id=? and v.deleted_at is null";
            case "payments"->"select p.* from payments p join bookings b on p.booking_id=b.id where b.user_id=?";
            case "bookings"->"select * from bookings where user_id=?";
            case "notifications"->"select * from notifications where user_id=? and deleted_at is null";
            case "favorites"->"select r.* from room_catalog r join favorites f on f.room_id=r.id where f.user_id=?";
            case "statistics"->"select count(*) bookings,sum(paid) paid from bookings b join balances p on b.id=p.booking_id where user_id=?";
            default->throw missing();};
        return " from ("+sql+") results";
    }

    public com.homestay.dto.response.Page customers(int page,int n,String keyword,String status) {
        var w=new Where();
        w.add("role='CUSTOMER'");w.add("status=?",status);
        w.add("concat_ws(' ',username,email,full_name,phone) ilike '%'||?||'%'",keyword);
        return page(search(w.sql.toString(), size(n), offset(page,n), w.args.toArray()),page,n,countMatching(w.sql.toString(), w.args.toArray()));
    }
}
