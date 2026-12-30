package com.homestay.dto.request;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record RoomForm(@Positive long propertyId,@NotBlank String name,@NotBlank String roomCode,@NotBlank @Pattern(regexp="[a-z0-9-]*[a-z-][a-z0-9-]*") String slug,
  String description,@Positive int maxGuests,@Positive BigDecimal area,@Positive Integer bedCount,String bedType,String policies,
  @Positive BigDecimal priceDaily,@Positive BigDecimal price3Hours,@Positive BigDecimal priceExtraHour,@Positive BigDecimal weekendPrice,
  Boolean allowDaily,Boolean allow3Hours,Boolean isFeatured,@Min(0) @Max(1440) Integer cleaningMinutes,@Pattern(regexp="ACTIVE|INACTIVE|MAINTENANCE") String status){}
