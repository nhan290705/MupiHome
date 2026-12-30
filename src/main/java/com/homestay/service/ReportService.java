package com.homestay.service;

import com.homestay.dto.request.ReportFilter;
import java.util.*;

import org.springframework.http.ResponseEntity;
public interface ReportService {
    List<Map<String, Object>> rows(String name, ReportFilter f);

    Object report(String name, ReportFilter f);

    Object roomStats(long room, ReportFilter f);

    Object overview(ReportFilter f);

    ResponseEntity<byte[]> export(String name, ReportFilter f);
}
