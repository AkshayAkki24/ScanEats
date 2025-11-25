package com.scan.eats.repository;

import com.scan.eats.model.LoginOtp;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class LoginOtpRepository {

    private final JdbcTemplate jdbc;

    public LoginOtpRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void createOtp(Long userId, String code, String channel, LocalDateTime expiresAt) {
        String sql = "INSERT INTO scaneats.login_otp (user_id, otp_code, channel, expires_at, used) " +
                "VALUES (?, ?, ?, ?, FALSE)";
        jdbc.update(sql, userId, code, channel, expiresAt);
    }

    public Optional<LoginOtp> findLatestValidOtp(Long userId, String code) {
        String sql = "SELECT id, user_id AS userId, otp_code AS otpCode, channel, expires_at AS expiresAt, used " +
                "FROM scaneats.login_otp " +
                "WHERE user_id = ? AND otp_code = ? AND used = FALSE " +
                "ORDER BY created_at DESC LIMIT 1";
        return jdbc.query(sql,
                        new BeanPropertyRowMapper<>(LoginOtp.class),
                        userId, code)
                .stream().findFirst();
    }

    public void markUsed(Long id) {
        String sql = "UPDATE scaneats.login_otp SET used = TRUE WHERE id = ?";
        jdbc.update(sql, id);
    }
}
