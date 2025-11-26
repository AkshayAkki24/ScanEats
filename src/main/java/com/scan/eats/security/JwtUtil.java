package com.scan.eats.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-minutes}")
    private int expMinutes;

    private Key getKey(){
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(String username){
        Date now = new Date();
        Date exp = new Date(now.getTime() + expMinutes * 60L * 1000L);
        return Jwts.builder().setSubject(username).setIssuedAt(now).setExpiration(exp).signWith(getKey()).compact();
    }

    public String validateAndGetUsername(String token){
        Jws<Claims> claims = Jwts.parserBuilder().setSigningKey(getKey()).build().parseClaimsJws(token);
        return claims.getBody().getSubject();
    }
}
