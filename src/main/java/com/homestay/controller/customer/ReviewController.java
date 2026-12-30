package com.homestay.controller.customer;

import com.homestay.dto.request.Feedback;
import com.homestay.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.homestay.util.ServiceSupport.*;

@RestController
@RequestMapping("/api/reviews")
@Tag(name="Review")
public class ReviewController {
    private final MemberService service;
    public ReviewController(MemberService service){this.service=service;}
    @GetMapping("/rooms/{roomId}")
    @Operation(summary="Đánh giá theo phòng")
    public Object getReviewsRoomsRoomId(@PathVariable long roomId){
        return service.reviews(roomId,true);
    }

    @GetMapping("/properties/{propertyId}")
    @Operation(summary="Đánh giá theo cơ sở")
    public Object getReviewsPropertiesPropertyId(@PathVariable long propertyId){
        return service.reviews(propertyId,false);
    }

    @GetMapping("/me")
    @Operation(summary="Đánh giá của tôi")
    public Object getReviewsMe(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(me(),"reviews",page,size);
    }

    @PostMapping("")
    @Operation(summary="Viết đánh giá")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postReviews(@Valid @RequestBody Feedback body){
        return service.review(null,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Sửa đánh giá")
    public Object putReviewsId(@PathVariable long id, @Valid @RequestBody Feedback body){
        return service.review(id,body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Gỡ đánh giá")
    public Object deleteReviewsId(@PathVariable long id){
        return service.review(id,null);
    }
}
