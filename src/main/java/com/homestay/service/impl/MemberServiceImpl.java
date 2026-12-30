package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.request.Feedback;
import com.homestay.dto.request.Location;
import com.homestay.dto.request.Profile;
import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.homestay.util.ServiceSupport.*;

import org.springframework.web.multipart.MultipartFile;
@Service
@Transactional
public class MemberServiceImpl implements MemberService {
    private final AuditLogRepository auditLogRepository;
    private final BookingRepository bookingRepository;
    private final FavoriteRepository favoriteRepository;
    private final NotificationRepository notificationRepository;
    private final ReviewRepository reviewRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    final MediaService media;

    public MemberServiceImpl(AuditLogRepository auditLogRepository,
            BookingRepository bookingRepository,
            FavoriteRepository favoriteRepository,
            NotificationRepository notificationRepository,
            ReviewRepository reviewRepository,
            RoomRepository roomRepository,
            UserRepository userRepository,
            MediaService media){
        this.auditLogRepository = auditLogRepository;
        this.bookingRepository = bookingRepository;
        this.favoriteRepository = favoriteRepository;
        this.notificationRepository = notificationRepository;
        this.reviewRepository = reviewRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.media=media;
    }

    @Override
    public Object profile(long user,boolean admin){
        return userRepository.profile(admin, user);
    }

    @Override
    public Object update(long user,Profile body,boolean admin){
        profile(user,admin);
        userRepository.updateProfile(body.fullName(), body.phone(), user);
        if(admin)auditLogRepository.audit("UPDATE", "users", user, List.of("fullName","phone"));
        return profile(user,admin);
    }

    @Override
    public Object avatar(MultipartFile file){
        userRepository.updateAvatar(file==null?null:media.upload(file).get("imageUrl"), me());
        return profile(me(),false);
    }

    @Override
    public Object location(Location body){
        userRepository.updateLocation(body.latitude(), body.longitude(), me());
        return profile(me(),false);
    }

    @Override
    public Object lock(long user,boolean lock){
        profile(user,true);
        String status=lock?"BLOCKED":"ACTIVE";
        userRepository.setStatus(status, user);
        auditLogRepository.audit(status, "users", user, status);return profile(user,true);
    }

    @Override
    public Object customers(int page,int n,String keyword,String status){
        return userRepository.customers(page, n, keyword, status);
    }

    @Override
    public Object history(long user,String type,int page,int n){
        if(type.equals("statistics"))return userRepository.statistics(user);

        return page(userRepository.history(type, user, size(n), offset(page,n)),page,n,userRepository.countHistory(type, user));
    }

    @Override
    public Object favorite(long room,String action){
        if(action.equals("POST")){
            roomRepository.requireVisible(room);
            favoriteRepository.add(me(), room);
        }
        if(action.equals("DELETE"))favoriteRepository.remove(me(), room);
        return Map.of("favorite",favoriteRepository.count(me(), room)>0);
    }

    @Override
    public Object notify(Long key,boolean remove){
        if(key!=null&&notificationRepository.update(remove, key, me())==0)throw missing();
        if(key==null&&remove)notificationRepository.markAllRead(me());
        return Map.of("unread",notificationRepository.unread(me()));
    }

    @Override
    public Object reviews(long key,boolean room){
        return reviewRepository.byLocation(room, key);
    }

    @Override
    public Object review(Long key,Feedback body){
        if(body==null){
            if(reviewRepository.remove(key, me())<1)throw missing();
            return Map.of("deleted",key);
        }
        var b=bookingRepository.statusForCustomer(body.bookingId(), me());
        if(!"CHECKED_OUT".equals(b.get("status")))throw conflict("Chưa hoàn thành lưu trú");
        if(key==null)return reviewRepository.create(body.bookingId(), body.rating(), body.comment());
        return reviewRepository.update(body.rating(), body.comment(), key, body.bookingId());
    }
}
