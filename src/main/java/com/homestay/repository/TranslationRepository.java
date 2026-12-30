package com.homestay.repository;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

@Repository
public class TranslationRepository extends ManagedRepository {
    public TranslationRepository(JdbcTemplate jdbc, ObjectMapper json) {
        super(jdbc, json, "translations");
    }

    public int delete(Long id) {
        return run("delete from translations where id=?", id);
    }

    public List<Map<String, Object>> forEntity(String type, Long id) {
        return rows("select * from translations where entity_type=? and entity_id=?", type, id);
    }

    public List<Map<String, Object>> forLanguage(String type, String lang, Long[] ids) {
        return rows("select * from translations where entity_type=? and lower(language_code)=? and entity_id=any(?)", type, lang, ids);
    }
}
