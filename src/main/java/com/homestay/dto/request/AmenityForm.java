package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record AmenityForm(@NotBlank String name,String iconUrl,Boolean isActive){}
