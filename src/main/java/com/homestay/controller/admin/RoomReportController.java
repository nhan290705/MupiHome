package com.homestay.controller.admin;

import com.homestay.dto.request.ReportFilter;
import com.homestay.service.ReportService;
import java.time.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/rooms")
@Tag(name="Admin Room")
public class RoomReportController {
    private final ReportService service;
    public RoomReportController(ReportService service){this.service=service;}
    @GetMapping("/{id}/statistics")
    @Operation(summary="Thống kê phòng")
    public Object getAdminRoomsIdStatistics(@PathVariable long id, @RequestParam(required=false) LocalDate fromDate, @RequestParam(required=false) LocalDate toDate){
        return service.roomStats(id,new ReportFilter(fromDate,toDate,null,id,null,null));
    }
}
