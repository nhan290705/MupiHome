package com.homestay.controller.admin;

import com.homestay.dto.request.FeeForm;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/holiday-surcharges")
@Tag(name="Admin Fee")
public class AdminFeeController {
    private final AdminService service;
    public AdminFeeController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm phụ thu")
    public Object getAdminHolidaySurcharges(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("surcharges",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết phụ thu")
    public Object getAdminHolidaySurchargesId(@PathVariable long id){
        return service.get("surcharges",id);
    }

    @PostMapping("")
    @Operation(summary="Tạo phụ thu")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminHolidaySurcharges(@Valid @RequestBody FeeForm body){
        return service.save("surcharges",null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa phụ thu")
    public Object putAdminHolidaySurchargesId(@PathVariable long id, @Valid @RequestBody FeeForm body){
        return service.save("surcharges",id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Xóa phụ thu")
    public Object deleteAdminHolidaySurchargesId(@PathVariable long id){
        return service.deactivate("surcharges",id,"INACTIVE",true,false);
    }
}
