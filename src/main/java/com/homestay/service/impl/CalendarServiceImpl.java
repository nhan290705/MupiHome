package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.Block;
import com.homestay.dto.request.Blocks;
import com.homestay.dto.request.Search;
import com.homestay.dto.request.Stay;
import com.homestay.dto.response.Segment;
import com.homestay.enums.RentalType;
import java.util.*;
import java.time.*;
import java.util.stream.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.homestay.util.ServiceSupport.*;

@Service
@Transactional
public class CalendarServiceImpl implements CalendarService {
    private final AuditLogRepository auditLogRepository;
    private final RoomRepository roomRepository;
    private final RoomBlockRepository roomBlockRepository;
    private final CatalogQuery catalog;
    private final Schedule schedule;

    public CalendarServiceImpl(AuditLogRepository auditLogRepository,
            RoomRepository roomRepository,
            RoomBlockRepository roomBlockRepository,
            CatalogQuery catalog,Schedule schedule){
        this.auditLogRepository = auditLogRepository;
        this.roomRepository = roomRepository;
        this.roomBlockRepository = roomBlockRepository;
        this.catalog=catalog;
        this.schedule=schedule;
    }

    @Override
    public Object block(Long key,Block body){
        long room=body.roomId(),old=key==null?room:id(roomBlockRepository.roomForBlock(key),"roomId");
        schedule.lock(old,room);
        if(!schedule.free(room,body.startAt(),body.endAt(),"room_blocks",key==null?0:key))throw conflict(OVERLAP);
        var row=key==null?roomBlockRepository.create(room, body.startAt(), body.endAt(), body.kind(), body.reason()):
          roomBlockRepository.update(room, body.startAt(), body.endAt(), body.kind(), body.reason(), key, old);
        auditLogRepository.audit("BLOCK", "room_blocks", id(row,"id"), body);return row;
    }

    @Override
    public Object bulk(Blocks body){
        schedule.lock(body.blocks().stream().mapToLong(Block::roomId).toArray());
        return body.blocks().stream().map(x->block(null,x)).toList();
    }

    @Override
    public Map<String, Object> get(long key){return roomBlockRepository.findById(key);}

    @Override
    public Object release(long key){
        long room=id(get(key),"roomId");schedule.lock(room);
        var row=roomBlockRepository.release(key, room);
        auditLogRepository.audit("UNBLOCK", "room_blocks", key, row);return row;
    }

    @Override
    public Object list(Long room,int page,int n){
        return page(roomBlockRepository.search(room, size(n), offset(page,n)),page,n,roomBlockRepository.countMatching(room));
    }

    @Override
    public Object search(Search filter,Long property,String slug){
        return catalog.search(filter,true,false,slug==null?property:Long.valueOf(id(catalog.find(false,slug),"id")),false,true);
    }

    @Override
    public Object check(String slug,Long key,OffsetDateTime from,OffsetDateTime to,int guests,RentalType type){
        if(guests<1)throw bad("Số khách sai");
        return schedule.check(new Stay(key==null?id(catalog.find(true,slug),"id"):key,type,from,to,guests,null));
    }

    private void add(List<Segment> list,OffsetDateTime from,OffsetDateTime to,String state,Long booking,boolean admin,String filter){
        if(from.isBefore(to)&&(filter==null||filter.equalsIgnoreCase(state)))list.add(new Segment(from,to,admin?state:state.equals("AVAILABLE")?state:"UNAVAILABLE",admin?booking:null));
    }

    @Override
    public Object timeline(Long room,Long property,OffsetDateTime from,OffsetDateTime to,String filter,boolean admin,String slug){
        if(from==null)from=LocalDate.now(VN).atStartOfDay(VN).toOffsetDateTime();
        if(to==null)to=from.plusDays(7);
        if(!from.isBefore(to)||from.plusDays(366).isBefore(to))throw bad("Khoảng lịch tối đa 366 ngày");
        if(!admin)room=id(catalog.find(true,slug==null?room.toString():slug),"id");
        var rows=roomRepository.timeline(from, to, room, property);
        var result=new ArrayList<Object>();
        for(var group:rows.stream().collect(Collectors.groupingBy(r->id(r,"id"),LinkedHashMap::new,Collectors.toList())).values()){
            var info=group.get(0);
            String gap="MAINTENANCE".equals(info.get("status"))?"MAINTENANCE":"ACTIVE".equals(info.get("status"))&&"ACTIVE".equals(info.get("propertyStatus"))&&"ACTIVE".equals(info.get("branchStatus"))?"AVAILABLE":"BLOCKED";
            var list=new ArrayList<Segment>();var cursor=from;
            for(var r:group){
                if(r.get("sourceId")==null)continue;
                var start=(OffsetDateTime)r.get("first");var end=(OffsetDateTime)r.get("last");
                var out=(OffsetDateTime)r.get("checkOut");
                add(list,cursor,start,gap,null,admin,filter);
                if(out!=null&&out.isBefore(end)){
                    add(list,start,out,(String)r.get("state"),(Long)r.get("bookingId"),admin,filter);
                    add(list,out.isAfter(start)?out:start,end,"CLEANING",null,admin,filter);
                }else add(list,start,end,(String)r.get("state"),(Long)r.get("bookingId"),admin,filter);
                cursor=end;
            }
            add(list,cursor,to,gap,null,admin,filter);
            if(filter==null||!list.isEmpty())result.add(Map.of("roomId",info.get("id"),"operation",info.get("status"),"intervals",list));
        }
        return result;
    }
}
