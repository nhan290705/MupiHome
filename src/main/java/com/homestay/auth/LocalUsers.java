package com.homestay.auth;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("(local | dev) & !prod & !production")
record LocalUsers(JdbcClient db,PasswordEncoder encoder) implements ApplicationRunner {
    public void run(ApplicationArguments args){
        for(String name:java.util.List.of("admin","user")){
            db.sql("""
                insert into users(username,email,full_name,password_hash,role,status,created_at,updated_at)
                values(?,?,?,?,?,'ACTIVE',now(),now()) on conflict do nothing
                """).params(name,name+"@mupihome.test",name,encoder.encode("123456"),
                name.equals("admin")?"ADMIN":"CUSTOMER").update();
        }
    }
}