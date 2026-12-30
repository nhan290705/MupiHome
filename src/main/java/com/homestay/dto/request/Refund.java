package com.homestay.dto.request;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record Refund(@NotNull @Positive @Digits(integer=15,fraction=0) BigDecimal amount,@NotBlank @Size(max=500) String reason){}
