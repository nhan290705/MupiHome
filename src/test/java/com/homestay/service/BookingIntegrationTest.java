package com.homestay.service;

import com.homestay.dto.request.Block;
import com.homestay.dto.request.Reservation;
import com.homestay.enums.RentalType;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named="MUPI_TEST_URL",matches="jdbc:postgresql://(localhost|127[.]0[.]0[.]1):[0-9]+/mupi_integration")
@ActiveProfiles("dev")
@SpringBootTest(properties={"spring.datasource.url=${MUPI_TEST_URL}","spring.datasource.username=${DB_USERNAME}",
 "spring.datasource.password=${DB_PASSWORD}","spring.config.import=optional:classpath:no-local-config.properties"})
class BookingIntegrationTest {
    @Autowired BookingService service;
    @Autowired CalendarService calendar;
    @Autowired JdbcTemplate db;

    @Test void sameRoomHasOneWinner() throws Exception { concurrent(false); }
    @Test void adminBlockCompetesWithCustomer() throws Exception { concurrent(true); }

    void concurrent(boolean admin) throws Exception {
        assertEquals("mupi_integration",db.queryForObject("select current_database()",String.class));
        var start=OffsetDateTime.now(ZoneOffset.ofHours(7)).plusDays(1000+ThreadLocalRandom.current().nextInt(30000)).withNano(0);
        var end=start.plusHours(3);
        int n=admin?2:10;
        var barrier=new CyclicBarrier(n);
        var pool=Executors.newFixedThreadPool(n);
        try{
            var results=new ArrayList<Future<Integer>>();
            for(int i=0;i<n;i++){
                boolean block=admin&&i==0;
                long user=block?db.queryForObject("select id from users where username='admin' and role='ADMIN'",Long.class):
                  db.queryForObject("insert into users(email,role,status,created_at,updated_at) values(?,'CUSTOMER','ACTIVE',now(),now()) returning id",Long.class,UUID.randomUUID()+"@example.test");
                results.add(pool.submit(()->{
                    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user,null,List.of()));
                    try{
                        barrier.await(15,TimeUnit.SECONDS);
                        if(block)calendar.block(null,new Block(8,start,end,"MAINTENANCE","integration"));
                        else service.create(new Reservation(8,RentalType.THREE_HOURS,start,end,2,"Test","0900000000","guest@example.test",null,null),null);
                        return 201;
                    }catch(ResponseStatusException ex){return ex.getStatusCode().value();}
                    finally{SecurityContextHolder.clearContext();}
                }));
            }
            var codes=new ArrayList<Integer>();
            for(var result:results)codes.add(result.get(40,TimeUnit.SECONDS));
            assertEquals(1,Collections.frequency(codes,201));
            assertEquals(n-1,Collections.frequency(codes,409));
            assertEquals(1,db.queryForObject("select count(*) from room_schedule where room_id=8 and period && tstzrange(?,?,'[)')",Integer.class,start,end));
        }finally{pool.shutdownNow();}
    }
}
