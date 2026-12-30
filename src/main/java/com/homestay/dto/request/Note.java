package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record Note(@com.fasterxml.jackson.annotation.JsonAlias({"note","reply","content"}) @NotBlank @Size(max=2000) String reason){}
