package com.homestay.repository;

import java.util.*;

final class Where{
    StringBuilder sql=new StringBuilder(" true");
    List<Object> args=new ArrayList<>();
    void add(String condition,Object...values){
        if(Arrays.stream(values).anyMatch(v->v==null||v instanceof String s&&s.isBlank()))return;
        sql.append(" and ").append(condition);Collections.addAll(args,values);
    }
}
