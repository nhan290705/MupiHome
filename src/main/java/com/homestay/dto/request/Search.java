package com.homestay.dto.request;

import com.homestay.enums.RentalType;
import java.util.*;
import java.math.*;
import java.time.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record Search(String keyword,String city,String branchSlug,String propertySlug,String roomCode,Long propertyId,
 @Positive Integer guests,@Positive Integer bedCount,@PositiveOrZero BigDecimal minPrice,@PositiveOrZero BigDecimal maxPrice,
 BigDecimal minArea,BigDecimal maxArea,Boolean featured,List<Long> amenities,List<Long> amenityIds,
 @Min(-90) @Max(90) Double latitude,@Min(-180) @Max(180) Double longitude,@Positive Double radius,
 OffsetDateTime checkIn,OffsetDateTime checkOut,RentalType rentalType,Boolean availableOnly,
 @PositiveOrZero Integer page,@Min(1) @Max(100) Integer size,String sort,@Min(1) @Max(100) Integer limit,@PositiveOrZero Integer offset,String lang){}
