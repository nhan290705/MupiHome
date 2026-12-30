package com.homestay.controller.admin;

import com.homestay.dto.request.PromoForm;
import com.homestay.dto.request.Status;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/promotions")
@Tag(name="Admin Promotion")
public class AdminPromotionController {
    private final AdminService service;
    public AdminPromotionController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm mã ưu đãi")
    public Object getAdminPromotions(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("promotions",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết mã ưu đãi")
    public Object getAdminPromotionsId(@PathVariable long id){
        return service.get("promotions",id);
    }

    @PostMapping("")
    @Operation(summary="Tạo mã ưu đãi")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminPromotions(@Valid @RequestBody PromoForm body){
        return service.save("promotions",null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa mã ưu đãi")
    public Object putAdminPromotionsId(@PathVariable long id, @Valid @RequestBody PromoForm body){
        return service.save("promotions",id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Xóa mã ưu đãi")
    public Object deleteAdminPromotionsId(@PathVariable long id){
        return service.deactivate("promotions",id,"INACTIVE",true,false);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary="Cập nhật trạng thái mã ưu đãi")
    public Object patchAdminPromotionsIdStatus(@PathVariable long id, @Valid @RequestBody Status body){
        return service.deactivate("promotions",id,body.status(),false,false);
    }

    @GetMapping("/{id}/usages")
    @Operation(summary="Đơn dùng ưu đãi")
    public Object getAdminPromotionsIdUsages(@PathVariable long id){
        return service.promo(id,false);
    }

    @GetMapping("/{id}/statistics")
    @Operation(summary="Thống kê ưu đãi")
    public Object getAdminPromotionsIdStatistics(@PathVariable long id){
        return service.promo(id,true);
    }
}
