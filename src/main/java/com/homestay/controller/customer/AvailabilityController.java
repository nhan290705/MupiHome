package com.homestay.controller.customer;

import com.homestay.dto.request.Search;
import com.homestay.dto.response.Availability;
import com.homestay.enums.RentalType;
import com.homestay.service.CalendarService;
import java.time.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name="Availability")
public class AvailabilityController {
    private final CalendarService service;
    public AvailabilityController(CalendarService service){this.service=service;}
    @GetMapping("/availability/search")
    @Operation(summary="Tìm phòng trống")
    public Object getAvailabilitySearch(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.search(filter,null,null);
    }

    @GetMapping("/availability/properties/{propertyId}")
    @Operation(summary="Phòng trống theo cơ sở")
    public Object getAvailabilityPropertiesPropertyId(@PathVariable long propertyId, @Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.search(filter,propertyId,null);
    }

    @GetMapping("/properties/{slug}/availability")
    @Operation(summary="Tra lịch trống cơ sở")
    public Object getPropertiesSlugAvailability(@PathVariable String slug, @Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute Search filter){
        return service.search(filter,null,slug);
    }

    @GetMapping("/rooms/{slug}/availability")
    @Operation(summary="Kiểm tra thời gian thuê")
    public Object getRoomsSlugAvailability(@PathVariable String slug, @RequestParam OffsetDateTime checkIn, @RequestParam OffsetDateTime checkOut, @RequestParam(defaultValue="1") int guests, @RequestParam(defaultValue="DAILY") RentalType rentalType){
        return service.check(slug,null,checkIn,checkOut,guests,rentalType);
    }

    @GetMapping("/availability/rooms/{roomId}")
    @Operation(summary="Kiểm tra thời gian thuê")
    public Object getAvailabilityRoomsRoomId(@PathVariable long roomId, @RequestParam OffsetDateTime checkIn, @RequestParam OffsetDateTime checkOut, @RequestParam(defaultValue="1") int guests, @RequestParam(defaultValue="DAILY") RentalType rentalType){
        return service.check(null,roomId,checkIn,checkOut,guests,rentalType);
    }

    @GetMapping("/rooms/{slug}/calendar")
    @Operation(summary="Lịch trống công khai")
    public Object getRoomsSlugCalendar(@PathVariable String slug, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to){
        return service.timeline(null,null,from,to,null,false,slug);
    }

    @GetMapping("/availability/rooms/{roomId}/calendar")
    @Operation(summary="Lịch trống công khai")
    public Object getAvailabilityRoomsRoomIdCalendar(@PathVariable long roomId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to){
        return service.timeline(roomId,null,from,to,null,false,null);
    }

    @GetMapping("/availability/rooms/{roomId}/time-slots")
    @Operation(summary="Lịch trống công khai")
    public Object getAvailabilityRoomsRoomIdTimeSlots(@PathVariable long roomId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to){
        return service.timeline(roomId,null,from,to,"AVAILABLE",false,null);
    }
}
