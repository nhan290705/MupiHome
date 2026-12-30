package com.homestay.service.impl;

import com.homestay.service.PaymentGateway;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@org.springframework.context.annotation.Profile("(dev | test) & !prod & !production")
@org.springframework.stereotype.Component
public class MockPaymentGateway implements PaymentGateway {
    public String reference(){return "MOCK-"+UUID.randomUUID();}
    public String name(){return "MOCK";}
}
