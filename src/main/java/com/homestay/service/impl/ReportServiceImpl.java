package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.ReportFilter;
import java.util.*;
import java.math.*;
import java.util.stream.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.homestay.util.ServiceSupport.*;

import org.springframework.http.ResponseEntity;
@Service
@Transactional(readOnly=true)
public class ReportServiceImpl implements ReportService {
    private final ReportRepository reportRepository;
    private final RoomRepository roomRepository;

    public ReportServiceImpl(ReportRepository reportRepository,
            RoomRepository roomRepository){
        this.reportRepository = reportRepository;
        this.roomRepository = roomRepository;
        }

    @Override
    public List<Map<String, Object>> rows(String name, ReportFilter f) {
        return reportRepository.rows(name, f);
    }

    @Override
    public Object report(String name,ReportFilter f){
        var current=reportRepository.summary(f);var previous=reportRepository.summary(f.previous());
        var growth=new LinkedHashMap<String, Object>();
        for(String k:List.of("collected","refunded","revenue","bookings","customers")){
            var before=money(previous,k);
            growth.put(k,before.signum()==0?null:money(current,k).subtract(before).movePointRight(2).divide(before,2,RoundingMode.HALF_UP));
        }
        return Map.of("series",rows(name,f),"summary",current,"previous",previous,"growthPercent",growth,"previousSeries",rows(name,f.previous()));
    }

    @Override
    public Object roomStats(long room,ReportFilter f){
        roomRepository.requireId(room);
        return overview(f);
    }

    @Override
    public Object overview(ReportFilter f){
        var data=reportRepository.summary(f);
        data.putAll(reportRepository.roomStatus(f));
        data.putAll(reportRepository.totals(f));
        for(String period:List.of("day","week","month","year")){
            data.put(period,reportRepository.revenue(f, period).get("revenue"));
        }
        data.put("occupancy",rows("occupancy",f));data.put("topRooms",rows("top-rooms",f));data.put("topProperties",rows("top-properties",f));
        return data;
    }

    @Override
    public ResponseEntity<byte[]> export(String name,ReportFilter f){
        var data=rows(name,f);
        var out=new StringBuilder("\ufeff");
        if(!data.isEmpty())out.append(String.join(",",data.get(0).keySet())).append("\r\n");
        for(var row:data)out.append(row.values().stream().map(x->Objects.toString(x,"")).collect(Collectors.joining(","))).append("\r\n");
        return ResponseEntity.ok().header("Content-Type","text/csv;charset=UTF-8").header("Content-Disposition","attachment; filename="+name+".csv")
          .body(out.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
