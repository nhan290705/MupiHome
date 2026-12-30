package com.homestay.dto.request;

import jakarta.validation.constraints.*;

public record TranslationForm(@NotBlank String entityType,@Positive long entityId,@NotBlank String fieldName,
  @NotBlank @Pattern(regexp="[a-z]{2,3}") String languageCode,@NotBlank String translatedValue){}
