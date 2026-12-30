package com.homestay.controller.admin;

import com.homestay.dto.request.ReportFilter;
import com.homestay.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin/dashboard")
@Tag(name="Admin Dashboard")
public class DashboardController {
    private final ReportService service;
    public DashboardController(ReportService service){this.service=service;}
    @GetMapping("/overview")
    @Operation(summary="Tổng quan")
    public Object getAdminDashboardOverview(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.overview(filter);
    }

    @GetMapping("/revenue")
    @Operation(summary="Doanh thu")
    public Object getAdminDashboardRevenue(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("revenue",filter);
    }

    @GetMapping("/bookings")
    @Operation(summary="Đơn đặt phòng")
    public Object getAdminDashboardBookings(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("bookings",filter);
    }

    @GetMapping("/occupancy")
    @Operation(summary="Công suất")
    public Object getAdminDashboardOccupancy(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("occupancy",filter);
    }

    @GetMapping("/room-status")
    @Operation(summary="Trạng thái phòng")
    public Object getAdminDashboardRoomStatus(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("room-status",filter);
    }

    @GetMapping("/payment-status")
    @Operation(summary="Trạng thái thanh toán")
    public Object getAdminDashboardPaymentStatus(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("payment-status",filter);
    }

    @GetMapping("/customer-statistics")
    @Operation(summary="Số khách")
    public Object getAdminDashboardCustomerStatistics(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("customer-statistics",filter);
    }

    @GetMapping("/recent-bookings")
    @Operation(summary="Đơn gần đây")
    public Object getAdminDashboardRecentBookings(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("recent-bookings",filter);
    }

    @GetMapping("/recent-payments")
    @Operation(summary="Thanh toán gần đây")
    public Object getAdminDashboardRecentPayments(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("recent-payments",filter);
    }

    @GetMapping("/today-check-ins")
    @Operation(summary="Nhận phòng hôm nay")
    public Object getAdminDashboardTodayCheckIns(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("today-check-ins",filter);
    }

    @GetMapping("/today-check-outs")
    @Operation(summary="Trả phòng hôm nay")
    public Object getAdminDashboardTodayCheckOuts(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("today-check-outs",filter);
    }

    @GetMapping("/top-rooms")
    @Operation(summary="Phòng được đặt nhiều")
    public Object getAdminDashboardTopRooms(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("top-rooms",filter);
    }

    @GetMapping("/top-properties")
    @Operation(summary="Cơ sở doanh thu cao")
    public Object getAdminDashboardTopProperties(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("top-properties",filter);
    }

    @GetMapping("/rental-types")
    @Operation(summary="Loại hình thuê")
    public Object getAdminDashboardRentalTypes(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("rental-types",filter);
    }

    @GetMapping("/cancellation-rate")
    @Operation(summary="Tỷ lệ hủy")
    public Object getAdminDashboardCancellationRate(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("cancellation-rate",filter);
    }

    @GetMapping("/expiring-holds")
    @Operation(summary="Đơn sắp hết hạn")
    public Object getAdminDashboardExpiringHolds(@Valid @org.springdoc.core.annotations.ParameterObject @ModelAttribute ReportFilter filter){
        return service.rows("expiring-holds",filter);
    }
}
