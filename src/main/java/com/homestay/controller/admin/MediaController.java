package com.homestay.controller.admin;

import com.homestay.service.MediaService;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.multipart.MultipartFile;
@RestController
@RequestMapping("/api/admin/media")
@Tag(name="Admin Media")
public class MediaController {
    private final MediaService service;
    public MediaController(MediaService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Danh sách ảnh")
    public Object getAdminMedia(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.list(page,size);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết ảnh")
    public Object getAdminMediaId(@PathVariable long id){
        return service.get(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Gỡ ảnh không còn liên kết")
    public Object deleteAdminMediaId(@PathVariable long id){
        return service.remove(id);
    }

    @PostMapping(value="/upload",consumes="multipart/form-data")
    @Operation(summary="Tải lên một ảnh")
    public Object postAdminMediaUpload(@RequestParam MultipartFile file){
        return service.upload(file);
    }

    @PostMapping(value="/upload-multiple",consumes="multipart/form-data")
    @Operation(summary="Tải lên nhiều ảnh")
    public Object postAdminMediaUploadMultiple(@RequestParam List<MultipartFile> files){
        return service.multiple(files);
    }
}
