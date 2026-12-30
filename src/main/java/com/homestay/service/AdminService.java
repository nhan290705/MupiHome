package com.homestay.service;

import com.homestay.dto.request.Flag;
import com.homestay.dto.request.Ids;
import com.homestay.dto.request.Note;
import com.homestay.dto.request.PriceForm;
import com.homestay.dto.request.Prices;
import java.util.*;

public interface AdminService {
    Object list(String name, int page, int n, String keyword, String filter, Object value);

    Map<String, Object> get(String t, long key);

    Object save(String t, Long key, Record form);

    Object extra(Long key, PriceForm form);

    Object removeExtra(long key);

    Object bulk(Prices body);

    Object deactivate(String t, long key, String status, boolean delete, boolean restore);

    Object feature(long key, Flag body);

    Object duplicate(long key);

    Object links(String type, long key, String action, Long image, Ids ids);

    Object promo(long key, boolean stats);

    Object translations(String type, long key);

    Object moderate(long key, Flag flag, Note body, boolean create);
}
