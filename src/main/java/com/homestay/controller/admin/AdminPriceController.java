package com.homestay.controller.admin;

import com.homestay.dto.request.PriceForm;
import com.homestay.dto.request.Prices;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/room-prices")
@Tag(name="Admin Price")
public class AdminPriceController {
    private final AdminService service;
    public AdminPriceController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm quy tắc giá")
    public Object getAdminRoomPrices(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("room_prices",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết quy tắc giá")
    public Object getAdminRoomPricesId(@PathVariable long id){
        return service.get("room_prices",id);
    }

    @PostMapping("")
    @Operation(summary="Tạo quy tắc giá")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminRoomPrices(@Valid @RequestBody PriceForm body){
        return service.save("room_prices",null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa quy tắc giá")
    public Object putAdminRoomPricesId(@PathVariable long id, @Valid @RequestBody PriceForm body){
        return service.save("room_prices",id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Xóa quy tắc giá")
    public Object deleteAdminRoomPricesId(@PathVariable long id){
        return service.deactivate("room_prices",id,"INACTIVE",true,false);
    }

    @PostMapping("/bulk-update")
    @Operation(summary="Áp dụng nhiều quy tắc")
    public Object postAdminRoomPricesBulkUpdate(@Valid @RequestBody Prices body){
        return service.bulk(body);
    }
}
