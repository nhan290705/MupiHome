package com.homestay.controller.customer;

import com.homestay.dto.request.Search;
import com.homestay.service.CatalogQuery;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.homestay.util.ServiceSupport.*;

@RestController
@RequestMapping("/api/properties")
@Tag(name="Property")
public class PropertyController {
    private final CatalogQuery service;
    public PropertyController(CatalogQuery service){this.service=service;}
    @GetMapping("/{slug}/images")
    @Operation(summary="Album ảnh")
    public Object getPropertiesSlugImages(@PathVariable String slug){
        return service.detail(false,slug,"images");
    }

    @GetMapping("/{slug}/amenities")
    @Operation(summary="Tiện ích")
    public Object getPropertiesSlugAmenities(@PathVariable String slug){
        return service.detail(false,slug,"amenities");
    }

    @GetMapping("/{slug}/reviews")
    @Operation(summary="Đánh giá")
    public Object getPropertiesSlugReviews(@PathVariable String slug){
        return service.detail(false,slug,"reviews");
    }

    @GetMapping("/nearby")
    @Operation(summary="Cơ sở lân cận")
    public Object getPropertiesNearby(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.geo(filter,true);
    }

    @GetMapping("/map")
    @Operation(summary="Danh sách trên bản đồ")
    public Object getPropertiesMap(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.geo(filter,false);
    }

    @GetMapping("/cities")
    @Operation(summary="Thành phố")
    public Object getPropertiesCities(){
        return service.home("cities");
    }

    @GetMapping("/{slug}/rooms")
    @Operation(summary="Phòng của cơ sở")
    public Object getPropertiesSlugRooms(@PathVariable String slug, @Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.search(filter,true,false,id(service.find(false,slug),"id"),false,false);
    }
}
