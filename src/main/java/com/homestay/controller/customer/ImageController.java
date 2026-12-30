package com.homestay.controller.customer;

import com.homestay.service.MediaService;
import org.springframework.web.bind.annotation.*;

@RestController
public class ImageController{
    private final MediaService service;
    public ImageController(MediaService service){this.service=service;}
    @GetMapping("/uploads/{*path}")
    @io.swagger.v3.oas.annotations.Hidden
    public org.springframework.http.ResponseEntity<?> read(@PathVariable String path){return service.image(path.substring(1));}
}
