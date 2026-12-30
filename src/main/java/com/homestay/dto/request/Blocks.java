package com.homestay.dto.request;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record Blocks(@NotEmpty @Size(max=100) List<@Valid @NotNull Block> blocks){}
