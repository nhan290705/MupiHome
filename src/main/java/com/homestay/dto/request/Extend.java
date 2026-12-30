package com.homestay.dto.request;

import java.time.OffsetDateTime;
import jakarta.validation.constraints.*;

public record Extend(@NotNull OffsetDateTime checkOut){}
