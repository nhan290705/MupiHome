package com.homestay.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@io.swagger.v3.oas.annotations.tags.Tag(name="Authentication")
class Accounts {
    private final JdbcClient db;
    private final PasswordEncoder encoder;
    private final Recovery recovery;
    private final boolean googleEnabled;
    private final String dummy;

    Accounts(JdbcClient db, PasswordEncoder encoder, Recovery recovery,
             ObjectProvider<ClientRegistrationRepository> registrations) {
        this.db=db;
        this.encoder=encoder;
        this.recovery=recovery;
        this.googleEnabled=registrations.getIfAvailable()!=null;
        this.dummy=encoder.encode(UUID.randomUUID().toString());
    }

    record Login(@Size(max=254) String email, @Size(max=64) String username, @NotBlank @Size(max=128) String password) {}
    record Signup(@Pattern(regexp="[a-zA-Z0-9_.-]{3,64}") String username, @NotBlank @Size(max=100) String fullName, @NotBlank @Email @Size(max=254) String email,
                  @NotBlank @Size(min=8,max=72) String password, String confirmPassword) {}
    record EmailInput(@NotBlank @Email @Size(max=254) String email) {}
    record Reset(@NotBlank @Email @Size(max=254) String email, @NotBlank @Pattern(regexp="[0-9]{6}") String otp,
                 @NotBlank @Size(min=8,max=72) String password, String confirmPassword) {}
    @io.swagger.v3.oas.annotations.media.Schema(name="AccountProfile")
    record Profile(long id, String fullName, String email, String username, String role) {}
    record Account(long id, String fullName, String email, String username, String role, String status,
                   String passwordHash, long authVersion) {}
    private static final String SELECT = "SELECT id,full_name,email,username,role,status,password_hash,auth_version FROM users WHERE ";
    private Optional<Account> lookup(String email) {
        return db.sql(SELECT+"lower(trim(email))=lower(?)").param(email).query(Account.class).optional();
    }
    private static ResponseStatusException invalid() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED); }
    private void validate(String password, String confirm) {
        if (!password.equals(confirm) || password.getBytes(StandardCharsets.UTF_8).length>72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
    private Profile enter(Account a, HttpServletRequest req) {
        if (!"ACTIVE".equals(a.status())) throw invalid();
        if(req.getSession(false)!=null) req.getSession().invalidate();
        var s=req.getSession(true);
        s.setAttribute("accountId",a.id());
        s.setAttribute("version",a.authVersion());
        return new Profile(a.id(),a.fullName(),a.email(),a.username(),a.role());
    }

    @GetMapping("/session")
    Map<String,Object> session(@io.swagger.v3.oas.annotations.Parameter(hidden=true) CsrfToken token, HttpServletRequest request) {
        return Map.of("csrf",token.getToken(),"google",googleEnabled,"signedIn",request.getSession().getAttribute("accountId")!=null);
    }

    @GetMapping("/me")
    Profile me(HttpServletRequest req) {
        var s=req.getSession(false);
        if(s==null || s.getAttribute("accountId")==null) throw invalid();
        Account a=db.sql(SELECT+"id=? AND auth_version=? AND status='ACTIVE'")
                .param(s.getAttribute("accountId")).param(s.getAttribute("version"))
                .query(Account.class).optional().orElseThrow(Accounts::invalid);
        return new Profile(a.id(),a.fullName(),a.email(),a.username(),a.role());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    Profile register(@Valid @RequestBody Signup input,HttpServletRequest req) {
        recovery.limit("signup:"+req.getRemoteAddr(),10);
        validate(input.password(),input.confirmPassword());
        try {
            db.sql("""
                    INSERT INTO users(username,full_name,email,password_hash,role,status,created_at,updated_at)
                    VALUES(?,?,lower(?),?,'CUSTOMER','ACTIVE',now(),now())
                    """).param(input.username()).params(input.fullName().strip(),input.email(),encoder.encode(input.password())).update();
        } catch(DuplicateKeyException e) { throw new ResponseStatusException(HttpStatus.CONFLICT); }
        return enter(lookup(input.email()).orElseThrow(),req);
    }

    @PostMapping("/login")
    Profile login(@Valid @RequestBody Login input,HttpServletRequest req) {
        recovery.limit("login:"+req.getRemoteAddr(),30);
        String key=input.username()!=null?input.username():input.email();
        if(key==null||key.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        key=key.strip().toLowerCase(Locale.ROOT);
        recovery.limit("identity:"+key,10);
        Account a=key.contains("@")?lookup(key).orElse(null):db.sql(SELECT+"lower(username)=?")
                .param(key).query(Account.class).optional().orElse(null);
        String hash=a==null || a.passwordHash()==null ? dummy : a.passwordHash();
        if(input.password().getBytes(StandardCharsets.UTF_8).length>72 || !encoder.matches(input.password(),hash) || a==null) throw invalid();
        return enter(a,req);
    }

    record Verify(@NotBlank @Email String email,@NotBlank @Pattern(regexp="[0-9]{6}") String otp){}
    record Change(@NotBlank @Size(max=72) String currentPassword,@NotBlank @Size(min=8,max=72) String newPassword,@NotBlank String confirmPassword){}

    @PostMapping("/verify-otp")
    Map<String,Boolean> verify(@Valid @RequestBody Verify v,HttpServletRequest req){
        recovery.limit("verify:"+req.getRemoteAddr(),20);
        recovery.verify(v.email().toLowerCase(Locale.ROOT),v.otp());
        return Map.of("verified",true);
    }

    @PutMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void change(@Valid @RequestBody Change input,HttpServletRequest req){
        var p=me(req);
        recovery.limit("change:"+p.id(),8);
        validate(input.newPassword(),input.confirmPassword());
        var a=lookup(p.email()).orElseThrow(Accounts::invalid);
        if(a.passwordHash()==null || !encoder.matches(input.currentPassword(),a.passwordHash()))throw invalid();
        if(db.sql("update users set password_hash=?,auth_version=auth_version+1,updated_at=now() where id=? and auth_version=?")
                .params(encoder.encode(input.newPassword()),a.id(),a.authVersion()).update()!=1)throw invalid();
        req.getSession().invalidate();
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(HttpServletRequest request){
        if(request.getSession(false)!=null)request.getSession().invalidate();
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    void google(OidcUser user,HttpServletRequest req) {
        if(!Boolean.TRUE.equals(user.getEmailVerified()) || user.getEmail()==null) throw invalid();
        db.sql("""
                INSERT INTO users(full_name,email,google_subject,role,status,created_at,updated_at)
                VALUES(?,lower(?),?,'CUSTOMER','ACTIVE',now(),now()) ON CONFLICT DO NOTHING
                """).params(Objects.requireNonNullElse(user.getFullName(),user.getEmail()),user.getEmail(),user.getSubject()).update();
        Account a=db.sql(SELECT+"google_subject=? AND lower(email)=lower(?)")
                .params(user.getSubject(),user.getEmail()).query(Account.class).optional().orElseThrow(Accounts::invalid);
        enter(a,req);
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void forgot(@Valid @RequestBody EmailInput input,HttpServletRequest req) {
        String email=input.email().toLowerCase(Locale.ROOT);
        recovery.request(email,req.getRemoteAddr(),lookup(email).filter(a -> "ACTIVE".equals(a.status())).orElse(null));
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reset(@Valid @RequestBody Reset input,HttpServletRequest req) {
        validate(input.password(),input.confirmPassword());
        String email=input.email().toLowerCase(Locale.ROOT);
        recovery.limit("reset:"+req.getRemoteAddr(),20);
        long id=recovery.consume(email,input.otp());
        if(db.sql("""
                UPDATE users SET password_hash=?,auth_version=auth_version+1,updated_at=now()
                WHERE id=? AND lower(trim(email))=? AND status='ACTIVE'
                """).params(encoder.encode(input.password()),id,email).update()!=1) throw invalid();
        if(req.getSession(false)!=null) req.getSession().invalidate();
    }
}

