package com.homestay.controller.admin;

import com.homestay.dto.request.ReportFilter;
import com.homestay.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/reports")
@Tag(name="Admin Report")
public class ReportController {
    private final ReportService service;
    public ReportController(ReportService service){this.service=service;}
    @GetMapping("/revenue")
    @Operation(summary="Báo cáo Doanh thu")
    public Object getAdminReportsRevenue(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.report("revenue",filter);
    }

    @GetMapping("/bookings")
    @Operation(summary="Báo cáo Đơn đặt phòng")
    public Object getAdminReportsBookings(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.report("bookings",filter);
    }

    @GetMapping("/occupancy")
    @Operation(summary="Báo cáo Công suất")
    public Object getAdminReportsOccupancy(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.report("occupancy",filter);
    }

    @GetMapping("/customers")
    @Operation(summary="Báo cáo Khách hàng")
    public Object getAdminReportsCustomers(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.report("customers",filter);
    }

    @GetMapping("/properties")
    @Operation(summary="Báo cáo Cơ sở")
    public Object getAdminReportsProperties(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.report("properties",filter);
    }

    @GetMapping("/rooms")
    @Operation(summary="Báo cáo Phòng")
    public Object getAdminReportsRooms(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.report("rooms",filter);
    }

    @GetMapping("/payments")
    @Operation(summary="Báo cáo Thanh toán")
    public Object getAdminReportsPayments(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.report("payments",filter);
    }

    @GetMapping("/promotions")
    @Operation(summary="Báo cáo Khuyến mãi")
    public Object getAdminReportsPromotions(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.report("promotions",filter);
    }

    @GetMapping("/revenue/export")
    @Operation(summary="Xuất CSV Doanh thu")
    public org.springframework.http.ResponseEntity<byte[]> getAdminReportsRevenueExport(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.export("revenue",filter);
    }

    @GetMapping("/bookings/export")
    @Operation(summary="Xuất CSV Đơn đặt phòng")
    public org.springframework.http.ResponseEntity<byte[]> getAdminReportsBookingsExport(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.export("bookings",filter);
    }

    @GetMapping("/payments/export")
    @Operation(summary="Xuất CSV Thanh toán")
    public org.springframework.http.ResponseEntity<byte[]> getAdminReportsPaymentsExport(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.export("payments",filter);
    }
}
