package com.homestay.controller.customer;

import com.homestay.dto.request.Search;
import com.homestay.service.CatalogQuery;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.homestay.util.ServiceSupport.*;

@RestController
@RequestMapping("/api/rooms")
@Tag(name="Room")
public class RoomController {
    private final CatalogQuery service;
    public RoomController(CatalogQuery service){this.service=service;}
    @GetMapping("/{slug}/images")
    @Operation(summary="Album ảnh")
    public Object getRoomsSlugImages(@PathVariable String slug){
        return service.detail(true,slug,"images");
    }

    @GetMapping("/{slug}/amenities")
    @Operation(summary="Tiện ích")
    public Object getRoomsSlugAmenities(@PathVariable String slug){
        return service.detail(true,slug,"amenities");
    }

    @GetMapping("/{slug}/reviews")
    @Operation(summary="Đánh giá")
    public Object getRoomsSlugReviews(@PathVariable String slug){
        return service.detail(true,slug,"reviews");
    }

    @GetMapping("/search")
    @Operation(summary="Tìm phòng theo điều kiện")
    public Object getRoomsSearch(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.search(filter,true,false,null,false,false);
    }

    @GetMapping("/featured")
    @Operation(summary="Phòng nổi bật")
    public Object getRoomsFeatured(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.search(filter,true,false,null,true,false);
    }

    @GetMapping("/{slug}/prices")
    @Operation(summary="Bảng giá")
    public Object getRoomsSlugPrices(@PathVariable String slug){
        return service.rates(id(service.find(true,slug),"id"),"all");
    }

    @GetMapping("/{slug}/similar")
    @Operation(summary="Phòng cùng cơ sở")
    public Object getRoomsSlugSimilar(@PathVariable String slug){
        return service.similar(slug);
    }
}
