package com.homestay.controller.admin;

import com.homestay.dto.request.Ids;
import com.homestay.dto.request.Image;
import com.homestay.dto.request.PropertyForm;
import com.homestay.dto.request.Status;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/properties")
@Tag(name="Admin Property")
public class AdminPropertyController {
    private final AdminService service;
    public AdminPropertyController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm cơ sở")
    public Object getAdminProperties(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("properties",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết cơ sở")
    public Object getAdminPropertiesId(@PathVariable long id){
        return service.get("properties",id);
    }

    @PostMapping("")
    @Operation(summary="Tạo cơ sở")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminProperties(@Valid @RequestBody PropertyForm body){
        return service.save("properties",null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa cơ sở")
    public Object putAdminPropertiesId(@PathVariable long id, @Valid @RequestBody PropertyForm body){
        return service.save("properties",id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Xóa cơ sở")
    public Object deleteAdminPropertiesId(@PathVariable long id){
        return service.deactivate("properties",id,"INACTIVE",true,false);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary="Cập nhật trạng thái cơ sở")
    public Object patchAdminPropertiesIdStatus(@PathVariable long id, @Valid @RequestBody Status body){
        return service.deactivate("properties",id,body.status(),false,false);
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary="Khôi phục cơ sở")
    public Object patchAdminPropertiesIdRestore(@PathVariable long id){
        return service.deactivate("properties",id,"ACTIVE",false,true);
    }

    @GetMapping("/{id}/rooms")
    @Operation(summary="Danh sách phòng")
    public Object getAdminPropertiesIdRooms(@PathVariable long id, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.list("rooms",page,size,null,"property_id",id);
    }

    @GetMapping("/{id}/images")
    @Operation(summary="Danh sách ảnh cơ sở")
    public Object getAdminPropertiesIdImages(@PathVariable long id){
        return service.links("property",id,"images",null,null);
    }

    @PostMapping("/{id}/images")
    @Operation(summary="Thêm ảnh cơ sở")
    public Object postAdminPropertiesIdImages(@PathVariable long id, @Valid @RequestBody Image body){
        return service.links("property",id,"add",body.mediaId(),null);
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @Operation(summary="Gỡ ảnh cơ sở")
    public Object deleteAdminPropertiesIdImagesImageId(@PathVariable long id, @PathVariable long imageId){
        return service.links("property",id,"delete",imageId,null);
    }

    @PatchMapping("/{id}/images/{imageId}/cover")
    @Operation(summary="Đặt ảnh bìa cơ sở")
    public Object patchAdminPropertiesIdImagesImageIdCover(@PathVariable long id, @PathVariable long imageId){
        return service.links("property",id,"cover",imageId,null);
    }

    @PutMapping("/{id}/images/reorder")
    @Operation(summary="Sắp xếp ảnh cơ sở")
    public Object putAdminPropertiesIdImagesReorder(@PathVariable long id, @Valid @RequestBody Ids body){
        return service.links("property",id,"order",null,body);
    }

    @GetMapping("/{id}/amenities")
    @Operation(summary="Xem tiện ích cơ sở")
    public Object getAdminPropertiesIdAmenities(@PathVariable long id){
        return service.links("property",id,"amenities",null,null);
    }

    @PutMapping("/{id}/amenities")
    @Operation(summary="Gán tiện ích cơ sở")
    public Object putAdminPropertiesIdAmenities(@PathVariable long id, @Valid @RequestBody Ids body){
        return service.links("property",id,"amenities",null,body);
    }
}
