package com.homestay.repository;

import com.homestay.dto.request.ReportFilter;
import com.homestay.dto.response.Page;
import com.homestay.service.AdminService;
import com.homestay.service.BookingService;
import com.homestay.service.MemberService;
import com.homestay.service.PaymentService;
import com.homestay.service.ReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "MUPI_TEST_URL",
        matches = "jdbc:postgresql://(localhost|127[.]0[.]0[.]1):[0-9]+/mupi_integration")
@ActiveProfiles("dev")
@SpringBootTest(properties = {"spring.datasource.url=${MUPI_TEST_URL}", "spring.datasource.username=${DB_USERNAME}",
        "spring.datasource.password=${DB_PASSWORD}", "spring.config.import=optional:classpath:no-local-config.properties"})
@Transactional
class RepositoryIntegrationTest {
    @Autowired List<ManagedRepository> repositories;
    @Autowired AdminService admin;
    @Autowired MemberService members;
    @Autowired BookingService bookings;
    @Autowired PaymentService payments;
    @Autowired ReportService reports;

    @Test
    void adminRoutesOnlyToTheOriginalResources() {
        var expected = Set.of("rooms", "properties", "amenities", "promotions", "room_prices", "surcharges",
                "reviews", "translations", "audit_logs", "refunds", "bookings", "room_blocks");
        assertEquals(expected.size(), repositories.size());
        assertEquals(expected, repositories.stream().map(ManagedRepository::table).collect(Collectors.toSet()));
        for (String name : expected) {
            assertPage(admin.list(name, 0, 3, null, null, null));
        }
        var error = assertThrows(ResponseStatusException.class, () -> admin.get("users", 1));
        assertEquals(400, error.getStatusCode().value());
    }

    @Test
    void listsKeepTheirPageContract() {
        assertPage(members.customers(0, 3, null, "ACTIVE"));
        assertPage(bookings.list(null, 0, 3, null, null, null, null, null));
        assertPage(payments.list(true, null, null, 0, 3));
    }

    @Test
    void reportsLoadWithTheDefaultPeriod() {
        var filter = new ReportFilter(null, null, null, null, null, null);
        assertNotNull(reports.overview(filter));
        assertNotNull(reports.report("revenue", filter));
    }

    private void assertPage(Object value) {
        Page page = assertInstanceOf(Page.class, value);
        assertEquals(0, page.page());
        assertEquals(3, page.size());
        assertTrue(page.content().size() <= 3);
        assertTrue(page.totalElements() >= page.content().size());
    }
}
