package com.homestay.controller.customer;

import com.homestay.dto.request.Dates;
import com.homestay.dto.request.Note;
import com.homestay.dto.request.Reservation;
import com.homestay.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.homestay.util.ServiceSupport.*;

@RestController
@RequestMapping("/api/bookings")
@Tag(name="Booking")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service){this.service=service;}
    @PostMapping("")
    @Operation(summary="Tạo đơn và giữ phòng")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postBookings(@Valid @RequestBody Reservation body){
        return service.create(body,null);
    }

    @GetMapping("")
    @Operation(summary="Đơn của tôi")
    public Object getBookings(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) String status){
        return service.list(me(),page,size,null,status,null,null,null);
    }

    @GetMapping("/code/{bookingCode}")
    @Operation(summary="Tìm đơn theo mã")
    public Object getBookingsCodeBookingCode(@PathVariable String bookingCode){
        return service.code(bookingCode);
    }

    @GetMapping("/{bookingId}")
    @Operation(summary="Chi tiết đơn")
    public Object getBookingsBookingId(@PathVariable long bookingId){
        return service.detail(bookingId,false,"");
    }

    @GetMapping("/{bookingId}/status")
    @Operation(summary="Trạng thái đơn")
    public Object getBookingsBookingIdStatus(@PathVariable long bookingId){
        return service.detail(bookingId,false,"status");
    }

    @GetMapping("/{bookingId}/payment")
    @Operation(summary="Thanh toán của đơn")
    public Object getBookingsBookingIdPayment(@PathVariable long bookingId){
        return service.detail(bookingId,false,"payment");
    }

    @GetMapping("/{bookingId}/hold-status")
    @Operation(summary="Thời gian giữ còn lại")
    public Object getBookingsBookingIdHoldStatus(@PathVariable long bookingId){
        return service.detail(bookingId,false,"hold-status");
    }

    @GetMapping("/{bookingId}/invoice")
    @Operation(summary="Phiếu thanh toán")
    public Object getBookingsBookingIdInvoice(@PathVariable long bookingId){
        return service.detail(bookingId,false,"invoice");
    }

    @PostMapping("/{bookingId}/cancel")
    @Operation(summary="Hủy đơn")
    public Object postBookingsBookingIdCancel(@PathVariable long bookingId, @Valid @RequestBody Note body){
        return service.transition(bookingId,false,"CANCELLED",body.reason());
    }

    @PostMapping("/{bookingId}/rebook")
    @Operation(summary="Đặt lại theo lịch mới")
    @ResponseStatus(HttpStatus.CREATED)
    public Object postBookingsBookingIdRebook(@PathVariable long bookingId, @Valid @RequestBody Dates body){
        return service.rebook(bookingId,body);
    }
}
