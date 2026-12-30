package com.homestay.service;

import com.homestay.dto.request.Refund;
import java.util.*;

public interface PaymentService {
    Object create(long booking, String key);

    Map<String, Object> get(long key, boolean admin);

    Object retry(long key, String requestKey);

    Object list(boolean admin, Long booking, String status, int page, int size);

    Object finish(long key, String status, boolean admin);

    Object refund(long key, Refund body);

    Object history(long key);
}
