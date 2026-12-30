package com.homestay.controller.admin;

import com.homestay.dto.request.Refund;
import com.homestay.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/payments")
@Tag(name="Admin Payment")
public class AdminPaymentController {
    private final PaymentService service;
    public AdminPaymentController(PaymentService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Đối soát thanh toán")
    public Object getAdminPayments(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) Long bookingId, @RequestParam(required=false) String status){
        return service.list(true,bookingId,status,page,size);
    }

    @GetMapping("/{id}")
    @Operation(summary="Tra giao dịch")
    public Object getAdminPaymentsId(@PathVariable long id){
        return service.get(id,true);
    }

    @GetMapping("/{id}/history")
    @Operation(summary="Lịch sử giao dịch")
    public Object getAdminPaymentsIdHistory(@PathVariable long id){
        return service.history(id);
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary="Xác nhận đã thu tiền")
    public Object postAdminPaymentsIdConfirm(@PathVariable long id){
        return service.finish(id,"PAID",true);
    }

    @PostMapping("/{id}/refund")
    @Operation(summary="Hoàn tiền")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminPaymentsIdRefund(@PathVariable long id, @Valid @RequestBody Refund body){
        return service.refund(id,body);
    }
}
