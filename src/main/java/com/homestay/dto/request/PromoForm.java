package com.homestay.dto.request;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import jakarta.validation.constraints.*;

public record PromoForm(@NotBlank @Size(max=80) String code,@NotNull OffsetDateTime startsAt,@NotNull OffsetDateTime endsAt,
  @NotBlank @Pattern(regexp="FIXED|PERCENT") String discountType,@NotNull @Positive BigDecimal discountValue,
  @PositiveOrZero BigDecimal minAmount,@Positive BigDecimal maxDiscount,@Positive Integer usageLimit,@Positive Integer userLimit,
  @Positive Long roomId,@Positive Long propertyId,Boolean isActive){}
