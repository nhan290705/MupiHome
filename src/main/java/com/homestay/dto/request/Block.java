package com.homestay.dto.request;

import java.time.OffsetDateTime;
import jakarta.validation.constraints.*;

public record Block(@Positive long roomId,@NotNull OffsetDateTime startAt,@NotNull OffsetDateTime endAt,
  @NotBlank @Pattern(regexp="BLOCKED|CLEANING|MAINTENANCE") String kind,@NotBlank @Size(max=500) String reason){}
