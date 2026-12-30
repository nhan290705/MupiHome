package com.homestay.dto.request;

import com.homestay.enums.RentalType;
import java.time.OffsetDateTime;
import jakarta.validation.constraints.*;

public record Reservation(@Positive long roomId,@NotNull RentalType rentalType,@NotNull OffsetDateTime checkIn,
      @NotNull OffsetDateTime checkOut,@Positive int guests,@NotBlank @Size(max=128) String customerName,
      @NotBlank @Pattern(regexp="[+0-9 -]{8,18}") String phone,@NotBlank @Email String email,
      @Size(max=80) String promotionCode,@Size(max=2000) String note){
    public Stay stay(){return new Stay(roomId,rentalType,checkIn,checkOut,guests,promotionCode);}
}
