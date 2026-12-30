package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record Feedback(@Positive long bookingId,@Min(1) @Max(5) int rating,@Size(max=3000) String comment){}
