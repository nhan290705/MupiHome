package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record Status(@NotBlank String status){}
