package com.homestay.service;

import com.homestay.dto.request.Stay;
import com.homestay.dto.response.Quote;
import java.util.*;
import java.math.*;

public interface PricingService {
    Quote validate(Stay body);

    Quote calculate(Stay s);

    Object available(Long property, Long room, BigDecimal amount);

    Object promotions(Long key);

    Quote quote(Stay s,Map<String, Object> r, long user, long ignore, boolean reserve);

    static BigDecimal percent(BigDecimal price, BigDecimal value){return price.multiply(value).movePointLeft(2).setScale(0,RoundingMode.HALF_UP);}
}
