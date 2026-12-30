package com.homestay.controller.customer;

import com.homestay.service.CatalogQuery;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/pricing/rooms")
@Tag(name="Pricing")
public class RatesController {
    private final CatalogQuery service;
    public RatesController(CatalogQuery service){this.service=service;}
    @GetMapping("/{roomId}")
    @Operation(summary="Giá của phòng")
    public Object getPricingRoomsRoomId(@PathVariable long roomId){
        return service.rates(roomId,"");
    }

    @GetMapping("/{roomId}/daily")
    @Operation(summary="Giá theo ngày")
    public Object getPricingRoomsRoomIdDaily(@PathVariable long roomId){
        return service.rates(roomId,"daily");
    }

    @GetMapping("/{roomId}/three-hours")
    @Operation(summary="Giá ba giờ")
    public Object getPricingRoomsRoomIdThreeHours(@PathVariable long roomId){
        return service.rates(roomId,"three-hours");
    }

    @GetMapping("/{roomId}/surcharges")
    @Operation(summary="Phụ thu")
    public Object getPricingRoomsRoomIdSurcharges(@PathVariable long roomId){
        return service.rates(roomId,"surcharges");
    }
}
