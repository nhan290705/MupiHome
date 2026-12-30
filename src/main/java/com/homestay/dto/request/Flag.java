package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record Flag(@NotNull @com.fasterxml.jackson.annotation.JsonAlias({"visible","featured","isFeatured"}) Boolean value){}
