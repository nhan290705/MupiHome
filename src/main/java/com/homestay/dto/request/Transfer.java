package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record Transfer(@Positive long roomId){}
