package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.Dates;
import com.homestay.dto.request.Extend;
import com.homestay.dto.request.Note;
import com.homestay.dto.request.Reservation;
import com.homestay.dto.request.Stay;
import com.homestay.enums.RentalType;
import java.util.*;
import java.time.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.homestay.util.ServiceSupport.*;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {
    private final AuditLogRepository auditLogRepository;
    private final BookingRepository bookingRepository;
    private final BookingStatusHistoryRepository bookingStatusHistoryRepository;
    private final NotificationRepository notificationRepository;
    private final PaymentRepository paymentRepository;
    private final RoomBlockRepository roomBlockRepository;
    private final UserRepository userRepository;
    private final Schedule schedule;
    private final PricingService pricing;
    private final int minutes;

    public BookingServiceImpl(AuditLogRepository auditLogRepository,
            BookingRepository bookingRepository,
            BookingStatusHistoryRepository bookingStatusHistoryRepository,
            NotificationRepository notificationRepository,
            PaymentRepository paymentRepository,
            RoomBlockRepository roomBlockRepository,
            UserRepository userRepository,
            Schedule schedule,PricingService pricing,@org.springframework.beans.factory.annotation.Value("${mupi.hold-minutes:10}") int minutes){
        this.auditLogRepository = auditLogRepository;
        this.bookingRepository = bookingRepository;
        this.bookingStatusHistoryRepository = bookingStatusHistoryRepository;
        this.notificationRepository = notificationRepository;
        this.paymentRepository = paymentRepository;
        this.roomBlockRepository = roomBlockRepository;
        this.userRepository = userRepository;
        this.schedule=schedule;
        this.pricing=pricing;
        this.minutes=minutes;
        if(minutes<1)throw new IllegalArgumentException("mupi.hold-minutes must be positive");
    }

    @Override
    public Object create(Reservation body,Long owner){
        long user=owner==null?me():id(userRepository.requireCustomer(owner),"id");
        var s=body.stay();
        schedule.lock(s.roomId());
        var r=schedule.room(s,false);
        if(!schedule.free(s.roomId(),s.checkIn(),s.checkOut().plusMinutes(id(r,"cleaningMinutes")),"bookings",0))throw conflict(OVERLAP);
        var q=pricing.quote(s,r,user,0,true);
        var row=bookingRepository.insert(user, body, minutes, s, r, q);
        long key=id(row,"id");
        history(key,null,"PENDING_PAYMENT","Tạo đơn");
        notificationRepository.notify(key, "CREATED", "Đã giữ chỗ "+row.get("bookingCode"));
        if(q.totalAmount().signum()==0)return transition(key,true,"CONFIRMED","Miễn phí");
        return row;
    }
    void history(long key,String old,String status,String reason){
        bookingStatusHistoryRepository.record(key, me(), old, status, reason);
        auditLogRepository.audit(status, "bookings", key, reason);
    }

    @Override
    public Map<String, Object> get(long key,boolean admin,boolean lock){
        if(lock)bookingRepository.lockAccessible(key, admin, me());
        var row=bookingRepository.findAccessible(key, admin, me());
        row.put("balance",money(row,"totalAmount").subtract(money(row,"paid")));
        return row;
    }

    @Override
    public Object detail(long key,boolean admin,String part){
        var row=get(key,admin,false);
        if("PENDING_PAYMENT".equals(row.get("status"))&&!OffsetDateTime.now().isBefore((OffsetDateTime)row.get("holdExpiresAt"))){
            expirePayment(key);
            row=get(key,admin,false);
        }
        return switch(part){
            case "payment","payments"->paymentRepository.forBooking(key);
            case "history"->bookingStatusHistoryRepository.forBooking(key);
            case "invoice"->Map.of("booking",row,"payments",detail(key,admin,"payments"),"currency","VND");
            default->row;
        };
    }

    @Override
    public Object code(String code){return get(id(bookingRepository.findByCode(code, me()),"id"),false,false);}

    @Override
    public Object list(Long user,int page,int size,String keyword,String status,Long property,OffsetDateTime from,OffsetDateTime to){
        return bookingRepository.list(user, page, size, keyword, status, property, from, to);
    }

    @Override
    public void expirePayment(long key){
        if(bookingRepository.expire(key)==1){
            paymentRepository.cancelPending(key);
            history(key,"PENDING_PAYMENT","EXPIRED","Hết hạn thanh toán");
            notificationRepository.notify(key, "EXPIRED", "Đã hết thời gian giữ phòng.");
        }
    }

    @Override
    public Object rebook(long key,Dates dates){
        var r=get(key,false,false);
        return create(new Reservation(id(r,"roomId"),RentalType.valueOf((String)r.get("rentalType")),dates.checkIn(),dates.checkOut(),(int)id(r,"guestCount"),
          (String)r.get("customerName"),(String)r.get("customerPhone"),(String)r.get("customerEmail"),null,(String)r.get("note")),null);
    }

    @Override
    public Object transition(long key,boolean admin,String status,String reason){
        var row=get(key,admin,true);
        String old=(String)row.get("status");
        boolean pending="PENDING_PAYMENT".equals(old);
        var now=OffsetDateTime.now();
        if(pending&&!now.isBefore((OffsetDateTime)row.get("holdExpiresAt")))throw conflict("Đã hết thời gian giữ phòng");
        boolean ok=switch(status){
            case "CONFIRMED"->pending;
            case "CANCELLED"->pending||"CONFIRMED".equals(old)&&(admin||now.isBefore((OffsetDateTime)row.get("cancelBefore")));
            case "CHECKED_IN"->"CONFIRMED".equals(old)&&!now.isBefore((OffsetDateTime)row.get("checkIn"))&&now.isBefore((OffsetDateTime)row.get("checkOut"));
            case "CHECKED_OUT"->"CHECKED_IN".equals(old)&&money(row,"balance").signum()<=0;
            default->false;
        };
        if(!ok)throw conflict("Không thể chuyển trạng thái hoặc còn thiếu tiền");
        bookingRepository.transition(status, reason, key);
        if(status.equals("CANCELLED")||status.equals("CONFIRMED"))paymentRepository.cancelPending(key);
        if(status.equals("CHECKED_OUT")&&id(row,"cleaningMinutes")>0){
            var start=OffsetDateTime.now();
            roomBlockRepository.scheduleCleaning(row.get("roomId"), start, start.plusMinutes(id(row,"cleaningMinutes")));
        }
        history(key,old,status,reason);
        notificationRepository.notify(key, status, "Trạng thái đơn "+row.get("bookingCode")+" · "+status);
        return get(key,admin,false);
    }

    @Override
    public Object notes(long key,Note body){
        String status=(String)get(key,true,true).get("status");
        history(key,status,status,body.reason());return detail(key,true,"history");
    }

    @Override
    public Object modify(long key,Long room,Dates dates,Extend extension,Reservation replacement){
        long original=id(get(key,true,false),"roomId");
        long target=replacement!=null?replacement.roomId():room==null?original:room;
        schedule.lock(original,target);
        var row=get(key,true,true);
        String status=(String)row.get("status");
        boolean staying=status.equals("CHECKED_IN");
        if(id(row,"roomId")!=original||!Set.of("PENDING_PAYMENT","CONFIRMED","CHECKED_IN").contains(status)
           ||staying&&(dates!=null||replacement!=null))throw conflict("Không thể đổi lịch đơn này");
        var in=(OffsetDateTime)row.get("checkIn");
        var out=(OffsetDateTime)row.get("checkOut");
        if(extension!=null&&!extension.checkOut().isAfter(out))throw bad("Phải tăng giờ trả phòng");
        var s=replacement!=null?replacement.stay():new Stay(target,RentalType.valueOf((String)row.get("rentalType")),dates==null?in:dates.checkIn(),
          extension!=null?extension.checkOut():dates==null?out:dates.checkOut(),(int)id(row,"guestCount"),(String)row.get("promotionCode"));
        var r=schedule.room(s,staying);
        if(!schedule.free(target,s.checkIn(),s.checkOut().plusMinutes(id(r,"cleaningMinutes")),"bookings",key))throw conflict(OVERLAP);
        var q=pricing.quote(s,r,id(row,"userId"),key,true);
        bookingRepository.changeStay(target, key, s, r, q);
        if(replacement!=null)bookingRepository.updateContact(replacement.customerName(), replacement.phone(), replacement.email(), replacement.note(), key);
        paymentRepository.cancelPending(key);
        history(key,status,status,"Đổi đơn từ phòng "+original+" "+in+" – "+out+" sang "+target+" "+s.checkIn()+" – "+s.checkOut()+", chênh lệch "+q.totalAmount().subtract(money(row,"totalAmount")));
        return get(key,true,false);
    }
}
