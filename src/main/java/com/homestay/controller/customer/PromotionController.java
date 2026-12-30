package com.homestay.controller.customer;

import com.homestay.dto.request.Stay;
import com.homestay.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/promotions")
@Tag(name="Promotion")
public class PromotionController {
    private final PricingService service;
    public PromotionController(PricingService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Danh sách ưu đãi")
    public Object getPromotions(){
        return service.promotions(null);
    }

    @GetMapping("/available")
    @Operation(summary="Ưu đãi còn lượt")
    public Object getPromotionsAvailable(@RequestParam(required=false) Long propertyId,
          @RequestParam(required=false) Long roomId,@RequestParam(required=false) java.math.BigDecimal amount){
        return service.available(propertyId,roomId,amount);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết ưu đãi")
    public Object getPromotionsId(@PathVariable long id){
        return service.promotions(id);
    }

    @PostMapping("/validate")
    @Operation(summary="Kiểm tra ưu đãi")
    public Object postPromotionsValidate(@Valid @RequestBody Stay body){
        return service.validate(body);
    }
}
