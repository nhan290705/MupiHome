package com.homestay.controller.admin;

import com.homestay.dto.request.Refund;
import com.homestay.service.AdminService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/refunds")
@Tag(name="Admin Refund")
public class AdminRefundController {
    private final AdminService service;
    public AdminRefundController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm hoàn tiền")
    public Object getAdminRefunds(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("refunds",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết hoàn tiền")
    public Object getAdminRefundsId(@PathVariable long id){
        return service.get("refunds",id);
    }
}
