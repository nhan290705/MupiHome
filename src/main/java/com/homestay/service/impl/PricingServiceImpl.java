package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.Stay;
import com.homestay.dto.response.Quote;
import com.homestay.enums.RentalType;
import com.homestay.util.ServiceSupport;
import java.util.*;
import java.math.*;
import java.time.*;

import org.springframework.stereotype.Service;
import static com.homestay.util.ServiceSupport.*;

@Service
public class PricingServiceImpl implements PricingService {
    private final BookingRepository bookingRepository;
    private final PromotionRepository promotionRepository;
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final RoomPriceRepository roomPriceRepository;
    private final SurchargeRepository surchargeRepository;
    final Schedule schedule;

    public PricingServiceImpl(BookingRepository bookingRepository,
            PromotionRepository promotionRepository,
            PropertyRepository propertyRepository,
            RoomRepository roomRepository,
            RoomPriceRepository roomPriceRepository,
            SurchargeRepository surchargeRepository,
            Schedule schedule){
        this.bookingRepository = bookingRepository;
        this.promotionRepository = promotionRepository;
        this.propertyRepository = propertyRepository;
        this.roomRepository = roomRepository;
        this.roomPriceRepository = roomPriceRepository;
        this.surchargeRepository = surchargeRepository;
        this.schedule=schedule;
    }

    @Override
    public Quote validate(Stay body){
        if(body.promotionCode()==null||body.promotionCode().isBlank())throw bad("Cần mã ưu đãi");
        return calculate(body);
    }

    @Override
    public Quote calculate(Stay s){
        return quote(s,schedule.room(s,false),s.promotionCode()==null||s.promotionCode().isBlank()?0:me(),0,false);
    }

    @Override
    public Object available(Long property,Long room,BigDecimal amount){
        if(amount!=null&&amount.signum()<0)throw bad("Giá trị đơn âm");
        if(room!=null){
            var row=roomRepository.findProperty(room);
            if(property!=null&&property!=id(row,"propertyId"))throw bad("Phòng không thuộc cơ sở");
            property=id(row,"propertyId");
        }
        var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        Long user=auth!=null&&auth.getPrincipal() instanceof Long uid?uid:null;
        return promotionRepository.available(property, room, amount, user);
    }

    @Override
    public Object promotions(Long key){
        var list=promotionRepository.current(key);
        return key==null?list:list.stream().findFirst().orElseThrow(ServiceSupport::missing);
    }

    @Override
    public Quote quote(Stay s,Map<String, Object> r,long user,long ignore,boolean reserve){
        var start=s.checkIn().atZoneSameInstant(VN);
        int n=Schedule.days(s);
        boolean daily=s.rentalType()==RentalType.DAILY;
        var end=daily?start.toLocalDate().plusDays(n).atTime(Objects.requireNonNullElse(propertyRepository.checkoutTime(r.get("propertyId")),LocalTime.NOON)).atZone(VN):start.plusHours(3);
        int hours=Math.max(0,(int)Math.ceil(Duration.between(end,s.checkOut()).toMillis()/3600000d));
        var lines=roomPriceRepository.dailyRates(start.toLocalDate(), start.toLocalDate().plusDays(n-1), s.roomId());
        var fees=surchargeRepository.forRental(s.rentalType().name(), r.get("propertyId"), s.roomId());
        BigDecimal base=BigDecimal.ZERO,holiday=BigDecimal.ZERO,extra=money(lines.get(n-1),"extra");
        if(hours>0&&extra.signum()<=0)throw bad("Chưa thiết lập phụ thu thêm giờ");
        Set<Long> charged=new HashSet<>();
        for(int i=0;i<n;i++){
            var line=lines.get(i);
            var price=money(line,daily?"daily":"hourly");
            if(price.signum()<=0)throw bad("Chưa có giá phòng");
            var date=start.toLocalDate().plusDays(i);
            BigDecimal fee=BigDecimal.ZERO;
            for(var f:fees){
                if(f.get("startDate")!=null&&date.isBefore(LocalDate.parse(f.get("startDate").toString()))||
                   f.get("endDate")!=null&&date.isAfter(LocalDate.parse(f.get("endDate").toString())))continue;
                long units=switch(f.get("chargeUnit").toString()){
                    case "PER_HOUR"->(long)Math.ceil(Duration.between(i==0?start:date.atStartOfDay(VN),i==n-1?s.checkOut().atZoneSameInstant(VN):date.plusDays(1).atStartOfDay(VN)).toSeconds()/3600d);
                    case "PER_DAY"->1;
                    default->charged.add(id(f,"id"))?("PER_GUEST".equals(f.get("chargeUnit"))?s.guests():1):0;
                };
                var value=money(f,"amount");
                fee=fee.add(("PERCENT".equals(f.get("chargeType"))?PricingService.percent(price,value):value).multiply(BigDecimal.valueOf(units)));
            }
            line.put("basePrice",price);line.put("surcharge",fee);
            base=base.add(price);holiday=holiday.add(fee);
        }
        var extraFee=extra.multiply(BigDecimal.valueOf(hours));
        var subtotal=base.add(holiday).add(extraFee);
        Long promo=null;
        BigDecimal discount=BigDecimal.ZERO;
        if(s.promotionCode()!=null&&!s.promotionCode().isBlank()){
            var p=promotionRepository.findForQuote(reserve, s.promotionCode().trim(), s.roomId(), r.get("propertyId"));
            promo=id(p,"id");
            var usage=bookingRepository.countClaims(user, promo, ignore);
            if(p.get("usageLimit")!=null&&id(p,"usageLimit")<=id(usage,"used")||p.get("userLimit")!=null&&id(p,"userLimit")<=id(usage,"mine"))throw conflict("Hết lượt ưu đãi");
            if(subtotal.compareTo(money(p,"minAmount"))<0)throw bad("Chưa đạt giá trị tối thiểu");
            var amount=money(p,"discountValue");
            discount="PERCENT".equals(p.get("discountType"))?PricingService.percent(subtotal,amount):amount;
            if(p.get("maxDiscount")!=null)discount=discount.min(money(p,"maxDiscount"));
            discount=discount.min(subtotal);
        }
        return new Quote(base,holiday,extraFee,hours,extra,promo,discount,subtotal.subtract(discount),"VND",lines);
    }
}
