package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;
import static com.homestay.util.ServiceSupport.*;

@Repository
public class AuditLogRepository extends ManagedRepository {
    public AuditLogRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "audit_logs");
    }

    public void audit(String action,String table,long key,Object details){
        run("insert into audit_logs(actor,action,resource,resource_id,details) values(?,?,?,?,?::jsonb)",me(),action,table,key,json.writeValueAsString(details));
    }

}
