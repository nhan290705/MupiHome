package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.Stay;
import com.homestay.dto.response.Availability;
import com.homestay.enums.RentalType;
import com.homestay.util.ServiceSupport;
import java.util.*;
import java.time.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static com.homestay.util.ServiceSupport.*;

import com.homestay.repository.RoomLock;

@Service
public class ScheduleImpl implements Schedule {
    private final BookingRepository bookingRepository;
    private final BookingStatusHistoryRepository bookingStatusHistoryRepository;
    private final NotificationRepository notificationRepository;
    private final PaymentRepository paymentRepository;
    private final RoomRepository roomRepository;
    private final RoomBlockRepository roomBlockRepository;
    private final RoomLock rooms;

    public ScheduleImpl(BookingRepository bookingRepository,
            BookingStatusHistoryRepository bookingStatusHistoryRepository,
            NotificationRepository notificationRepository,
            PaymentRepository paymentRepository,
            RoomRepository roomRepository,
            RoomBlockRepository roomBlockRepository,
            RoomLock rooms){
        this.bookingRepository = bookingRepository;
        this.bookingStatusHistoryRepository = bookingStatusHistoryRepository;
        this.notificationRepository = notificationRepository;
        this.paymentRepository = paymentRepository;
        this.roomRepository = roomRepository;
        this.roomBlockRepository = roomBlockRepository;
        this.rooms=rooms;
    }

    @Override
    public void lock(long...ids){
        Arrays.stream(ids).distinct().sorted().forEach(key->{
            rooms.acquire(key).orElseThrow(ServiceSupport::missing);
            expire(key);
        });
    }
    private void expire(Long room){
        var expired=bookingRepository.expireHolds(room);
        for(var row:expired){
            long key=id(row,"id");
            paymentRepository.cancelPending(key);
            bookingStatusHistoryRepository.recordExpiration(key);
            notificationRepository.notify(key, "EXPIRED", "Thời hạn giữ phòng đã kết thúc.");
        }
    }
    @Transactional

    @Override
    public void release(){
        expire(null);
        notificationRepository.createReminders();
    }

    @Override
    public boolean free(long room,OffsetDateTime from,OffsetDateTime to,String source,long ignore){
        if(!from.isBefore(to))throw bad("Thời gian không hợp lệ");
        return roomBlockRepository.countConflicts(room, from, to, source, ignore)==0;
    }

    @Override
    public Map<String, Object> room(Stay s,boolean pastAllowed){
        Schedule.days(s);
        if(!pastAllowed&&s.checkIn().isBefore(OffsetDateTime.now()))throw bad("Thời gian nhận phòng đã qua");
        var r=roomRepository.findVisible(s.roomId());
        if(r.get("maxGuests")==null||id(r,"maxGuests")<s.guests())throw bad("Chưa có sức chứa phù hợp");
        if(!Boolean.TRUE.equals(r.get(s.rentalType()==RentalType.DAILY?"allowDaily":"allow3Hours")))throw bad("Không hỗ trợ hình thức thuê");
        return r;
    }

    @Override
    public Availability check(Stay s){
        try{
            var r=room(s,false);
            boolean ok=free(s.roomId(),s.checkIn(),s.checkOut().plusMinutes(id(r,"cleaningMinutes")),"bookings",0);
            return new Availability(ok,s.roomId(),ok?"Phòng còn trống":OVERLAP);
        }catch(ResponseStatusException e){
            if(e.getStatusCode()==HttpStatus.NOT_FOUND)throw e;
            return new Availability(false,s.roomId(),e.getReason());
        }
    }
}
