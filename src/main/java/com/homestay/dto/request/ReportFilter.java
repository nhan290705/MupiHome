package com.homestay.dto.request;

import java.time.*;
import java.time.temporal.ChronoUnit;
import org.springframework.web.bind.annotation.*;
import static com.homestay.util.ServiceSupport.*;

public record ReportFilter(LocalDate fromDate,LocalDate toDate,Long propertyId,Long roomId,String city,Period groupBy){
    public enum Period{DAY,WEEK,MONTH,YEAR}
    public ReportFilter{
        if(toDate==null)toDate=LocalDate.now(VN);
        if(fromDate==null)fromDate=toDate.withDayOfMonth(1);
        if(fromDate.isAfter(toDate)||ChronoUnit.DAYS.between(fromDate,toDate)>3660)throw bad("Khoảng báo cáo không hợp lệ");
        if(groupBy==null)groupBy=Period.DAY;
    }
    public ReportFilter previous(){
        long days=ChronoUnit.DAYS.between(fromDate,toDate)+1;
        return new ReportFilter(fromDate.minusDays(days),fromDate.minusDays(1),propertyId,roomId,city,groupBy);
    }
}
