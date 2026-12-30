package com.homestay.service;

import com.homestay.dto.request.Dates;
import com.homestay.dto.request.Extend;
import com.homestay.dto.request.Note;
import com.homestay.dto.request.Reservation;
import java.util.*;
import java.time.*;

public interface BookingService {
    Object create(Reservation body, Long owner);

    Map<String, Object> get(long key, boolean admin, boolean lock);

    Object detail(long key, boolean admin, String part);

    Object code(String code);

    Object list(Long user, int page, int size, String keyword, String status, Long property, OffsetDateTime from, OffsetDateTime to);

    void expirePayment(long key);

    Object rebook(long key, Dates dates);

    Object transition(long key, boolean admin, String status, String reason);

    Object notes(long key, Note body);

    Object modify(long key, Long room, Dates dates, Extend extension, Reservation replacement);
}
