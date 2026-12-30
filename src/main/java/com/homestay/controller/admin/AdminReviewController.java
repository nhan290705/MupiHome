package com.homestay.controller.admin;

import com.homestay.dto.request.Flag;
import com.homestay.dto.request.Note;
import com.homestay.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/reviews")
@Tag(name="Admin Review")
public class AdminReviewController {
    private final AdminService service;
    public AdminReviewController(AdminService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm đánh giá")
    public Object getAdminReviews(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword){
        return service.list("reviews",page,size,keyword,null,null);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết đánh giá")
    public Object getAdminReviewsId(@PathVariable long id){
        return service.get("reviews",id);
    }

    @PatchMapping("/{id}/visibility")
    @Operation(summary="Ẩn hoặc hiện đánh giá")
    public Object patchAdminReviewsIdVisibility(@PathVariable long id, @Valid @RequestBody Flag body){
        return service.moderate(id,body,null,false);
    }

    @PostMapping("/{id}/reply")
    @Operation(summary="Trả lời")
    public Object postAdminReviewsIdReply(@PathVariable long id, @Valid @RequestBody Note body){
        return service.moderate(id,null,body,true);
    }

    @PutMapping("/{id}/reply")
    @Operation(summary="Sửa trả lời")
    public Object putAdminReviewsIdReply(@PathVariable long id, @Valid @RequestBody Note body){
        return service.moderate(id,null,body,false);
    }

    @DeleteMapping("/{id}/reply")
    @Operation(summary="Gỡ trả lời")
    public Object deleteAdminReviewsIdReply(@PathVariable long id){
        return service.moderate(id,null,null,false);
    }
}
