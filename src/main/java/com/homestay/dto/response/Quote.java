package com.homestay.dto.response;

import java.math.BigDecimal;
import java.util.Map;
import java.util.List;

public record Quote(BigDecimal basePrice,BigDecimal holidaySurcharge,BigDecimal extraHourFee,int extraHours,
        BigDecimal extraHourPrice,Long promotionId,BigDecimal discountAmount,BigDecimal totalAmount,String currency,List<Map<String,Object>> days){}
