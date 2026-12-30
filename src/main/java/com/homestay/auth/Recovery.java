package com.homestay.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

@Component
class Recovery {
    private final SecureRandom random = new SecureRandom();
    private final JavaMailSender mail;
    private final String from;
    private final boolean configured;
    private record Ticket(long user, String otp, long expiry, int attempts) {}
    private record Window(long end, int count) {}
    private final Map<String,Ticket> codes = new HashMap<>();
    private final Map<String,Window> limits = new HashMap<>();

    Recovery(JavaMailSender mail, @Value("${spring.mail.username}") String from,
             @Value("${spring.mail.password}") String password) {
        this.mail=mail;
        this.from=from;
        configured=!password.isBlank();
    }

    synchronized void limit(String key,int max) {
        long now=Instant.now().getEpochSecond();
        limits.values().removeIf(w -> w.end()<=now);
        codes.values().removeIf(t -> t.expiry()<=now);
        Window w=limits.getOrDefault(key,new Window(now+60,0));
        if(w.count()>=max) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        limits.put(key,new Window(w.end(),w.count()+1));
    }

    void request(String email,String ip,Accounts.Account account) {
        if(!configured) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        limit("mail:"+ip,8);
        limit("send:"+email,1);
        if(account==null) return;
        String code=String.format(Locale.ROOT,"%06d",random.nextInt(1000000));
        var msg=new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(account.email());
        msg.setSubject("MupiHome | Mã đặt lại mật khẩu");
        msg.setText("Mã xác nhận của bạn là "+code+". Mã có hiệu lực trong 5 phút và chỉ dùng một lần. Không chia sẻ mã này. Nếu bạn không yêu cầu, hãy bỏ qua email này.");
        try { mail.send(msg); }
        catch(org.springframework.mail.MailException e) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE); }
        synchronized(this) {
            codes.put(email,new Ticket(account.id(),code,Instant.now().getEpochSecond()+300,5));
        }
    }

    synchronized void verify(String email,String code){
        Ticket ticket=codes.get(email);
        consume(email,code);
        codes.put(email,ticket);
    }

    synchronized long consume(String email,String code) {
        Ticket t=codes.remove(email);
        if(t!=null && t.expiry()>Instant.now().getEpochSecond()) {
            if(t.otp().equals(code)) return t.user();
            if(t.attempts()>1) codes.put(email,new Ticket(t.user(),t.otp(),t.expiry(),t.attempts()-1));
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
}
