package com.scan.eats.repository;

import com.scan.eats.model.User;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int save(User u) {
        String sql = "INSERT INTO scaneats.app_user (username, password, mobile, email, gender, age) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        return jdbc.update(sql,
                u.getUsername(),
                u.getPassword(),
                u.getMobile(),
                u.getEmail(),
                u.getGender(),
                u.getAge());
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, password, mobile, email, gender, age " +
                "FROM scaneats.app_user WHERE username = :username";
        return jdbc.query(sql,
                        new BeanPropertyRowMapper<>(User.class),
                        username)
                .stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id, username, password, mobile, email, gender, age " +
                "FROM scaneats.app_user WHERE email = :email";
        return jdbc.query(sql,
                        new BeanPropertyRowMapper<>(User.class),
                        email)
                .stream().findFirst();
    }
}
