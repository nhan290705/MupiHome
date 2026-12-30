package com.homestay.service;

import com.homestay.dto.request.Search;
import java.util.*;

import org.springframework.web.context.request.*;

public interface CatalogQuery {
    List<Map<String, Object>> translate(String type,List<Map<String, Object>> rows);

    Map<String, Object> find(boolean room, String slug);

    List<Map<String, Object>> amenities(String type, long key);

    Object detail(boolean room, String slug, String part);

    Object similar(String slug);

    Object rates(long room, String part);

    Object geo(Search f, boolean nearby);

    Object search(Search f, boolean room, boolean legacy, Long property, boolean featured, boolean available);

    Object home(String key);
}
