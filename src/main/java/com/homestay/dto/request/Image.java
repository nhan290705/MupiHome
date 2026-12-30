package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record Image(@Positive long mediaId){}
