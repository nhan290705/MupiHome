package com.homestay.controller.customer;

import com.homestay.dto.request.Search;
import com.homestay.service.CatalogQuery;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogQuery service;
    public CatalogController(CatalogQuery service){this.service=service;}
    @GetMapping("/branches") @Operation(tags="Property",summary="Danh sách chi nhánh")
    public Object branches(){return service.home("cities");}
    @GetMapping("/amenities") @Operation(tags="Amenity",summary="Tiện ích đang hoạt động")
    public Object amenities(){return service.amenities(null,0);}
    @GetMapping("/properties") @Operation(tags="Property",summary="Tìm cơ sở")
    public Object properties(@jakarta.validation.Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.search(filter,false,true,null,false,false);
    }
    @GetMapping("/rooms") @Operation(tags="Room",summary="Tìm phòng")
    public Object rooms(@jakarta.validation.Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.search(filter,true,true,null,false,false);
    }
    @GetMapping("/rooms/{slug}") @Operation(tags="Room",summary="Chi tiết phòng theo slug hoặc ID")
    public Object room(@PathVariable String slug){return service.detail(true,slug,"");}
    @GetMapping("/properties/{slug}") @Operation(tags="Property",summary="Chi tiết cơ sở")
    public Object property(@PathVariable String slug){return service.detail(false,slug,"");}
}
