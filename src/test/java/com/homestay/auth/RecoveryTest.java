package com.homestay.auth;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class RecoveryTest {
    private final AtomicReference<SimpleMailMessage> sent = new AtomicReference<>();
    private final Recovery recovery = new Recovery((JavaMailSender) Proxy.newProxyInstance(
            JavaMailSender.class.getClassLoader(), new Class<?>[]{JavaMailSender.class},
            (proxy, method, args) -> {
                if ("send".equals(method.getName())) sent.set((SimpleMailMessage) args[0]);
                return null;
            }), "sender@example.test", "local-stub");
    private final String email = "guest@example.test";

    private String request() {
        var guest = new Accounts.Account(10, "Guest", email, "guest", "CUSTOMER", "ACTIVE", null, 0);
        recovery.request(email, "127.0.0.1", guest);
        assertArrayEquals(new String[]{email}, sent.get().getTo());
        var match = Pattern.compile("[0-9]{6}").matcher(sent.get().getText());
        assertTrue(match.find());
        return match.group();
    }

    @Test void verifyDoesNotConsumeButResetDoes() {
        String code = request();
        recovery.verify(email, code);
        assertEquals(10, recovery.consume(email, code));
        assertThrows(ResponseStatusException.class, () -> recovery.consume(email, code));
    }

    @Test void tooManyBadAttemptsInvalidateCode() {
        String code = request();
        String wrong = "000000".equals(code) ? "111111" : "000000";
        for (int i = 0; i < 5; i++) {
            assertThrows(ResponseStatusException.class, () -> recovery.verify(email, wrong));
        }
        assertThrows(ResponseStatusException.class, () -> recovery.verify(email, code));
    }

    @Test void resendIsLimited() {
        request();
        var error = assertThrows(ResponseStatusException.class, this::request);
        assertEquals(429, error.getStatusCode().value());
    }
}