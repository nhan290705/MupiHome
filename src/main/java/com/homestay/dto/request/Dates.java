package com.homestay.dto.request;

import java.time.OffsetDateTime;
import jakarta.validation.constraints.*;

public record Dates(@NotNull OffsetDateTime checkIn,@NotNull OffsetDateTime checkOut){}
