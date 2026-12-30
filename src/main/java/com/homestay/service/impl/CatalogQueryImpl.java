package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.Search;
import com.homestay.dto.request.Stay;
import com.homestay.enums.RentalType;
import java.util.*;
import java.time.*;
import java.util.stream.*;

import org.springframework.stereotype.Service;
import static com.homestay.util.ServiceSupport.*;

import org.springframework.web.context.request.*;

@Service
public class CatalogQueryImpl implements CatalogQuery {
    private final AmenityRepository amenityRepository;
    private final BannerRepository bannerRepository;
    private final BranchRepository branchRepository;
    private final CatalogRepository catalogRepository;
    private final PromotionRepository promotionRepository;
    private final PropertyRepository propertyRepository;
    private final ReviewRepository reviewRepository;
    private final RoomRepository roomRepository;
    private final RoomPriceRepository roomPriceRepository;
    private final SurchargeRepository surchargeRepository;
    private final TranslationRepository translationRepository;

    public CatalogQueryImpl(AmenityRepository amenityRepository,
            BannerRepository bannerRepository,
            BranchRepository branchRepository,
            CatalogRepository catalogRepository,
            PromotionRepository promotionRepository,
            PropertyRepository propertyRepository,
            ReviewRepository reviewRepository,
            RoomRepository roomRepository,
            RoomPriceRepository roomPriceRepository,
            SurchargeRepository surchargeRepository,
            TranslationRepository translationRepository){
        this.amenityRepository = amenityRepository;
        this.bannerRepository = bannerRepository;
        this.branchRepository = branchRepository;
        this.catalogRepository = catalogRepository;
        this.promotionRepository = promotionRepository;
        this.propertyRepository = propertyRepository;
        this.reviewRepository = reviewRepository;
        this.roomRepository = roomRepository;
        this.roomPriceRepository = roomPriceRepository;
        this.surchargeRepository = surchargeRepository;
        this.translationRepository = translationRepository;
        }

    @Override
    public List<Map<String, Object>> translate(String type,List<Map<String, Object>> rows){
        if(rows.isEmpty()||!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attr))return rows;
        var req=attr.getRequest();
        String lang=Objects.requireNonNullElse(req.getParameter("lang"),Objects.requireNonNullElse(req.getHeader("Accept-Language"),"vi"))
                .split("[-,;]",2)[0].trim().toLowerCase(Locale.ROOT);
        var index=rows.stream().collect(Collectors.toMap(x->id(x,"id"),x->x));
        for(var t:translationRepository.forLanguage(type, lang, index.keySet().toArray(Long[]::new)))
            index.get(id(t,"entityId")).put(t.get("fieldName").toString(),t.get("translatedValue"));
        return rows;
    }

    @Override
    public Map<String, Object> find(boolean room,String slug){

        var row=catalogRepository.findBySlug(room, slug);
        return translate(room?"ROOM":"PROPERTY",List.of(row)).get(0);
    }

    @Override
    public List<Map<String, Object>> amenities(String type,long key){
        return translate("AMENITY",amenityRepository.active(type, key));
    }

    @Override
    public Object detail(boolean room,String slug,String part){
        var row=find(room,slug);
        long key=id(row,"id");
        String type=room?"room":"property";
        if(part.equals("reviews"))return reviewRepository.forTarget(type, key);
        var images=catalogRepository.images(type,key);
        if(part.equals("images"))return images;
        var amenities=amenities(type,key);
        if(part.equals("amenities"))return amenities;
        var result=new LinkedHashMap<String, Object>();
        result.put(type,row);result.put("images",images);result.put("amenities",amenities);
        if(room){
            result.put("property",find(false,(String)row.get("propertySlug")));
            result.put("prices",rates(key,"all"));
        }else result.put("rooms",translate("ROOM",roomRepository.listByProperty(key)));
        return result;
    }

    @Override
    public Object similar(String slug){
        var room=find(true,slug);
        return translate("ROOM",roomRepository.similar(room.get("propertyId"), room.get("id")));
    }

    @Override
    public Object rates(long room,String part){
        var row=find(true,""+room);
        var fees=translate("SURCHARGE",surchargeRepository.forRoom(room, row.get("propertyId")));
        if(part.equals("surcharges"))return fees;
        var prices=translate("ROOM_PRICE",roomPriceRepository.forRoom(room));
        var data=new LinkedHashMap<String, Object>();
        for(String k:List.of("priceDaily","price3Hours","priceExtraHour","weekendPrice"))
            if(!(part.equals("daily")&&k.equals("price3Hours")||part.equals("three-hours")&&Set.of("priceDaily","weekendPrice").contains(k)))data.put(k,row.get(k));
        data.put("rules",prices);data.put("surcharges",fees);return data;
    }

    @Override
    public Object geo(Search f,boolean nearby){
        if(nearby&&(f.latitude()==null||f.longitude()==null))throw bad("Cần vị trí tìm kiếm");
        return search(f,false,false,null,false,false,true);
    }

    @Override
    public Object search(Search f,boolean room,boolean legacy,Long property,boolean featured,boolean available){
        return search(f,room,legacy,property,featured,available,false);
    }
    private Object search(Search f,boolean room,boolean legacy,Long property,boolean featured,boolean available,boolean map){
        if((f.latitude()==null)!=(f.longitude()==null)||f.radius()!=null&&f.latitude()==null)throw bad("Cần cả hai tọa độ");
        if(f.minPrice()!=null&&f.maxPrice()!=null&&f.minPrice().compareTo(f.maxPrice())>0)throw bad("Khoảng giá sai");
        if(available||Boolean.TRUE.equals(f.availableOnly())||f.checkIn()!=null||f.checkOut()!=null){
            if(f.checkIn()==null||f.checkOut()==null||!f.checkIn().isBefore(f.checkOut()))throw bad("Cần khoảng nhận và trả phòng");
            if(f.checkIn().isBefore(OffsetDateTime.now()))throw bad("Thời gian nhận phòng đã qua");
            if(f.rentalType()!=null)Schedule.days(new Stay(1,f.rentalType(),f.checkIn(),f.checkOut(),1,null));
        }
        var result = catalogRepository.find(f, room, legacy, property, featured, available, map);
        var rows = translate(room ? "ROOM" : "PROPERTY", result.content());
        return result.total() == null ? rows : page(rows, result.page(), result.size(), result.total());
    }

    @Override
    public Object home(String key){
        return switch(key){
            case "banners"->translate("BANNER",bannerRepository.active());
            case "featured-rooms"->translate("ROOM",roomRepository.featured());
            case "featured-properties"->translate("PROPERTY",propertyRepository.featured());
            case "reviews"->reviewRepository.latest();
            case "promotions"->promotionRepository.featured();
            case "amenities"->amenities(null,0);
            case "cities"->translate("BRANCH",branchRepository.active());
            default->List.of("banners","featured-properties","featured-rooms","promotions","reviews","amenities").stream().collect(Collectors.toMap(k->k,this::home));
        };
    }
}
