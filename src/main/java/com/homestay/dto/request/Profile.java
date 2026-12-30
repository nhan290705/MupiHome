package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record Profile(@NotBlank @Size(max=120) String fullName,@Pattern(regexp="[+0-9 -]{8,18}") String phone){}
