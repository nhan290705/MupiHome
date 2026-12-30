package com.homestay.service;

import com.homestay.dto.request.Stay;
import com.homestay.dto.response.Availability;
import com.homestay.enums.RentalType;
import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

import static com.homestay.util.ServiceSupport.*;

public interface Schedule {
    void lock(long...ids);

    void release();

    boolean free(long room, OffsetDateTime from, OffsetDateTime to, String source, long ignore);

    Map<String, Object> room(Stay s, boolean pastAllowed);

    Availability check(Stay s);

    static int days(Stay s){
        long nights=ChronoUnit.DAYS.between(s.checkIn().atZoneSameInstant(VN).toLocalDate(),s.checkOut().atZoneSameInstant(VN).toLocalDate());
        Duration span=Duration.between(s.checkIn(),s.checkOut());
        if(span.isNegative()||span.isZero()||nights>366)throw bad("Khoảng thời gian không hợp lệ");
        if(s.rentalType()==RentalType.THREE_HOURS){
            if(span.compareTo(Duration.ofHours(3))<0||span.compareTo(Duration.ofHours(24))>0)throw bad("Gói 3 giờ cần từ 3 đến 24 giờ");
            return 1;
        }
        if(nights<1)throw bad("Thuê ngày cần ít nhất một đêm");
        return (int)nights;
    }
}
