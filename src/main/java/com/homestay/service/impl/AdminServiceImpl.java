package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.AmenityForm;
import com.homestay.dto.request.FeeForm;
import com.homestay.dto.request.Flag;
import com.homestay.dto.request.Ids;
import com.homestay.dto.request.Note;
import com.homestay.dto.request.PriceForm;
import com.homestay.dto.request.Prices;
import com.homestay.dto.request.PromoForm;
import com.homestay.dto.request.RoomForm;
import java.util.*;
import java.math.*;
import java.time.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.homestay.util.ServiceSupport.*;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {
    private final AmenityRepository amenityRepository;
    private final AuditLogRepository auditLogRepository;
    private final BookingRepository bookingRepository;
    private final MediaRepository mediaRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyAmenityRepository propertyAmenityRepository;
    private final PropertyImageRepository propertyImageRepository;
    private final RoomRepository roomRepository;
    private final RoomAmenityRepository roomAmenityRepository;
    private final RoomImageRepository roomImageRepository;
    private final RoomPriceRepository roomPriceRepository;
    private final TranslationRepository translationRepository;
    private final List<ManagedRepository> resources;
    private final Schedule schedule;

    public AdminServiceImpl(AmenityRepository amenityRepository,
            AuditLogRepository auditLogRepository,
            BookingRepository bookingRepository,
            MediaRepository mediaRepository,
            PropertyRepository propertyRepository,
            PropertyAmenityRepository propertyAmenityRepository,
            PropertyImageRepository propertyImageRepository,
            RoomRepository roomRepository,
            RoomAmenityRepository roomAmenityRepository,
            RoomImageRepository roomImageRepository,
            RoomPriceRepository roomPriceRepository,
            TranslationRepository translationRepository,
            List<ManagedRepository> resources,Schedule schedule){
        this.amenityRepository = amenityRepository;
        this.auditLogRepository = auditLogRepository;
        this.bookingRepository = bookingRepository;
        this.mediaRepository = mediaRepository;
        this.propertyRepository = propertyRepository;
        this.propertyAmenityRepository = propertyAmenityRepository;
        this.propertyImageRepository = propertyImageRepository;
        this.roomRepository = roomRepository;
        this.roomAmenityRepository = roomAmenityRepository;
        this.roomImageRepository = roomImageRepository;
        this.roomPriceRepository = roomPriceRepository;
        this.translationRepository = translationRepository;
        this.resources = resources;
        this.schedule=schedule;
    }
    // Identifiers are server constants. Only values from typed request records become SQL parameters.
    private ManagedRepository managed(String table) {
        return resources.stream().filter(repository -> repository.table().equals(table))
                .findFirst().orElseThrow(() -> bad("Danh mục sai"));
    }

    @Override
    public Object list(String name,int page,int n,String keyword,String filter,Object value){
        return managed(name).list(page, n, keyword, filter, value);
    }

    @Override
    public Map<String, Object> get(String t,long key){return managed(t).get(key);}
    private Map<String, Object> lock(String t,long key){return managed(t).lock(key);}
    private void future(String table,long key){
        if(table.equals("properties")){
            roomRepository.lockByProperty(key);
        }
        if(bookingRepository.countActive(table, key)>0)
            throw conflict("Còn đơn đang hoạt động");
    }

    @Override
    public Object save(String t,Long key,Record form){
        var fields=new LinkedHashMap<String, Object>();
        for(var c:form.getClass().getRecordComponents()){
            String col=c.getName().replaceAll("([A-Z0-9])","_$1").toLowerCase(Locale.ROOT);
            try{
                var value=c.getAccessor().invoke(form);
                if(value instanceof List<?> days)value=days.stream().map(x->((Number)x).shortValue()).toArray(Short[]::new);
                if(value!=null||key!=null&&!Set.of("is_active","status","cleaning_minutes","cancel_hours","is_featured","allow_daily","allow_3_hours").contains(col))fields.put(col,value);
            }catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
        }
        if(form instanceof PriceForm p){
            schedule.lock(p.roomId());
            if(p.startDate().isAfter(p.endDate())||p.bookingStartDate()!=null&&p.bookingEndDate()!=null&&p.bookingStartDate().isAfter(p.bookingEndDate())
              ||p.priceDaily()==null&&p.price3Hours()==null&&p.priceExtraHour()==null)throw bad("Kiểm tra ngày và giá");
            fields.put("priority",Objects.requireNonNullElse(p.priority(),0));
            if(!Boolean.FALSE.equals(p.isActive())&&roomPriceRepository.countOverlaps(p, key, fields)>0)
                throw conflict("Quy tắc giá trùng cùng độ ưu tiên");
        }
        if(form instanceof PromoForm p){
            fields.put("code",p.code().strip());
            if(p.propertyId()!=null&&p.roomId()!=null)roomRepository.requireProperty(p.propertyId(), p.roomId());
            if(!p.startsAt().isBefore(p.endsAt())||p.discountType().equals("PERCENT")&&p.discountValue().compareTo(BigDecimal.valueOf(100))>0)throw bad("Giá trị hoặc thời hạn ưu đãi sai");
        }
        if(form instanceof FeeForm f){
            if(f.startDate().isAfter(f.endDate()))throw bad("Khoảng phụ thu sai");
            if(f.propertyId()!=null&&f.roomId()!=null)roomRepository.requireProperty(f.propertyId(), f.roomId());
        }
        if(form instanceof AmenityForm a&&a.iconUrl()!=null)mediaRepository.requireIcon(a.iconUrl());
        if(form instanceof RoomForm r){
            propertyRepository.lockActive(r.propertyId());
            if(key==null){
                fields.putIfAbsent("allow_daily",r.priceDaily()!=null);fields.putIfAbsent("allow_3_hours",r.price3Hours()!=null);
            }
        }
        if(key!=null){
            var before=lock(t,key);
            if(before.get("deletedAt")!=null)throw conflict("Cần khôi phục trước");
            if((t.equals("rooms")||t.equals("properties"))&&(!"ACTIVE".equals(fields.getOrDefault("status","ACTIVE"))||
              t.equals("rooms")&&!Objects.equals(fields.get("property_id"),before.get("propertyId"))))future(t,key);
        }else{
            if(t.equals("rooms")||t.equals("properties"))fields.putIfAbsent("status","ACTIVE");
            if(t.equals("properties"))fields.put("timezone","Asia/Ho_Chi_Minh");
            if(Set.of("rooms","room_prices","translations").contains(t))fields.put("created_at",OffsetDateTime.now());
            if(Set.of("amenities","room_prices","promotions","surcharges").contains(t))fields.putIfAbsent("is_active",true);
        }
        if(Set.of("rooms","translations").contains(t))fields.put("updated_at",OffsetDateTime.now());
        return persist(t,key,fields);
    }
    private Object persist(String t,Long key,Map<String, Object> values){
        var row=managed(t).save(key, values);
        auditLogRepository.audit(key==null?"CREATE":"UPDATE", t, id(row,"id"), values);return row;
    }

    @Override
    public Object extra(Long key,PriceForm form){
        if(form.priceExtraHour()==null||form.priceDaily()!=null||form.price3Hours()!=null)throw bad("Chỉ nhập giá thêm giờ");
        if(key!=null)extraOnly(key);
        return save("room_prices",key,form);
    }
    private void extraOnly(long key){
        roomPriceRepository.requireExtra(key);
    }

    @Override
    public Object removeExtra(long key){
        extraOnly(key);return deactivate("room_prices",key,"INACTIVE",true,false);
    }

    @Override
    public Object bulk(Prices body){
        schedule.lock(body.prices().stream().mapToLong(PriceForm::roomId).toArray());
        return body.prices().stream().map(p->save("room_prices",null,p)).toList();
    }

    @Override
    public Object deactivate(String t,long key,String status,boolean delete,boolean restore){
        var old=lock(t,key);
        if(t.equals("translations")){
            translationRepository.delete(key);auditLogRepository.audit("DELETE", t, key, old);return Map.of("deleted",key);
        }
        boolean room=t.equals("rooms"),operational=room||t.equals("properties");
        if(!Set.of("ACTIVE","INACTIVE").contains(status)&&!(room&&status.equals("MAINTENANCE")))throw bad("Trạng thái sai");
        if(old.get("deletedAt")!=null&&!restore)throw conflict("Đã xóa");
        if(operational&&!status.equals("ACTIVE"))future(t,key);
        var patch=new LinkedHashMap<String, Object>();
        if(operational)patch.put("status",status);else patch.put("is_active",status.equals("ACTIVE"));
        if(delete||restore)patch.put("deleted_at",delete?OffsetDateTime.now():null);
        return persist(t,key,patch);
    }

    @Override
    public Object feature(long key,Flag body){return persist("rooms",key,Map.of("is_featured",body.value()));}

    @Override
    public Object duplicate(long key){
        var room=lock("rooms",key);
        if(room.get("deletedAt")!=null)throw conflict("Phòng đã xóa");
        String suffix="-"+UUID.randomUUID().toString().substring(0,8);
        var copy=roomRepository.duplicate(suffix, key);
        roomImageRepository.copyTo(copy.get("id"), key);
        roomAmenityRepository.copyTo(copy.get("id"), key);
        auditLogRepository.audit("DUPLICATE", "rooms", key, copy.get("id"));return copy;
    }

    @Override
    public Object links(String type,long key,String action,Long image,Ids ids){
        boolean room = type.equals("room");
        String table = room ? "rooms" : "properties";
        String images = type + "_images";
        ImageLinkRepository album = room ? roomImageRepository : propertyImageRepository;
        AmenityLinkRepository amenityLinks = room ? roomAmenityRepository : propertyAmenityRepository;
        lock(table,key);
        if(action.equals("amenities")){
            if(ids!=null){
                amenityLinks.clear(key);
                for(long a:ids.ids()){
                    amenityRepository.requireActive(a);
                    amenityLinks.link(key, a);
                }
                auditLogRepository.audit("AMENITIES", table, key, ids);
            }
            return amenityLinks.list(key);
        }
        if(action.equals("images"))return album.list(key);
        if(action.equals("add")){
            String url=(String)mediaRepository.lockForUse(image).get("imageUrl");
            album.append(key, url);
        }else if(action.equals("delete")){
            if(album.unlink(key, image)==0)throw missing();
        }else{
            var order=new ArrayList<>(album.list(key).stream().map(r->id(r,"id")).toList());
            if(ids!=null){
                if(order.size()!=ids.ids().size()||!new HashSet<>(order).equals(new HashSet<>(ids.ids())))throw bad("Cần đủ ID của album");
                order=new ArrayList<>(ids.ids());
            }else{
                if(!order.remove(image))throw missing();
                order.add(0,image);
            }
            for(int i=0;i<order.size();i++)album.reorder(i, order.get(i));
        }
        auditLogRepository.audit(action, images, key, ids==null?image:ids);
        return album.list(key);
    }

    @Override
    public Object promo(long key,boolean stats){
        return bookingRepository.promotionUsage(stats, key);
    }

    @Override
    public Object translations(String type,long key){return translationRepository.forEntity(type, key);}

    @Override
    public Object moderate(long key,Flag flag,Note body,boolean create){
        var r=lock("reviews",key);
        if(flag!=null)return persist("reviews",key,Map.of("visible",flag.value()));
        if((r.get("reply")==null)!=create)throw conflict("Kiểm tra trạng thái trả lời");
        return persist("reviews",key,Collections.singletonMap("reply",body==null?null:body.reason()));
    }
}
