package com.homestay.dto.request;

import java.util.List;
import jakarta.validation.constraints.*;

public record Ids(@NotNull List<@NotNull @Positive Long> ids){}
