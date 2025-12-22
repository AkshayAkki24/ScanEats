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
        SELECT *
        FROM login_otp
        WHERE user_id = ?
          AND otp_code = ?
          AND used = FALSE
          AND expires_at > CURRENT_TIMESTAMP
        ORDER BY created_at DESC
        LIMIT 1
    """;

        return jdbc.query(sql, rs -> {
            if (rs.next()) {
                LoginOtp otp = new LoginOtp();
                otp.setId(rs.getLong("id"));
                otp.setUserId(rs.getLong("user_id"));
                otp.setOtpCode(rs.getString("otp_code"));
                otp.setUsed(rs.getBoolean("used"));
                otp.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
                return Optional.of(otp);
            }
            return Optional.empty();
        }, userId, code);
    }

    public void markUsed(Long otpId) {
        jdbc.update(
                "UPDATE login_otp SET used = TRUE WHERE id = :id",
                otpId
        );
    }

}
