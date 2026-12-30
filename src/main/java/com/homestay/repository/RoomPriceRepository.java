package com.homestay.repository;

import java.util.*;
import java.time.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import com.homestay.dto.request.PriceForm;

@Repository
public class RoomPriceRepository extends ManagedRepository {
    public RoomPriceRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "room_prices");
    }

    public long countOverlaps(PriceForm p, Long key, Map<String, Object> fields) {
        return number("""
              select count(*) from room_prices where room_id=? and id<>? and is_active and deleted_at is null and coalesce(priority,0)=?
              and daterange(start_date,end_date,'[]') && daterange(?,?,'[]')
              and daterange(booking_start_date,booking_end_date,'[]') && daterange(?,?,'[]')
              and (days_of_week is null or ?::smallint[] is null or days_of_week && ?::smallint[])
              and ((price_daily is not null and ?) or (price_3_hours is not null and ?) or (price_extra_hour is not null and ?))
              """, p.roomId(), key==null?0:key, fields.get("priority"), p.startDate(), p.endDate(), p.bookingStartDate(), p.bookingEndDate(), fields.get("days_of_week"), fields.get("days_of_week"), p.priceDaily()!=null, p.price3Hours()!=null, p.priceExtraHour()!=null);
    }

    public Map<String, Object> requireExtra(Long id) {
        return one("select id from room_prices where id=? and price_daily is null and price_3_hours is null and price_extra_hour is not null for update", id);
    }

    public List<Map<String, Object>> forRoom(Long roomId) {
        return rows("select * from room_prices where is_active and deleted_at is null and room_id=? order by priority desc", roomId);
    }

    public List<Map<String, Object>> dailyRates(LocalDate start, LocalDate end, Long roomId) {
        return rows("""
          select d::date as date,coalesce(rate.price_daily,case when extract(isodow from d)>=6 then r.weekend_price end,r.price_daily) as daily,
          coalesce(rate.price_3_hours,r.price_3_hours) as hourly,coalesce(rate.price_extra_hour,r.price_extra_hour) as extra,rate.rule_ids
          from rooms r cross join generate_series(?::date,?::date,interval '1 day') d
          left join lateral (select
             (array_agg(price_daily order by priority desc nulls last,id desc) filter(where price_daily is not null))[1] price_daily,
             (array_agg(price_3_hours order by priority desc nulls last,id desc) filter(where price_3_hours is not null))[1] price_3_hours,
             (array_agg(price_extra_hour order by priority desc nulls last,id desc) filter(where price_extra_hour is not null))[1] price_extra_hour,
             array_agg(id order by priority desc nulls last,id desc) rule_ids
             from room_prices p where p.room_id=r.id and p.is_active and p.deleted_at is null
           and (start_date is null or d::date>=start_date) and (end_date is null or d::date<=end_date)
           and (days_of_week is null or extract(isodow from d)=any(days_of_week))
           and (booking_start_date is null or booking_start_date<=(now() at time zone 'Asia/Ho_Chi_Minh')::date)
           and (booking_end_date is null or booking_end_date>=(now() at time zone 'Asia/Ho_Chi_Minh')::date)
           ) rate on true where r.id=? order by d
          """, start, end, roomId);
    }
}
