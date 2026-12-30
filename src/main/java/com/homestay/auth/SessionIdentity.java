package com.homestay.auth;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

final class SessionIdentity extends OncePerRequestFilter {
    private final JdbcClient db;
    SessionIdentity(JdbcClient db){this.db=db;}
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
        throws ServletException,IOException {
        HttpSession session=req.getSession(false);
        if(session!=null && session.getAttribute("accountId") instanceof Long id){
            var role=db.sql("select role from users where id=? and status='ACTIVE' and auth_version=?")
                .params(id,session.getAttribute("version")).query(String.class).optional();
            if(role.isEmpty())session.invalidate();
            else {
                var ctx=SecurityContextHolder.createEmptyContext();
                ctx.setAuthentication(new UsernamePasswordAuthenticationToken(id,null,
                        List.of(new SimpleGrantedAuthority("ROLE_"+role.get()))));
                SecurityContextHolder.setContext(ctx);
            }
        }
        chain.doFilter(req,res);
    }
}