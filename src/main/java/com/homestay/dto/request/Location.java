package com.homestay.dto.request;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record Location(@AssertTrue boolean consent,@NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
                     @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude){}
