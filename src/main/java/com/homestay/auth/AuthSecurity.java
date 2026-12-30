package com.homestay.auth;

import org.springframework.context.annotation.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
class AuthSecurity {
    private static void error(jakarta.servlet.http.HttpServletResponse response,int status,String code,String message) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().printf("""
          {"success":false,"message":"%s","errorCode":"%s","timestamp":"%s"}
          """,message,code,java.time.OffsetDateTime.now());
    }
    @Bean PasswordEncoder passwords() { return new BCryptPasswordEncoder(12); }

    @Bean SecurityFilterChain security(HttpSecurity http, ObjectProvider<ClientRegistrationRepository> providers,
                                      Accounts accounts, org.springframework.jdbc.core.simple.JdbcClient db) throws Exception {
        http.addFilterBefore(new SessionIdentity(db),org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class)
            .exceptionHandling(e->e.authenticationEntryPoint((q,r,x)->error(r,401,"UNAUTHORIZED","Cần đăng nhập"))
                .accessDeniedHandler((q,r,x)->error(r,403,"FORBIDDEN","Không đủ quyền hoặc mã CSRF không hợp lệ")))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/auth/change-password","/api/auth/me").authenticated()
                .requestMatchers("/api/dev/**").hasAnyRole("CUSTOMER","ADMIN")
                .requestMatchers("/", "/home/**", "/auth/**", "/api/auth/**", "/error", "/swagger-ui/**",
                        "/swagger-ui.html", "/v3/api-docs/**", "/oauth2/**", "/login/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/rooms/**","/api/home/**","/api/availability/**",
                        "/api/pricing/**","/api/promotions/**","/api/reviews/rooms/**","/api/reviews/properties/**","/uploads/**",
                        "/api/branches", "/api/amenities", "/api/properties/**").permitAll()
                .requestMatchers("/api/availability/check","/api/pricing/calculate").permitAll()
                .requestMatchers("/api/**").hasAnyRole("ADMIN","CUSTOMER")
                .anyRequest().denyAll())
            .requestCache(c -> c.disable())
            .logout(l->l.disable());
        if (providers.getIfAvailable()!=null) {
            http.oauth2Login(o -> o.failureUrl("/auth/index.html?error=google")
                .successHandler((req,res,a) -> {
                    OidcUser google = (OidcUser)a.getPrincipal();
                    SecurityContextHolder.clearContext();
                    req.getSession().invalidate();
                    try {
                        accounts.google(google, req);
                        res.sendRedirect("/auth/index.html");
                    } catch (RuntimeException ex) {
                        res.sendRedirect("/auth/index.html?error=account");
                    }
                }));
        }
        return http.build();
    }
}
