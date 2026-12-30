package com.homestay.repository;

import java.util.*;
import com.homestay.dto.request.Search;
import com.homestay.enums.RentalType;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;
import static com.homestay.util.ServiceSupport.*;

@Repository
public class CatalogRepository extends JdbcRepository {
    public CatalogRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json);
    }

    public List<String> images(String type, long key) {
        return jdbc.queryForList("select image_url from "+type+"_images where "+type+"_id=? order by sort_order,id",String.class,key);
    }

    public Map<String, Object> findBySlug(boolean room, String slug) {
        return one("select * from "+(room?"room_catalog":"property_catalog")+" where lower(slug)=lower(?)"+(room?" or id::text=?":""), room?new Object[]{slug,slug}:new Object[]{slug});
    }

    private List<Map<String, Object>> search(String sql, String order, int n, int off, Object[] args) {
        return rows(sql+" order by "+order+",id limit "+n+" offset "+off, args);
    }

    private long countMatching(String sql, Object[] args) {
        return number("select count(*) from ("+sql+") c", args);
    }

    public record Matches(List<Map<String, Object>> content, int page, int size, Long total) {}

    public Matches find(Search f, boolean room, boolean legacy, Long property,
                        boolean featured, boolean available, boolean map) {
        var w=new Where();
        if(map)w.add("c.latitude is not null and c.longitude is not null");
        boolean geo=f.latitude()!=null;
        String distance=geo?"6371*acos(least(1,greatest(-1,sin(radians(?))*sin(radians(c.latitude))+cos(radians(?))*cos(radians(c.latitude))*cos(radians(c.longitude-?)))))":"null::float";
        if(geo){Collections.addAll(w.args,f.latitude(),f.latitude(),f.longitude());w.add("c.latitude is not null and c.longitude is not null");}
        w.add("c.branch_slug=?",f.branchSlug());
        w.add("(c.city ilike '%'||?||'%' or c.branch_slug=?)",f.city(),f.city());
        w.add("concat_ws(' ',c.name,c.address,c.description"+(room?",c.room_code":"")+") ilike '%'||?||'%'",f.keyword());
        w.add("c.is_featured=?",featured?Boolean.TRUE:f.featured());
        w.add(room?"c.property_id=?":"c.id=?",property==null?f.propertyId():property);
        w.add(room?"c.property_slug=?":"c.slug=?",f.propertySlug());
        var ids=f.amenityIds()!=null?f.amenityIds():f.amenities();
        String t=room?"room":"property";
        if(ids!=null&&!ids.isEmpty())w.add("array(select a.id from "+t+"_amenities x join amenities a on x.amenity_id=a.id where x."+t+"_id=c.id and a.is_active and a.deleted_at is null) @> ?::bigint[]",(Object)ids.toArray(Long[]::new));
        int before=w.sql.length();
        String r=room?"c.":"r.";
        if(!room)w.sql.append(" and exists(select 1 from room_catalog r where r.property_id=c.id");
        int start=w.sql.length();
        w.add("upper("+r+"room_code)=upper(?)",f.roomCode());
        w.add(r+"bed_count>=?",f.bedCount());w.add(r+"max_guests>=?",f.guests());
        w.add(r+"area>=?",f.minArea());w.add(r+"area<=?",f.maxArea());
        String price=f.rentalType()==RentalType.THREE_HOURS?"price_3_hours":"price_daily";
        w.add(r+price+">=?",f.minPrice());w.add(r+price+"<=?",f.maxPrice());
        if(f.rentalType()!=null)w.add(r+(f.rentalType()==RentalType.THREE_HOURS?"allow_3_hours":"allow_daily"));
        if(available||Boolean.TRUE.equals(f.availableOnly())||f.checkIn()!=null||f.checkOut()!=null){
            w.add(r+"max_guests>=?",Objects.requireNonNullElse(f.guests(),1));
            w.add("not exists(select from busy s where s.room_id="+r+"id and period && tstzrange(?,?::timestamptz+make_interval(mins=>"+r+"cleaning_minutes),'[)'))",f.checkIn(),f.checkOut());
        }
        if(!room){if(start==w.sql.length())w.sql.setLength(before);else w.sql.append(")");}
        String sql="select * from (select c.*,"+distance+" as distance from "+t+"_catalog c where "+w.sql+") results";
        if(f.radius()!=null){sql+=" where distance<=?";w.args.add(f.radius());}
        String order=switch(Objects.requireNonNullElse(f.sort(),geo?"distance":"id")){
            case "price,asc","priceAsc","price"->room?price:"min_price";
            case "price,desc","priceDesc"->(room?price:"min_price")+" desc nulls last";
            case "rating","rating,desc"->"rating desc nulls last";case "distance"->"distance";case "name","name,asc"->"name";
            case "id","id,asc"->"id";case "newest","id,desc"->"id desc";default->throw bad("sort không hợp lệ");};
        int page=Objects.requireNonNullElse(f.page(),0),n=size(Objects.requireNonNullElse(f.size(),Objects.requireNonNullElse(f.limit(),legacy?100:20)));
        int off=f.offset()==null?offset(page,n):f.offset();
        var result = search(sql, order, n, off, w.args.toArray());
        Long total = legacy && f.page() == null && f.size() == null ? null : countMatching(sql, w.args.toArray());
        return new Matches(result, page, n, total);
    }
}
