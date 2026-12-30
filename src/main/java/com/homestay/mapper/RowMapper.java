package com.homestay.mapper;

import com.homestay.util.ServiceSupport;
import java.util.*;
import java.sql.*;
import tools.jackson.databind.ObjectMapper;
import org.springframework.jdbc.support.JdbcUtils;

/** Convert PostgreSQL values into camelCase projections, never JPA entities. */
public record RowMapper(ObjectMapper json) implements org.springframework.jdbc.core.RowMapper<Map<String,Object>> {
    @Override public Map<String,Object> mapRow(ResultSet rs,int row) throws SQLException {
        var m=new LinkedHashMap<String,Object>();
        for(int i=1;i<=rs.getMetaData().getColumnCount();i++){
            String name=rs.getMetaData().getColumnLabel(i);
            Object value=rs.getObject(i);
            if(value instanceof java.sql.Date day)value=day.toLocalDate();
            if(value instanceof java.sql.Time time)value=time.toLocalTime();
            if(value instanceof java.sql.Timestamp ts)value=ts.toInstant().atZone(ServiceSupport.VN).toOffsetDateTime();
            if(value instanceof java.sql.Array arr){try{value=arr.getArray();}finally{arr.free();}}
            if(value!=null && rs.getMetaData().getColumnTypeName(i).equals("jsonb"))value=json.readTree(value.toString());
            m.put(JdbcUtils.convertUnderscoreNameToPropertyName(name),value);
        }
        return m;
    }
}
