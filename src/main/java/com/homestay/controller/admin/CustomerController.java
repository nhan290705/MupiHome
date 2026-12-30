package com.homestay.controller.admin;

import com.homestay.dto.request.Profile;
import com.homestay.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/customers")
@Tag(name="Admin Customer")
public class CustomerController {
    private final MemberService service;
    public CustomerController(MemberService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm khách hàng")
    public Object getAdminCustomers(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword, @RequestParam(required=false) String status){
        return service.customers(page,size,keyword,status);
    }

    @GetMapping("/{id}")
    @Operation(summary="Hồ sơ khách hàng")
    public Object getAdminCustomersId(@PathVariable long id){
        return service.profile(id,true);
    }

    @PutMapping("/{id}")
    @Operation(summary="Cập nhật khách hàng")
    public Object putAdminCustomersId(@PathVariable long id, @Valid @RequestBody Profile body){
        return service.update(id,body,true);
    }

    @PatchMapping("/{id}/lock")
    @Operation(summary="Khóa tài khoản")
    public Object patchAdminCustomersIdLock(@PathVariable long id){
        return service.lock(id,true);
    }

    @PatchMapping("/{id}/unlock")
    @Operation(summary="Mở khóa tài khoản")
    public Object patchAdminCustomersIdUnlock(@PathVariable long id){
        return service.lock(id,false);
    }

    @GetMapping("/{id}/bookings")
    @Operation(summary="Lịch sử đặt phòng")
    public Object getAdminCustomersIdBookings(@PathVariable long id, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(id,"bookings",page,size);
    }

    @GetMapping("/{id}/reviews")
    @Operation(summary="Đánh giá")
    public Object getAdminCustomersIdReviews(@PathVariable long id, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(id,"reviews",page,size);
    }

    @GetMapping("/{id}/payments")
    @Operation(summary="Lịch sử thanh toán")
    public Object getAdminCustomersIdPayments(@PathVariable long id, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(id,"payments",page,size);
    }

    @GetMapping("/{id}/statistics")
    @Operation(summary="Thống kê khách hàng")
    public Object getAdminCustomersIdStatistics(@PathVariable long id, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(id,"statistics",page,size);
    }
}
