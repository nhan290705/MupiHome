package com.homestay.controller.customer;

import com.homestay.dto.request.Stay;
import com.homestay.dto.response.Availability;
import com.homestay.service.Schedule;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/availability")
@Tag(name="Availability")
public class AvailabilityCheckController {
    private final Schedule service;
    public AvailabilityCheckController(Schedule service){this.service=service;}
    @PostMapping("/check")
    @Operation(summary="Kiểm tra phòng trống")
    public Availability postAvailabilityCheck(@Valid @RequestBody Stay body){
        return service.check(body);
    }
}
