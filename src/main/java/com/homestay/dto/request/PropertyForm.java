package com.homestay.dto.request;

import java.math.BigDecimal;
import java.time.LocalTime;
import jakarta.validation.constraints.*;

public record PropertyForm(@Positive long branchId,@NotBlank String name,@NotBlank @Pattern(regexp="[a-z0-9-]+") String slug,
  String address,String description,@Min(-90) @Max(90) BigDecimal latitude,@Min(-180) @Max(180) BigDecimal longitude,
  LocalTime dailyCheckIn,LocalTime dailyCheckOut,String policies,@PositiveOrZero Integer cancelHours,Boolean isFeatured,
  @Pattern(regexp="ACTIVE|INACTIVE") String status){}
