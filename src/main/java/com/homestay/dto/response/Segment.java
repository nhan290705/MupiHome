package com.homestay.dto.response;

import java.time.OffsetDateTime;

public record Segment(OffsetDateTime start,OffsetDateTime end,String status,Long bookingId){}
