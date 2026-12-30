package com.homestay.service;

import com.homestay.dto.request.Feedback;
import com.homestay.dto.request.Location;
import com.homestay.dto.request.Profile;
import java.util.*;

import org.springframework.web.multipart.MultipartFile;
public interface MemberService {
    Object profile(long user, boolean admin);

    Object update(long user, Profile body, boolean admin);

    Object avatar(MultipartFile file);

    Object location(Location body);

    Object lock(long user, boolean lock);

    Object customers(int page, int n, String keyword, String status);

    Object history(long user, String type, int page, int n);

    Object favorite(long room, String action);

    Object notify(Long key, boolean remove);

    Object reviews(long key, boolean room);

    Object review(Long key, Feedback body);
}
