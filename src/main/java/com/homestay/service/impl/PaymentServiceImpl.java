package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.Refund;
import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static com.homestay.util.ServiceSupport.*;

@Service
@Transactional(noRollbackFor=PaymentServiceImpl.Expired.class)
public class PaymentServiceImpl implements PaymentService {
    static final class Expired extends ResponseStatusException{
        Expired(){super(HttpStatus.CONFLICT,"Đã hết hạn giữ phòng");}
    }
    private final AuditLogRepository auditLogRepository;
    private final BookingRepository bookingRepository;
    private final NotificationRepository notificationRepository;
    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final BookingService bookings;
    private final Optional<PaymentGateway> gateway;

    public PaymentServiceImpl(AuditLogRepository auditLogRepository,
            BookingRepository bookingRepository,
            NotificationRepository notificationRepository,
            PaymentRepository paymentRepository,
            RefundRepository refundRepository,
            BookingService bookings,Optional<PaymentGateway> gateway){
        this.auditLogRepository = auditLogRepository;
        this.bookingRepository = bookingRepository;
        this.notificationRepository = notificationRepository;
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
        this.bookings=bookings;
        this.gateway=gateway;
    }
    private void payable(Map<String, Object> b){
        if(!Set.of("PENDING_PAYMENT","CONFIRMED","CHECKED_IN").contains(b.get("status"))||money(b,"balance").signum()<=0)throw conflict("Đơn đã đóng hoặc đã thanh toán");
        if("PENDING_PAYMENT".equals(b.get("status"))&&bookingRepository.validHold(b.get("id"))!=1)
       {
            bookings.expirePayment(id(b,"id"));
            throw new Expired();
        }
    }

    @Override
    public Object create(long booking,String key){
        if(key.isBlank()||key.length()>120)throw bad("Idempotency-Key không hợp lệ");
        var b=bookings.get(booking,false,true);
        var prior=paymentRepository.prior(booking, key);
        if(!prior.isEmpty())return prior.get(0);
        payable(b);
        var row=paymentRepository.create(booking, key, b.get("balance"), gateway.map(PaymentGateway::name).orElse("MANUAL"), gateway.map(PaymentGateway::reference).orElseGet(()->"CASH-"+UUID.randomUUID()));
        auditLogRepository.audit("CREATE", "payments", id(row,"id"), row.get("amount"));return row;
    }

    @Override
    public Map<String, Object> get(long key,boolean admin){
        return paymentRepository.findAccessible(key, admin, me());
    }

    @Override
    public Object retry(long key,String requestKey){
        var p=get(key,false);
        if(!"FAILED".equals(p.get("status"))||requestKey.equals(p.get("requestKey")))throw conflict("Cần giao dịch thất bại và khóa mới");
        return create(id(p,"bookingId"),requestKey);
    }

    @Override
    public Object list(boolean admin,Long booking,String status,int page,int size){
        return paymentRepository.list(admin, booking, status, page, size);
    }

    @Override
    public Object finish(long key,String status,boolean admin){
        long booking=id(get(key,admin),"bookingId");
        var b=bookings.get(booking,admin,true);
        var p=paymentRepository.lockById(key);
        if(!p.get("status").equals("PENDING"))throw conflict("Giao dịch đã được xử lý");
        if(!status.equals("CANCELLED")){
            if(!admin&&(!"MOCK".equals(p.get("gateway"))||gateway.isEmpty()))throw missing();
            payable(b);
            if(money(p,"amount").compareTo(money(b,"balance"))!=0)throw conflict("Số tiền không khớp");
        }
        paymentRepository.setStatus(status, key);
        if(status.equals("PAID")){
            if("PENDING_PAYMENT".equals(b.get("status")))bookings.transition(booking,true,"CONFIRMED","Đã thanh toán");
            notificationRepository.notify(booking, "PAID", "Đã thu "+p.get("amount")+" VND");
        }
        auditLogRepository.audit(status, "payments", key, p.get("amount"));
        return get(key,admin);
    }

    @Override
    public Object refund(long key,Refund body){
        long booking=id(get(key,true),"bookingId");
        bookings.get(booking,true,true);
        var p=paymentRepository.lockById(key);
        var refunded=refundRepository.total(key);
        int cmp=body.amount().add(refunded).compareTo(money(p,"amount"));
        if(cmp>0||!"PAID".equals(p.get("status")))throw conflict("Vượt số tiền có thể hoàn");
        var result=refundRepository.create(key, me(), body.amount(), body.reason());
        if(cmp==0)paymentRepository.markRefunded(key);
        notificationRepository.notify(booking, "REFUND", "Đã hoàn "+body.amount()+" VND");
        auditLogRepository.audit("REFUND", "payments", key, result);return result;
    }

    @Override
    public Object history(long key){
        return Map.of("payment",get(key,true),"events",paymentRepository.history(key),
          "refunds",refundRepository.forPayment(key));
    }
}
