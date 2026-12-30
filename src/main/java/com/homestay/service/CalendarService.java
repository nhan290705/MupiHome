package com.homestay.service;

import com.homestay.dto.request.Block;
import com.homestay.dto.request.Blocks;
import com.homestay.dto.request.Search;
import com.homestay.enums.RentalType;
import java.util.*;
import java.time.*;

public interface CalendarService {
    Object block(Long key, Block body);

    Object bulk(Blocks body);

    Map<String, Object> get(long key);

    Object release(long key);

    Object list(Long room, int page, int n);

    Object search(Search filter, Long property, String slug);

    Object check(String slug, Long key, OffsetDateTime from, OffsetDateTime to, int guests, RentalType type);

    Object timeline(Long room, Long property, OffsetDateTime from, OffsetDateTime to, String filter, boolean admin, String slug);
}
