package com.homestay.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import jakarta.validation.constraints.*;

public record PriceForm(@Positive long roomId,@NotBlank String name,@NotNull LocalDate startDate,@NotNull LocalDate endDate,
  LocalDate bookingStartDate,LocalDate bookingEndDate,@Size(min=1,max=7) List<@Min(1) @Max(7) @NotNull Integer> daysOfWeek,
  @Positive BigDecimal priceDaily,@Positive BigDecimal price3Hours,@Positive BigDecimal priceExtraHour,Integer priority,Boolean isActive){}
