package com.homestay.controller.admin;

import com.homestay.service.AdminService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/audit-logs")
@Tag(name="Admin Audit Logs")
public class AdminAuditController {
    private final AdminService service;
    public AdminAuditController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm nhật ký")
    public Object getAdminAuditLogs(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("audit_logs",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết nhật ký")
    public Object getAdminAuditLogsId(@PathVariable long id){
        return service.get("audit_logs",id);
    }
}
