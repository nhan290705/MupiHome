package com.homestay.repository;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class PromotionRepository extends ManagedRepository {
    public PromotionRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "promotions");
    }

    public List<Map<String, Object>> featured() {
        return rows("select * from promotions p where is_active and deleted_at is null and starts_at<=now() and ends_at>now() and (usage_limit is null or usage_limit>(select count(*) from bookings where promotion_id=p.id and "+BookingRepository.CLAIM+"))");
    }

    public List<Map<String, Object>> available(Long property, Long room, BigDecimal amount, Long userId) {
        return rows("""
          select p.* from promotions p where p.is_active and p.deleted_at is null and p.starts_at<=now() and p.ends_at>now()
          and (p.property_id is null or ?::bigint is null or p.property_id=?)
          and (p.room_id is null or ?::bigint is null or p.room_id=?)
          and (?::numeric is null or coalesce(p.min_amount,0)<=?)
          and (p.usage_limit is null or p.usage_limit>(select count(*) from bookings where promotion_id=p.id and %s))
          and (p.user_limit is null or p.user_limit>(select count(*) from bookings where promotion_id=p.id and user_id=? and %s))
          order by p.ends_at
          """.formatted(BookingRepository.CLAIM,BookingRepository.CLAIM), property, property, room, room, amount, amount, userId);
    }

    public List<Map<String, Object>> current(Long id) {
        return rows("select p.* from promotions p where is_active and deleted_at is null and starts_at<=now() and ends_at>now() and (?::bigint is null or id=?) and (usage_limit is null or usage_limit>(select count(*) from bookings where promotion_id=p.id and "+BookingRepository.CLAIM+"))", id, id);
    }

    public Map<String, Object> findForQuote(boolean reserve, String code, Long roomId, Object propertyId) {
        return one("""
                select * from promotions where lower(code)=lower(?) and is_active and deleted_at is null
                and starts_at<=clock_timestamp() and ends_at>clock_timestamp() and (room_id is null or room_id=?)
                and (property_id is null or property_id=?)
                """+(reserve?" for update":""), code, roomId, propertyId);
    }
}
