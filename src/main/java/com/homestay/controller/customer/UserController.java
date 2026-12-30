package com.homestay.controller.customer;

import com.homestay.dto.request.Location;
import com.homestay.dto.request.Profile;
import com.homestay.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.homestay.util.ServiceSupport.*;

@RestController
@RequestMapping("/api/users/me")
@Tag(name="User")
public class UserController {
    private final MemberService service;
    public UserController(MemberService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Hồ sơ cá nhân")
    public Object getUsersMe(){
        return service.profile(me(),false);
    }

    @PutMapping("")
    @Operation(summary="Cập nhật hồ sơ")
    public Object putUsersMe(@Valid @RequestBody Profile body){
        return service.update(me(),body,false);
    }

    @PatchMapping(value="/avatar",consumes="multipart/form-data")
    @Operation(summary="Đổi ảnh đại diện")
    public Object patchUsersMeAvatar(@RequestParam org.springframework.web.multipart.MultipartFile file){
        return service.avatar(file);
    }

    @DeleteMapping("/avatar")
    @Operation(summary="Gỡ ảnh đại diện")
    public Object deleteUsersMeAvatar(){
        return service.avatar(null);
    }

    @PutMapping("/location")
    @Operation(summary="Lưu vị trí được đồng ý")
    public Object putUsersMeLocation(@Valid @RequestBody Location body){
        return service.location(body);
    }

    @GetMapping("/bookings")
    @Operation(summary="Lịch sử đặt phòng")
    public Object getUsersMeBookings(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(me(),"bookings",page,size);
    }

    @GetMapping("/payments")
    @Operation(summary="Lịch sử thanh toán")
    public Object getUsersMePayments(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(me(),"payments",page,size);
    }

    @GetMapping("/reviews")
    @Operation(summary="Đánh giá")
    public Object getUsersMeReviews(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(me(),"reviews",page,size);
    }

    @GetMapping("/favorites")
    @Operation(summary="Phòng yêu thích")
    public Object getUsersMeFavorites(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(me(),"favorites",page,size);
    }
}
