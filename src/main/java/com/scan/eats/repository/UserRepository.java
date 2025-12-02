package com.scan.eats.repository;

import com.scan.eats.model.User;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

//    public UserRepository(JdbcTemplate jdbc) {
//        this.jdbc = jdbc;
//    }

    private final NamedParameterJdbcTemplate npJdbc;

    public UserRepository(JdbcTemplate jdbc,NamedParameterJdbcTemplate npJdbc) {
        this.jdbc = jdbc;
        this.npJdbc = npJdbc;
    }

    public int save(User u) {
        String sql = "INSERT INTO app_user (username, password_hash, mobile, email, gender, age) " +
                "VALUES (?,?,?,?,?,?)";
        return jdbc.update(sql,
                u.getUsername(),
                u.getPasswordHash(),
                u.getMobile(),
                u.getEmail(),
                u.getGender(),
                u.getAge());
    }

    public Optional<User> findByUsername(String username) {
        String sql = """
                 SELECT id, username, password_hash as passwordhash, mobile, email, gender, age
                 FROM app_user WHERE username = :username
                """;
        MapSqlParameterSource params = new MapSqlParameterSource("username", username);
        return npJdbc.query(sql, params, new BeanPropertyRowMapper<>(User.class)).stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        String sql = """
                SELECT id, username, password as password_hash, mobile, email, gender, age 
                FROM app_user WHERE email = :email
                """;
        return jdbc.query(sql,
                        new BeanPropertyRowMapper<>(User.class),
                        email)
                .stream().findFirst();
    }

    public int updatePassword(Long userId, String passwordHash) {
        String sql = "UPDATE app_user SET password_hash = :passwordHash where id = :userId";
        return jdbc.update(sql, passwordHash, userId);
    }
}
