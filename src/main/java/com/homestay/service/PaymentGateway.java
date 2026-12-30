package com.homestay.service;

import org.springframework.web.bind.annotation.*;

public interface PaymentGateway {
    String reference();
    String name();
}
