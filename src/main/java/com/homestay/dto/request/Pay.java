package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record Pay(@Positive long bookingId){}
