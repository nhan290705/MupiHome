package com.homestay.dto.request;

import com.homestay.enums.RentalType;
import java.time.OffsetDateTime;
import jakarta.validation.constraints.*;

public record Stay(@Positive long roomId,@NotNull RentalType rentalType,@NotNull OffsetDateTime checkIn,
                   @NotNull OffsetDateTime checkOut,@Positive int guests,@Size(max=80) String promotionCode){}
