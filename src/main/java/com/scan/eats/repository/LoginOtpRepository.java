package com.scan.eats.repository;

import com.scan.eats.model.LoginOtp;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class LoginOtpRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate npjt;

    public LoginOtpRepository(JdbcTemplate jdbc,NamedParameterJdbcTemplate npjt) {
        this.jdbc = jdbc;
        this.npjt = npjt;
    }

    public void createOtp(Long userId, String code, String channel, LocalDateTime expiresAt) {
        String sql = """
                INSERT INTO login_otp (user_id, otp_code, channel, expires_at, used)
                VALUES (:userId, :code, :channel, :expiresAt, FALSE)""";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("code", code)
                .addValue("channel", channel)
                .addValue("expiresAt", expiresAt);

        npjt.update(sql, params);
    }

    public Optional<LoginOtp> findLatestValidOtp(Long userId, String code) {
        String sql = """
                SELECT id, user_id AS userId, otp_code AS otpCode, channel, expires_at AS expiresAt, used 
                FROM login_otp 
                WHERE user_id = :userId AND otp_code = :code AND used = FALSE
                ORDER BY created_at DESC LIMIT 1
                """;
        return jdbc.query(sql,
                        new BeanPropertyRowMapper<>(LoginOtp.class),
                        userId, code)
                .stream().findFirst();
    }

    public void markUsed(Long id) {
        String sql = "UPDATE login_otp SET used = TRUE WHERE id = :id";
        jdbc.update(sql, id);
    }
}
