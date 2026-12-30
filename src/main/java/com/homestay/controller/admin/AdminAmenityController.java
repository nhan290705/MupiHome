package com.homestay.controller.admin;

import com.homestay.dto.request.AmenityForm;
import com.homestay.dto.request.Status;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/amenities")
@Tag(name="Admin Amenity")
public class AdminAmenityController {
    private final AdminService service;
    public AdminAmenityController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm tiện ích")
    public Object getAdminAmenities(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("amenities",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết tiện ích")
    public Object getAdminAmenitiesId(@PathVariable long id){
        return service.get("amenities",id);
    }

    @PostMapping("")
    @Operation(summary="Tạo tiện ích")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminAmenities(@Valid @RequestBody AmenityForm body){
        return service.save("amenities",null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa tiện ích")
    public Object putAdminAmenitiesId(@PathVariable long id, @Valid @RequestBody AmenityForm body){
        return service.save("amenities",id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Xóa tiện ích")
    public Object deleteAdminAmenitiesId(@PathVariable long id){
        return service.deactivate("amenities",id,"INACTIVE",true,false);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary="Cập nhật trạng thái tiện ích")
    public Object patchAdminAmenitiesIdStatus(@PathVariable long id, @Valid @RequestBody Status body){
        return service.deactivate("amenities",id,body.status(),false,false);
    }
}
