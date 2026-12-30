package com.homestay.controller.customer;

import com.homestay.dto.request.Stay;
import com.homestay.dto.response.Quote;
import com.homestay.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/pricing")
@Tag(name="Pricing")
public class PricingController {
    private final PricingService service;
    public PricingController(PricingService service){this.service=service;}
    @PostMapping("/calculate")
    @Operation(summary="Tính giá lưu trú")
    public Quote postPricingCalculate(@Valid @RequestBody Stay body){
        return service.calculate(body);
    }

    @PostMapping("/validate-promotion")
    @Operation(summary="Kiểm tra mã và số tiền giảm")
    public Quote postPricingValidatePromotion(@Valid @RequestBody Stay body){
        return service.validate(body);
    }
}
