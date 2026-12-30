package com.homestay.controller.admin;

import com.homestay.dto.request.Block;
import com.homestay.dto.request.Blocks;
import com.homestay.service.CalendarService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/room-blocks")
@Tag(name="Admin Calendar")
public class BlockController {
    private final CalendarService service;
    public BlockController(CalendarService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Danh sách khóa lịch")
    public Object getAdminRoomBlocks(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) Long roomId){
        return service.list(roomId,page,size);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết khóa lịch")
    public Object getAdminRoomBlocksId(@PathVariable long id){
        return service.get(id);
    }

    @PostMapping("")
    @Operation(summary="Khóa lịch")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminRoomBlocks(@Valid @RequestBody Block body){
        return service.block(null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa lịch khóa")
    public Object putAdminRoomBlocksId(@PathVariable long id, @Valid @RequestBody Block body){
        return service.block(id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Mở khóa lịch")
    public Object deleteAdminRoomBlocksId(@PathVariable long id){
        return service.release(id);
    }

    @PostMapping("/bulk")
    @Operation(summary="Khóa nhiều phòng")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminRoomBlocksBulk(@Valid @RequestBody Blocks body){
        return service.bulk(body);
    }
}
