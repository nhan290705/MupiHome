package com.homestay.controller.customer;

import com.homestay.service.CatalogQuery;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/home")
@Tag(name="Homepage")
public class HomepageController {
    private final CatalogQuery service;
    public HomepageController(CatalogQuery service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Dữ liệu trang chủ")
    public Object getHome(){
        return service.home("");
    }

    @GetMapping("/banners")
    @Operation(summary="Ảnh bìa")
    public Object getHomeBanners(){
        return service.home("banners");
    }

    @GetMapping("/featured-properties")
    @Operation(summary="Cơ sở nổi bật")
    public Object getHomeFeaturedProperties(){
        return service.home("featured-properties");
    }

    @GetMapping("/featured-rooms")
    @Operation(summary="Phòng nổi bật")
    public Object getHomeFeaturedRooms(){
        return service.home("featured-rooms");
    }

    @GetMapping("/promotions")
    @Operation(summary="Ưu đãi hiện hành")
    public Object getHomePromotions(){
        return service.home("promotions");
    }

    @GetMapping("/reviews")
    @Operation(summary="Đánh giá gần đây")
    public Object getHomeReviews(){
        return service.home("reviews");
    }

    @GetMapping("/amenities")
    @Operation(summary="Tiện ích")
    public Object getHomeAmenities(){
        return service.home("amenities");
    }
}
