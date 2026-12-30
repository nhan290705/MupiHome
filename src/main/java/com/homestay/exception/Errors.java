package com.homestay.exception;

import com.homestay.dto.response.Result;
import java.util.*;
import java.time.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static com.homestay.util.ServiceSupport.*;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.http.*;
import org.springframework.http.server.*;
import org.springframework.core.MethodParameter;
import org.springframework.http.converter.HttpMessageConverter;

@RestControllerAdvice(basePackages="com.homestay")
public class Errors implements ResponseBodyAdvice<Object>{

    public boolean supports(MethodParameter m,Class<? extends HttpMessageConverter<?>> c){
        Class<?> controller = m.getContainingClass();
        // Catalog endpoints retain their original unwrapped response format.
        return (controller.getPackageName().equals("com.homestay.controller.admin")
                || controller.getPackageName().equals("com.homestay.controller.customer"))
                && controller != com.homestay.controller.customer.CatalogController.class;
    }
    public Object beforeBodyWrite(Object body,MethodParameter m,MediaType type,Class<? extends HttpMessageConverter<?>> c,ServerHttpRequest q,ServerHttpResponse r){
        if(body==null||body instanceof Result||body instanceof byte[]||body instanceof org.springframework.core.io.Resource)return body;
        return new Result(true,"Thành công",body,null,OffsetDateTime.now(VN));
    }
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Result> status(ResponseStatusException ex){
        int code=ex.getStatusCode().value();
        String msg=Objects.requireNonNullElse(ex.getReason(),HttpStatus.valueOf(code).getReasonPhrase());
        return ResponseEntity.status(code).body(new Result(false,msg,null,msg.equals(OVERLAP)?"ROOM_ALREADY_BOOKED":HttpStatus.valueOf(code).name(),OffsetDateTime.now(VN)));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Result> integrity(DataIntegrityViolationException e){
        if(e.getMostSpecificCause() instanceof java.sql.SQLException cause && Set.of("23514","22003","23502").contains(cause.getSQLState()))
            return status(bad("Dữ liệu không thỏa điều kiện"));
        return status(conflict(e.getMostSpecificCause() instanceof java.sql.SQLException sql && "23P01".equals(sql.getSQLState())?OVERLAP:"Trùng hoặc xung đột dữ liệu"));
    }
    @ExceptionHandler(org.springframework.dao.ConcurrencyFailureException.class)
    ResponseEntity<Result> contention(Exception ex){return status(conflict("Dữ liệu đang được cập nhật, vui lòng thử lại"));}
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    ResponseEntity<Result> large(Exception ex){return status(bad("Tệp vượt giới hạn kích thước"));}
    @ExceptionHandler({org.springframework.web.bind.MissingServletRequestParameterException.class,
       org.springframework.web.bind.MissingRequestHeaderException.class,org.springframework.web.multipart.support.MissingServletRequestPartException.class,
       MethodArgumentNotValidException.class,IllegalArgumentException.class,java.time.DateTimeException.class,
       org.springframework.http.converter.HttpMessageNotReadableException.class,org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    ResponseEntity<Result> invalid(Exception ex){return status(bad("Dữ liệu không hợp lệ"));}
}
