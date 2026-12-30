package com.homestay.service;

import com.homestay.dto.request.Stay;
import com.homestay.enums.RentalType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PricingTest {
    final OffsetDateTime start=OffsetDateTime.parse("2031-05-01T23:00:00+07:00");
    Stay stay(RentalType kind,long hours){return new Stay(8,kind,start,start.plusHours(hours),2,null);}
    @Test void crossesMidnight(){assertEquals(1,Schedule.days(stay(RentalType.THREE_HOURS,3)));}
    @Test void extraHours(){assertEquals(1,Schedule.days(stay(RentalType.THREE_HOURS,5)));}
    @Test void invalidDuration(){assertThrows(org.springframework.web.server.ResponseStatusException.class,()->Schedule.days(stay(RentalType.THREE_HOURS,2)));}
    @Test void negativeDuration(){assertThrows(org.springframework.web.server.ResponseStatusException.class,()->Schedule.days(stay(RentalType.DAILY,-5)));}
    @Test void nightsInVietnam(){assertEquals(3,Schedule.days(stay(RentalType.DAILY,61)));}
    @Test void roundsToDong(){assertEquals(new BigDecimal("50001"),PricingService.percent(new BigDecimal("100001"),new BigDecimal("50")));}
    @Test void noFloatingPoint(){assertEquals(new BigDecimal("83000"),PricingService.percent(new BigDecimal("830000"),new BigDecimal("10")));}
}
