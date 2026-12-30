package com.homestay.controller.admin;

import com.homestay.dto.request.PriceForm;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/extra-hour-fees")
@Tag(name="Admin Price")
public class ExtraFeeController {
    private final AdminService service;
    public ExtraFeeController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Giá thêm giờ")
    public Object getAdminExtraHourFees(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.list("room_prices",page,size,null,"extra",null);
    }

    @PostMapping("")
    @Operation(summary="Đặt giá thêm giờ")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminExtraHourFees(@Valid @RequestBody PriceForm body){
        return service.extra(null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Cập nhật giá thêm giờ")
    public Object putAdminExtraHourFeesId(@PathVariable long id, @Valid @RequestBody PriceForm body){
        return service.extra(id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Gỡ phụ thu thêm giờ")
    public Object deleteAdminExtraHourFeesId(@PathVariable long id){
        return service.removeExtra(id);
    }
}
