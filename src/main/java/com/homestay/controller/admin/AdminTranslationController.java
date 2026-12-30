package com.homestay.controller.admin;

import com.homestay.dto.request.TranslationForm;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/translations")
@Tag(name="Admin Translation")
public class AdminTranslationController {
    private final AdminService service;
    public AdminTranslationController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm bản dịch")
    public Object getAdminTranslations(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("translations",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết bản dịch")
    public Object getAdminTranslationsId(@PathVariable long id){
        return service.get("translations",id);
    }

    @PostMapping("")
    @Operation(summary="Tạo bản dịch")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminTranslations(@Valid @RequestBody TranslationForm body){
        return service.save("translations",null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa bản dịch")
    public Object putAdminTranslationsId(@PathVariable long id, @Valid @RequestBody TranslationForm body){
        return service.save("translations",id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Xóa bản dịch")
    public Object deleteAdminTranslationsId(@PathVariable long id){
        return service.deactivate("translations",id,"INACTIVE",true,false);
    }

    @GetMapping("/{entityType}/{entityId}")
    @Operation(summary="Tra bản dịch")
    public Object getAdminTranslationsEntityTypeEntityId(@PathVariable String entityType, @PathVariable long entityId){
        return service.translations(entityType,entityId);
    }
}
