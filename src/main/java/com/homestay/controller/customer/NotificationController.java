package com.homestay.controller.customer;

import com.homestay.service.MemberService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.homestay.util.ServiceSupport.*;

@RestController
@RequestMapping("/api/notifications")
@Tag(name="Notification")
public class NotificationController {
    private final MemberService service;
    public NotificationController(MemberService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Thông báo của tôi")
    public Object getNotifications(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size){
        return service.history(me(),"notifications",page,size);
    }

    @GetMapping("/unread-count")
    @Operation(summary="Đếm chưa đọc")
    public Object getNotificationsUnreadCount(){
        return service.notify(null,false);
    }

    @PatchMapping("/{id}/read")
    @Operation(summary="Đánh dấu đã đọc")
    public Object patchNotificationsIdRead(@PathVariable long id){
        return service.notify(id,false);
    }

    @PatchMapping("/read-all")
    @Operation(summary="Đọc tất cả")
    public Object patchNotificationsReadAll(){
        return service.notify(null,true);
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Xóa thông báo")
    public Object deleteNotificationsId(@PathVariable long id){
        return service.notify(id,true);
    }
}
