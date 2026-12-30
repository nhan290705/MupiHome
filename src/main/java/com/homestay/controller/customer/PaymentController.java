package com.homestay.controller.customer;

import com.homestay.dto.request.Pay;
import com.homestay.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/payments")
@Tag(name="Payment")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service){this.service=service;}
    @PostMapping("/create")
    @Operation(summary="Tạo thanh toán")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postPaymentsCreate(@RequestHeader("Idempotency-Key") String key, @Valid @RequestBody Pay body){
        return service.create(body.bookingId(),key);
    }

    @GetMapping("")
    @Operation(summary="Giao dịch của tôi")
    public Object getPayments(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String status){
        return service.list(false,null,status,page,size);
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary="Giao dịch theo đơn")
    public Object getPaymentsBookingBookingId(@PathVariable long bookingId, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.list(false,bookingId,null,page,size);
    }

    @GetMapping("/{paymentId}")
    @Operation(summary="Chi tiết giao dịch")
    public Object getPaymentsPaymentId(@PathVariable long paymentId){
        return service.get(paymentId,false);
    }

    @GetMapping("/{paymentId}/status")
    @Operation(summary="Trạng thái giao dịch")
    public Object getPaymentsPaymentIdStatus(@PathVariable long paymentId){
        return service.get(paymentId,false);
    }

    @PostMapping("/{paymentId}/retry")
    @Operation(summary="Thử lại giao dịch thất bại")
    public Object postPaymentsPaymentIdRetry(@PathVariable long paymentId, @RequestHeader("Idempotency-Key") String key){
        return service.retry(paymentId,key);
    }

    @PostMapping("/{paymentId}/cancel")
    @Operation(summary="Hủy thanh toán")
    public Object postPaymentsPaymentIdCancel(@PathVariable long paymentId){
        return service.finish(paymentId,"CANCELLED",false);
    }
}
