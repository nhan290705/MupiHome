package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;
import static com.homestay.util.ServiceSupport.*;

import com.homestay.dto.request.ReportFilter;

@Repository
public class ReportRepository extends JdbcRepository {
    public ReportRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public Map<String, Object> roomStatus(ReportFilter f) {
        return one(SCOPE+ROOM_STATUS, args(f));
    }

    public Map<String, Object> totals(ReportFilter f) {
        return one(SCOPE+"""
          select (select count(*) from properties_in_scope where deleted_at is null) properties,
           (select count(*) from users where role='CUSTOMER') registered_customers,
           coalesce(sum(guest_count) filter(where (actual_check_in at time zone 'Asia/Ho_Chi_Minh')::date=local_now::date),0) arrivals,
           coalesce(sum(guest_count) filter(where (actual_check_out at time zone 'Asia/Ho_Chi_Minh')::date=local_now::date),0) departures
          from orders,bounds
          """, args(f));
    }

    public Map<String, Object> revenue(ReportFilter f, String period) {
        return one(SCOPE+"select coalesce(sum(least(total_amount,paid)),0) revenue from orders,bounds where status='CHECKED_OUT' and "+bucket("actual_check_out",period)+"=date_trunc('"+period+"',local_now)::date", args(f));
    }

    private static final String SCOPE="""
      with bounds as (select ?::timestamptz lo,?::timestamptz hi, now() at time zone 'Asia/Ho_Chi_Minh' local_now),
      properties_in_scope as (
        select p.* from properties p join branches h on h.id=p.branch_id where (?::bigint is null or p.id=?)
          and (?::text is null or h.slug=? or h.name ilike '%'||?||'%')),
      units as (select r.* from rooms r join properties_in_scope p on p.id=r.property_id
          where (?::bigint is null or r.id=?)),
      orders as (select b.*,s.paid from bookings b join properties_in_scope p on b.property_id=p.id
          join balances s on s.booking_id=b.id where (?::bigint is null or room_id=?)),
      booked as (select b.* from orders b,bounds where b.created_at>=lo and b.created_at<hi),
      cash as (select e.*,b.room_id,b.property_id,b.status from cash_events e join orders b on b.id=e.booking_id),
      receipts as (select * from cash,bounds where event_time>=lo and event_time<hi),
      transactions as (select p.* from payments p join orders b on b.id=p.booking_id,bounds where p.created_at>=lo and p.created_at<hi)
      """;
    private Object[] args(ReportFilter f){
        return new Object[]{f.fromDate().atStartOfDay(VN).toOffsetDateTime(),f.toDate().plusDays(1).atStartOfDay(VN).toOffsetDateTime(),
         f.propertyId(),f.propertyId(),f.city(),f.city(),f.city(),f.roomId(),f.roomId(),f.roomId(),f.roomId()};
    }
    private static final String FINANCE="""
      coalesce(sum(collected),0) collected,coalesce(sum(refunded),0) refunded,
      coalesce(sum(collected-refunded),0) net_cash
      """;
    private static final String STATS="""
      select count(*) bookings,count(distinct user_id) customers,round(avg(total_amount),2) average_booking,
       count(*) filter(where status='CANCELLED') cancelled,
       coalesce(round(100.0*count(*) filter(where status='CANCELLED')/nullif(count(*),0),2),0) cancellation_rate
      from booked
      """;
    private static final String ROOM_STATUS="""
      select count(*) rooms,count(*) filter(where state='AVAILABLE') available,count(*) filter(where state='ON_HOLD') on_hold,
       count(*) filter(where state='BOOKED') booked,count(*) filter(where state='OCCUPIED') occupied,
       count(*) filter(where state='MAINTENANCE') maintenance,count(*) filter(where state='CLEANING') cleaning,
       count(*) filter(where state='BLOCKED') blocked from (
        select case when r.status='MAINTENANCE' then 'MAINTENANCE' when r.status!='ACTIVE' or p.status!='ACTIVE' then 'BLOCKED'
          when k.kind is not null then k.kind when b.check_out<=now() then 'CLEANING'
          when b.status='PENDING_PAYMENT' then 'ON_HOLD' when b.status='CONFIRMED' then 'BOOKED'
          when b.status='CHECKED_IN' then 'OCCUPIED' else 'AVAILABLE' end state
        from units r join properties_in_scope p on r.property_id=p.id
        left join busy s on s.room_id=r.id and s.period @> now()
        left join bookings b on s.source='bookings' and b.id=s.source_id
        left join room_blocks k on s.source='room_blocks' and k.id=s.source_id
        where r.deleted_at is null and p.deleted_at is null) x
      """;
    private static String bucket(String column,String group){
        return "date_trunc('"+group+"',"+column+" at time zone 'Asia/Ho_Chi_Minh')::date";
    }
    private static String occupancy(String group){
        return """
         ,periods as (select greatest(lo,t) a,least(hi,t+interval '1 %1$s') z,t as bucket
          from bounds cross join lateral generate_series(date_trunc('%1$s',lo,'Asia/Ho_Chi_Minh'),hi-interval '1 microsecond',interval '1 %1$s') t),
         span as (select bucket,a,z,
           extract(epoch from (z-a))*(select count(*) from units u join properties_in_scope p on u.property_id=p.id
            where u.status='ACTIVE' and p.status='ACTIVE' and u.deleted_at is null and p.deleted_at is null) possible,
           coalesce((select sum(extract(epoch from least(z,k.end_at)-greatest(a,k.start_at))) from room_blocks k join units u on u.id=k.room_id
            join properties_in_scope p on u.property_id=p.id where k.status='ACTIVE' and u.status='ACTIVE' and p.status='ACTIVE'
            and u.deleted_at is null and p.deleted_at is null and k.start_at<z and k.end_at>a),0) blocked,
           coalesce((select sum(extract(epoch from least(z,coalesce(actual_check_out,now()))-greatest(a,actual_check_in)))
            from orders where status in ('CHECKED_IN','CHECKED_OUT') and actual_check_in<z and coalesce(actual_check_out,now())>a),0) used
           from periods)
         select (bucket at time zone 'Asia/Ho_Chi_Minh')::date period,round(used/3600,3) occupied_hours,
            round((possible-blocked)/3600,3) available_hours,round(blocked/3600,3) blocked_hours,
            coalesce(round(100*used/nullif(possible-blocked,0),2),0) occupancy_rate from span order by bucket
         """.formatted(group);
    }
    private static String revenue(String group){
        return """
          ,events as (select event_time,collected,refunded,0::numeric earned from receipts
           union all select actual_check_out,0,0,least(total_amount,paid) from orders,bounds
           where status='CHECKED_OUT' and actual_check_out>=lo and actual_check_out<hi)
          select %s as period,%s,sum(earned) revenue from events group by 1 order by 1
          """.formatted(bucket("event_time",group),FINANCE);
    }
    public List<Map<String, Object>> rows(String name,ReportFilter f){
        String group=f.groupBy().name().toLowerCase(Locale.ROOT);
        String sql=switch(name){
            case "revenue"->revenue(group);
            case "occupancy"->occupancy(group);
            case "room-status"->ROOM_STATUS;
            case "cancellation-rate"->STATS;
            case "bookings"->"select "+bucket("created_at",group)+" period,status,count(*) bookings,sum(total_amount) value from booked group by 1,2 order by 1,2";
            case "customer-statistics","customers"->"select "+bucket("created_at",group)+" period,count(distinct user_id) customers,count(*) bookings from booked group by 1 order by 1";
            case "payment-status","payments"->"select "+bucket("created_at",group)+" period,status,count(*) transactions,sum(amount) amount from transactions group by 1,2 order by 1,2";
            case "recent-bookings"->"select * from booked order by created_at desc limit 10";
            case "recent-payments"->"select * from transactions order by created_at desc limit 10";
            case "today-check-ins","today-check-outs"->"select b.* from orders b,bounds where "+bucket(name.endsWith("ins")?"check_in":"check_out","day")+"=local_now::date and status in ('CONFIRMED','CHECKED_IN','CHECKED_OUT') order by check_in";
            case "rental-types"->"select rental_type,count(*) bookings from booked group by 1";
            case "expiring-holds"->"select * from orders where status='PENDING_PAYMENT' and hold_expires_at>now() order by hold_expires_at limit 100";
            case "top-rooms","rooms"->"select room_id,count(*) bookings,sum(paid) net_cash from booked where status in ('CONFIRMED','CHECKED_IN','CHECKED_OUT') group by 1 order by 2 desc"+(name.startsWith("top")?" limit 10":"");
            case "properties","top-properties"->"select property_id,sum(least(paid,total_amount)) revenue,count(*) stays from orders,bounds where actual_check_out>=lo and actual_check_out<hi and status='CHECKED_OUT' group by 1 order by 2 desc"+(name.startsWith("top")?" limit 10":"");
            case "promotions"->"select promotion_id,count(*) uses,sum(discount_amount) discounts from booked where promotion_id is not null and "+BookingRepository.CLAIM+" group by 1";
            default->throw missing();
        };
        return rows(SCOPE+sql,args(f));
    }
    public Map<String, Object> summary(ReportFilter f){
        return one(SCOPE+"select * from ("+STATS+") b cross join (select "+FINANCE+" from receipts) c cross join (select coalesce(sum(least(total_amount,paid)),0) revenue from orders,bounds where actual_check_out>=lo and actual_check_out<hi and status='CHECKED_OUT') r",args(f));
    }

}
