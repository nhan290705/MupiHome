package com.homestay.controller.admin;

import com.homestay.service.CalendarService;
import java.time.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin")
@Tag(name="Admin Calendar")
public class CalendarController {
    private final CalendarService service;
    public CalendarController(CalendarService service){this.service=service;}
    @GetMapping("/calendar")
    @Operation(summary="Lịch tổng")
    public Object getAdminCalendar(@RequestParam(required=false) Long roomId, @RequestParam(required=false) Long propertyId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to, @RequestParam(required=false) String status){
        return service.timeline(roomId,propertyId,from,to,status,true,null);
    }

    @GetMapping("/calendar/timeline")
    @Operation(summary="Dòng thời gian")
    public Object getAdminCalendarTimeline(@RequestParam(required=false) Long roomId, @RequestParam(required=false) Long propertyId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to, @RequestParam(required=false) String status){
        return service.timeline(roomId,propertyId,from,to,status,true,null);
    }

    @GetMapping("/calendar/rooms/{roomId}")
    @Operation(summary="Lịch của phòng")
    public Object getAdminCalendarRoomsRoomId(@PathVariable long roomId, @RequestParam(required=false) Long propertyId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to, @RequestParam(required=false) String status){
        return service.timeline(roomId,propertyId,from,to,status,true,null);
    }

    @GetMapping("/calendar/properties/{propertyId}")
    @Operation(summary="Lịch theo cơ sở")
    public Object getAdminCalendarPropertiesPropertyId(@RequestParam(required=false) Long roomId, @PathVariable long propertyId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to, @RequestParam(required=false) String status){
        return service.timeline(roomId,propertyId,from,to,status,true,null);
    }

    @GetMapping("/calendar/availability")
    @Operation(summary="Khoảng trống")
    public Object getAdminCalendarAvailability(@RequestParam(required=false) Long roomId, @RequestParam(required=false) Long propertyId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to){
        return service.timeline(roomId,propertyId,from,to,"AVAILABLE",true,null);
    }

    @GetMapping("/rooms/{id}/calendar")
    @Operation(summary="Lịch vận hành")
    public Object getAdminRoomsIdCalendar(@PathVariable long id, @RequestParam(required=false) Long propertyId, @RequestParam(required=false) OffsetDateTime from, @RequestParam(required=false) OffsetDateTime to, @RequestParam(required=false) String status){
        return service.timeline(id,propertyId,from,to,status,true,null);
    }
}
