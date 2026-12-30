package com.homestay.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.*;
import java.util.*;
import java.time.*;

@Configuration(proxyBeanMethods=false)
@OpenAPIDefinition(info=@Info(title="MupiHome API",version="1.0",
 description="Gọi GET /api/auth/session rồi dán giá trị csrf vào Authorize. Sau đăng nhập hoặc đăng ký hãy lấy lại csrf. Trình duyệt giữ cookie JSESSIONID."))
public class OpenApiConfig {
    private static String access(String path,boolean read){
        if(path.startsWith("/api/admin/"))return "ADMIN";
        if(path.startsWith("/api/dev/"))return "Chủ giao dịch, chỉ dev/test";
        if(path.startsWith("/api/auth/")&&!path.endsWith("/me")&&!path.endsWith("change-password")&&!path.endsWith("logout"))return "Công khai";
        if(read&&path.matches("/api/(rooms|properties|home|pricing|promotions|branches|amenities|availability|reviews/rooms|reviews/properties)(/.*)?"))return "Công khai";
        if(path.endsWith("availability/check")||path.endsWith("pricing/calculate"))return "Công khai, đăng nhập nếu dùng mã";
        return "CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại";
    }
    private static final Map<String,String> AUTH=Map.of("session","Lấy mã CSRF và trạng thái phiên","login","Đăng nhập bằng username hoặc email",
        "register","Đăng ký khách hàng","logout","Đăng xuất","me","Thông tin đăng nhập","forgot","Gửi OTP",
        "verify","Xác minh OTP","reset","Đặt lại mật khẩu","change","Đổi mật khẩu");
    @Bean OpenApiCustomizer operations(){
        return api->{
            api.getComponents().addSecuritySchemes("CSRF",new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER).name("X-CSRF-TOKEN").description("Giá trị csrf từ GET /api/auth/session"));
            api.getComponents().addSecuritySchemes("Session",new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.COOKIE).name("JSESSIONID").description("Trình duyệt tự giữ sau khi đăng nhập"));
            var examples=requestExamples();
            api.getPaths().forEach((path,item)->item.readOperationsMap().forEach((method,op)->{
                boolean read=method==PathItem.HttpMethod.GET;
                var role=access(path,read);
                if(op.getSummary()==null)op.setSummary(AUTH.getOrDefault(op.getOperationId(),"Xác minh OTP"));
                op.setDescription(op.getSummary()+". Quyền truy cập — "+role+". "+(read?"":"Cần CSRF của phiên hiện tại. ")+
                  (path.contains("bookings")?"Khoảng thuê tính từ lúc nhận đến trước lúc trả. Đơn mới giữ tối đa 10 phút theo cấu hình mặc định.":""));
                var security=new SecurityRequirement();
                if(!read)security.addList("CSRF");
                if(!role.startsWith("Công khai"))security.addList("Session");
                if(!security.isEmpty())op.addSecurityItem(security);
                if(op.getParameters()!=null)op.getParameters().forEach(p->{
                    if(p.getIn().equals("path"))p.setExample(switch(p.getName()){
                        case "slug"->path.contains("properties")?"cs6-kim-nguu":"room-8";
                        case "roomId"->"8";case "entityType"->"ROOM";case "bookingCode"->"MUPI-...";default->"1";});
                    if(p.getName().equals("Idempotency-Key"))p.setExample("checkout-001");
                    if(p.getName().equals("sort"))p.setDescription("price,asc / price,desc / rating / distance / name / newest / id");
                });
                if(op.getRequestBody()!=null)op.getRequestBody().getContent().forEach((type,media)->{
                    String ref=media.getSchema().get$ref();
                    if(ref!=null){
                        var key=ref.substring(ref.lastIndexOf('/')+1);
                        var body=examples.get(key);
                        if(path.contains("extra-hour-fees"))body=examples.get("ExtraFee");
                        media.setExample(body);
                    }
                });
                var responses=op.getResponses();
                responses.forEach((code,res)->{
                    if(!code.startsWith("2")||res.getContent()==null)return;
                    if(path.endsWith("/export")){
                        res.setContent(new Content().addMediaType("text/csv",new MediaType().schema(new StringSchema()).example("period,bookings")));
                    }else{
                        MediaType media=res.getContent().values().iterator().next();
                        media.setExample(response(path,read));
                        res.setContent(new Content().addMediaType("application/json",media));
                    }
                });
                Map.of("400","Dữ liệu không hợp lệ","401","Phiên không hợp lệ","403","Thiếu quyền hoặc sai CSRF",
                    "404","Không tìm thấy","409","Dữ liệu xung đột","429","Quá nhiều yêu cầu","500","Lỗi hệ thống").forEach((code,msg)->
                    responses.putIfAbsent(code,new ApiResponse().description(msg).content(new Content().addMediaType("application/json",
                    new MediaType().example(Map.of("success",false,"message",msg,"errorCode",org.springframework.http.HttpStatus.valueOf(Integer.parseInt(code)).name()))))));
            }));
        };
    }
    private Object response(String path,boolean read){
        if(path.endsWith("/session"))return Map.of("csrf","...","signedIn",false,"google",false);
        if(path.startsWith("/api/auth/"))return path.endsWith("verify-otp")?Map.of("verified",true):Map.of("id",1,"role","CUSTOMER","username","user","fullName","User","email","user@mupihome.test");
        var row=Map.of("id",8,"slug","room-8","name","NNKT02");
        if(path.matches("/api/(rooms|properties|amenities|branches)"))return List.of(row);
        if(path.matches("/api/(rooms|properties)/\\{slug\\}"))return Map.of(path.contains("rooms")?"room":"property",row,"images",List.of(),"amenities",List.of());
        Object result=Map.of("id",1);
        if(path.contains("availability/check"))result=Map.of("available",true,"roomId",8,"message","Phòng còn trống");
        else if(path.endsWith("calculate")||path.endsWith("validate")||path.endsWith("validate-promotion"))result=Map.of("basePrice",349000,"totalAmount",349000,"currency","VND","discountAmount",0,"holidaySurcharge",0,"extraHourFee",0);
        else if(path.contains("/bookings"))result=Map.of("id",1,"bookingCode","MUPI-...","status","PENDING_PAYMENT","totalAmount",349000);
        else if(path.contains("/payments"))result=Map.of("id",1,"status","PAID","amount",349000);
        else if(path.contains("/dashboard/"))result=List.of(Map.of("period","2030-01-01","collected",349000,"refunded",0));
        else if(path.contains("/reports/"))result=Map.of("series",List.of(),"summary",Map.of(),"previous",Map.of(),"growthPercent",Map.of());
        if(read&&path.matches(".*/(search|bookings|payments|notifications|customers|audit-logs|media|favorites|room-blocks|refunds|admin/rooms|admin/properties)"))
          result=Map.of("content",List.of(result),"page",0,"size",20,"totalElements",1,"totalPages",1);
        return Map.of("success",true,"message","Thành công","data",result,"timestamp","2030-01-01T09:00:00+07:00");
    }
    private Map<String,Object> requestExamples(){
        var result=new HashMap<String,Object>();
        var start=LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).plusDays(7);
        var end=start.plusDays(1);
        String in=start+"T09:00:00+07:00",out=start+"T12:00:00+07:00",email="guest@example.com",password="Example123!";
        var dates=Map.of("checkIn",in,"checkOut",out);
        var stay=new HashMap<String,Object>(dates);stay.putAll(Map.of("roomId",8,"guests",2,"rentalType","THREE_HOURS"));
        result.put("Stay",stay);result.put("Dates",dates);
        var booking=new HashMap<>(stay);booking.putAll(Map.of("customerName","Nguyễn An","phone","0900000000","email",email));
        result.put("Reservation",booking);
        result.put("Login",Map.of("username","user","password","123456"));
        result.put("Signup",Map.of("username","guest01","email",email,"fullName","Nguyễn An","password",password,"confirmPassword",password));
        result.put("EmailInput",Map.of("email",email));
        result.put("Verify",Map.of("email",email,"otp","000000"));
        result.put("Reset",Map.of("email",email,"otp","000000","password",password,"confirmPassword",password));
        result.put("Change",Map.of("currentPassword","...","newPassword",password,"confirmPassword",password));
        result.put("Profile",Map.of("fullName","Nguyễn An","phone","0900000000"));
        result.put("Location",Map.of("consent",true,"latitude",21.03,"longitude",105.85));
        result.put("Pay",Map.of("bookingId",1));result.put("Refund",Map.of("amount",10000,"reason","Điều chỉnh"));
        result.put("Feedback",Map.of("bookingId",1,"rating",5,"comment","Phòng sạch"));
        result.put("Note",Map.of("reason","Thay đổi kế hoạch"));result.put("Transfer",Map.of("roomId",61));
        result.put("Extend",Map.of("checkOut",start+"T13:00:00+07:00"));
        result.put("Flag",Map.of("value",true));result.put("Status",Map.of("status","ACTIVE"));
        result.put("Image",Map.of("mediaId",1));result.put("Ids",Map.of("ids",List.of(1,2)));
        result.put("Block",Map.of("roomId",8,"startAt",in,"endAt",out,"kind","MAINTENANCE","reason","Sửa cửa"));
        result.put("Blocks",Map.of("blocks",List.of(result.get("Block"))));
        result.put("PriceForm",Map.of("roomId",8,"name","Cuối tuần","startDate",start.toString(),"endDate",end.toString(),"priceDaily",810000,"daysOfWeek",List.of(6,7)));
        result.put("Prices",Map.of("prices",List.of(result.get("PriceForm"))));
        result.put("ExtraFee",Map.of("roomId",8,"name","Thêm giờ","startDate",start.toString(),"endDate",end.toString(),"priceExtraHour",100000));
        result.put("FeeForm",Map.of("name","Lễ","startDate",start.toString(),"endDate",end.toString(),"chargeUnit","PER_DAY","amount",50000,"chargeType","FIXED","rentalType","ALL"));
        result.put("PromoForm",Map.of("code","MUPI10","startsAt",start.minusDays(8)+"T00:00:00+07:00","endsAt",out,"discountType","PERCENT","discountValue",10));
        result.put("PropertyForm",Map.of("branchId",1,"name","Cơ sở mới","slug","co-so-moi","dailyCheckIn","14:00","dailyCheckOut","11:00"));
        result.put("RoomForm",Map.of("propertyId",1,"name","Studio","roomCode","ST01","slug","studio-01","maxGuests",2,"priceDaily",800000,"price3Hours",349000));
        result.put("AmenityForm",Map.of("name","Máy pha cà phê"));
        result.put("TranslationForm",Map.of("entityType","ROOM","entityId",8,"fieldName","name","languageCode","en","translatedValue","Balcony studio"));
        return result;
    }
}