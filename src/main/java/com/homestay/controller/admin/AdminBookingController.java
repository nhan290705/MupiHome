package com.homestay.controller.admin;

import com.homestay.dto.request.Dates;
import com.homestay.dto.request.Extend;
import com.homestay.dto.request.Note;
import com.homestay.dto.request.Reservation;
import com.homestay.dto.request.Transfer;
import com.homestay.service.BookingService;
import java.time.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/bookings")
@Tag(name="Admin Booking")
public class AdminBookingController {
    private final BookingService service;
    public AdminBookingController(BookingService service){this.service=service;}
    @GetMapping("")
    @Operation(summary="Tìm kiếm đơn")
    public Object getAdminBookings(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String keyword, @RequestParam(required=false) String status, @RequestParam(required=false) Long propertyId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to){
        return service.list(null,page,size,keyword,status,propertyId,from,to);
    }

    @PostMapping("")
    @Operation(summary="Tạo đơn thủ công")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postAdminBookings(@RequestParam long customerId, @Valid @RequestBody Reservation body){
        return service.create(body,customerId);
    }

    @GetMapping("/{id}")
    @Operation(summary="Chi tiết đơn")
    public Object getAdminBookingsId(@PathVariable long id){
        return service.detail(id,true,"");
    }

    @GetMapping("/{id}/history")
    @Operation(summary="Lịch sử thay đổi")
    public Object getAdminBookingsIdHistory(@PathVariable long id){
        return service.detail(id,true,"history");
    }

    @GetMapping("/{id}/payments")
    @Operation(summary="Giao dịch của đơn")
    public Object getAdminBookingsIdPayments(@PathVariable long id){
        return service.detail(id,true,"payments");
    }

    @GetMapping("/{id}/invoice")
    @Operation(summary="Phiếu thanh toán")
    public Object getAdminBookingsIdInvoice(@PathVariable long id){
        return service.detail(id,true,"invoice");
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary="Xác nhận trả sau")
    public Object postAdminBookingsIdConfirm(@PathVariable long id){
        return service.transition(id,true,"CONFIRMED","confirm");
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary="Hủy đơn")
    public Object postAdminBookingsIdCancel(@PathVariable long id, @Valid @RequestBody Note body){
        return service.transition(id,true,"CANCELLED",body.reason());
    }

    @PostMapping("/{id}/check-in")
    @Operation(summary="Nhận phòng")
    public Object postAdminBookingsIdCheckIn(@PathVariable long id){
        return service.transition(id,true,"CHECKED_IN","check-in");
    }

    @PostMapping("/{id}/check-out")
    @Operation(summary="Trả phòng")
    public Object postAdminBookingsIdCheckOut(@PathVariable long id){
        return service.transition(id,true,"CHECKED_OUT","check-out");
    }

    @PostMapping("/{id}/notes")
    @Operation(summary="Ghi chú nội bộ")
    public Object postAdminBookingsIdNotes(@PathVariable long id, @Valid @RequestBody Note body){
        return service.notes(id,body);
    }

    @PutMapping("/{id}")
    @Operation(summary="Cập nhật đơn")
    public Object putAdminBookingsId(@PathVariable long id, @Valid @RequestBody Reservation body){
        return service.modify(id,null,null,null,body);
    }

    @PostMapping("/{id}/change-room")
    @Operation(summary="Đổi phòng")
    public Object postAdminBookingsIdChangeRoom(@PathVariable long id, @Valid @RequestBody Transfer body){
        return service.modify(id,body.roomId(),null,null,null);
    }

    @PostMapping("/{id}/reschedule")
    @Operation(summary="Đổi lịch")
    public Object postAdminBookingsIdReschedule(@PathVariable long id, @Valid @RequestBody Dates body){
        return service.modify(id,null,body,null,null);
    }

    @PostMapping("/{id}/extend")
    @Operation(summary="Gia hạn")
    public Object postAdminBookingsIdExtend(@PathVariable long id, @Valid @RequestBody Extend body){
        return service.modify(id,null,null,body,null);
    }
}
