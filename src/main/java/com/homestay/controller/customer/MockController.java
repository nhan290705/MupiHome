package com.homestay.controller.customer;

import com.homestay.service.PaymentService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@org.springframework.context.annotation.Profile("(dev | test) & !prod & !production")
@RestController
@RequestMapping("/api/dev/payments")
@Tag(name="Payment")
public class MockController {
    private final PaymentService service;
    public MockController(PaymentService service){this.service=service;}
    @PostMapping("/{paymentId}/simulate-success")
    @Operation(summary="Mô phỏng thành công")
    public Object postDevPaymentsPaymentIdSimulateSuccess(@PathVariable long paymentId){
        return service.finish(paymentId,"PAID",false);
    }

    @PostMapping("/{paymentId}/simulate-failure")
    @Operation(summary="Mô phỏng thất bại")
    public Object postDevPaymentsPaymentIdSimulateFailure(@PathVariable long paymentId){
        return service.finish(paymentId,"FAILED",false);
    }
}
