package com.homestay.dto.request;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record Prices(@NotEmpty @Size(max=200) List<@Valid @NotNull PriceForm> prices){}
