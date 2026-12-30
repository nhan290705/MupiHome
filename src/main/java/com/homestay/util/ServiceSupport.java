package com.homestay.util;

import com.homestay.dto.response.Page;
import java.util.*;
import java.math.*;
import java.time.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.core.context.SecurityContextHolder;

public final class ServiceSupport {
    private ServiceSupport() {}

    public static ResponseStatusException bad(String reason){return new ResponseStatusException(HttpStatus.BAD_REQUEST,reason);}
    public static ResponseStatusException missing(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy dữ liệu");}
    public static ResponseStatusException conflict(String reason){return new ResponseStatusException(HttpStatus.CONFLICT,reason);}
    public static long me(){
        var auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth!=null && auth.getPrincipal() instanceof Long id)return id;
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
    public static long id(Map<String,Object> row,String key){return ((Number)row.get(key)).longValue();}
    public static BigDecimal money(Map<String,Object> row,String key){
        return row.get(key)==null?BigDecimal.ZERO:new BigDecimal(row.get(key).toString());
    }
    public static final ZoneId VN=ZoneId.of("Asia/Ho_Chi_Minh");
    public static final String OVERLAP="Phòng vừa được người khác đặt trong khoảng thời gian này. Vui lòng lựa chọn thời gian khác.";
    public static int size(int n){if(n<1||n>100)throw bad("size phải từ 1 đến 100");return n;}
    public static int offset(int page,int count){if(page<0||page>1000000)throw bad("Trang không hợp lệ");return page*size(count);}

    public static Page page(List<?> content,int page,int size,long total){
        return new Page(content,page,size,total,(total+size-1)/size);
    }
}
