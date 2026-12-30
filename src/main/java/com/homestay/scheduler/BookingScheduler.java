package com.homestay.scheduler;

import com.homestay.service.Schedule;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class BookingScheduler {
    private final Schedule schedule;

    public BookingScheduler(Schedule schedule) {
        this.schedule = schedule;
    }

    @Scheduled(fixedDelayString="${mupi.scheduler-ms:30000}")
    public void release() {
        schedule.release();
    }
}
