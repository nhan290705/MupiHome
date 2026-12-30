package com.homestay.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

public record FeeForm(@NotBlank String name,String description,@Positive Long roomId,@Positive Long propertyId,
  @NotNull LocalDate startDate,@NotNull LocalDate endDate,@NotBlank @Pattern(regexp="FIXED|PERCENT") String chargeType,
  @NotBlank @Pattern(regexp="PER_DAY|PER_BOOKING|PER_HOUR|PER_GUEST") String chargeUnit,
  @NotBlank @Pattern(regexp="DAILY|THREE_HOURS|ALL") String rentalType,@NotNull @Positive BigDecimal amount,Boolean isActive){}
