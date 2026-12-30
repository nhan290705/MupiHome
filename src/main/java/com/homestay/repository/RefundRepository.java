package com.homestay.repository;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class RefundRepository extends ManagedRepository {
    public RefundRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "refunds");
    }

    public BigDecimal total(long paymentId) {
        return jdbc.queryForObject("select coalesce(sum(amount),0) from refunds where payment_id=?", BigDecimal.class, paymentId);
    }

    public Map<String, Object> create(Long paymentId, Long actor, BigDecimal amount, String reason) {
        return one("insert into refunds(payment_id,actor,amount,reason) values(?,?,?,?) returning *", paymentId, actor, amount, reason);
    }

    public List<Map<String, Object>> forPayment(Long paymentId) {
        return rows("select * from refunds where payment_id=? order by id", paymentId);
    }
}
