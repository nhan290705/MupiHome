package com.homestay.controller.admin;

import com.homestay.dto.request.Flag;
import com.homestay.dto.request.Ids;
import com.homestay.dto.request.Image;
import com.homestay.dto.request.RoomForm;
import com.homestay.dto.request.Status;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/rooms")
@Tag(name="Admin Room")
public class AdminRoomController {
    private final AdminService service;
    public AdminRoomController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm phòng")
    public Object getAdminRooms(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("rooms",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết phòng")
    public Object getAdminRoomsId(@PathVariable long id){
        return service.get("rooms",id);
    }

    @PostMapping("")
    @Operation(summary="Tạo phòng")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminRooms(@Valid @RequestBody RoomForm body){
        return service.save("rooms",null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa phòng")
    public Object putAdminRoomsId(@PathVariable long id, @Valid @RequestBody RoomForm body){
        return service.save("rooms",id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Xóa phòng")
    public Object deleteAdminRoomsId(@PathVariable long id){
        return service.deactivate("rooms",id,"INACTIVE",true,false);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary="Cập nhật trạng thái phòng")
    public Object patchAdminRoomsIdStatus(@PathVariable long id, @Valid @RequestBody Status body){
        return service.deactivate("rooms",id,body.status(),false,false);
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary="Khôi phục phòng")
    public Object patchAdminRoomsIdRestore(@PathVariable long id){
        return service.deactivate("rooms",id,"ACTIVE",false,true);
    }

    @GetMapping("/{id}/bookings")
    @Operation(summary="Lịch sử đặt phòng")
    public Object getAdminRoomsIdBookings(@PathVariable long id, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.list("bookings",page,size,null,"room_id",id);
    }

    @GetMapping("/{id}/images")
    @Operation(summary="Danh sách ảnh phòng")
    public Object getAdminRoomsIdImages(@PathVariable long id){
        return service.links("room",id,"images",null,null);
    }

    @PostMapping("/{id}/images")
    @Operation(summary="Thêm ảnh phòng")
    public Object postAdminRoomsIdImages(@PathVariable long id, @Valid @RequestBody Image body){
        return service.links("room",id,"add",body.mediaId(),null);
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @Operation(summary="Gỡ ảnh phòng")
    public Object deleteAdminRoomsIdImagesImageId(@PathVariable long id, @PathVariable long imageId){
        return service.links("room",id,"delete",imageId,null);
    }

    @PatchMapping("/{id}/images/{imageId}/cover")
    @Operation(summary="Đặt ảnh bìa phòng")
    public Object patchAdminRoomsIdImagesImageIdCover(@PathVariable long id, @PathVariable long imageId){
        return service.links("room",id,"cover",imageId,null);
    }

    @PutMapping("/{id}/images/reorder")
    @Operation(summary="Sắp xếp ảnh phòng")
    public Object putAdminRoomsIdImagesReorder(@PathVariable long id, @Valid @RequestBody Ids body){
        return service.links("room",id,"order",null,body);
    }

    @GetMapping("/{id}/amenities")
    @Operation(summary="Xem tiện ích phòng")
    public Object getAdminRoomsIdAmenities(@PathVariable long id){
        return service.links("room",id,"amenities",null,null);
    }

    @PutMapping("/{id}/amenities")
    @Operation(summary="Gán tiện ích phòng")
    public Object putAdminRoomsIdAmenities(@PathVariable long id, @Valid @RequestBody Ids body){
        return service.links("room",id,"amenities",null,body);
    }

    @PostMapping("/{id}/duplicate")
    @Operation(summary="Sao chép phòng")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminRoomsIdDuplicate(@PathVariable long id){
        return service.duplicate(id);
    }

    @PatchMapping("/{id}/featured")
    @Operation(summary="Đánh dấu nổi bật")
    public Object patchAdminRoomsIdFeatured(@PathVariable long id, @Valid @RequestBody Flag body){
        return service.feature(id,body);
    }

    @GetMapping("/{roomId}/prices")
    @Operation(summary="Quy tắc của phòng")
    public Object getAdminRoomsRoomIdPrices(@PathVariable long roomId, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.list("room_prices",page,size,null,"room_id",roomId);
    }

    @GetMapping("/{roomId}/blocks")
    @Operation(summary="Khóa lịch phòng")
    public Object getAdminRoomsRoomIdBlocks(@PathVariable long roomId, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.list("room_blocks",page,size,null,"room_id",roomId);
    }
}
