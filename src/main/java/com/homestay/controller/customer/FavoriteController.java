package com.homestay.controller.customer;

import com.homestay.service.MemberService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.homestay.util.ServiceSupport.*;

@RestController
@RequestMapping("/api/favorites")
@Tag(name="Favorite")
public class FavoriteController {
    private final MemberService service;
    public FavoriteController(MemberService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Phòng yêu thích")
    public Object getFavorites(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(me(),"favorites",page,size);
    }

    @PostMapping("/rooms/{roomId}")
    @Operation(summary="Lưu phòng")
    public Object postFavoritesRoomsRoomId(@PathVariable long roomId){
        return service.favorite(roomId,"POST");
    }

    @DeleteMapping("/rooms/{roomId}")
    @Operation(summary="Bỏ lưu")
    public Object deleteFavoritesRoomsRoomId(@PathVariable long roomId){
        return service.favorite(roomId,"DELETE");
    }

    @GetMapping("/rooms/{roomId}/status")
    @Operation(summary="Kiểm tra yêu thích")
    public Object getFavoritesRoomsRoomIdStatus(@PathVariable long roomId){
        return service.favorite(roomId,"GET");
    }
}
