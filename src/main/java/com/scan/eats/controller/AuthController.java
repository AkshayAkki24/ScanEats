package com.scan.eats.controller;


import com.scan.eats.model.User;
import com.scan.eats.security.JwtUtil;
import com.scan.eats.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil){
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/signup")
    public Map<String, String> signup(@RequestBody User user){
        authService.signup(user);
        return Map.of("status","OK","message","Signup Successful");
    }

    @PostMapping("/login")
    public Map<String,String> login(@RequestBody Map<String, String> body){
        String username = body.get("username");
        String password = body.get("password");
        String channel = body.getOrDefault("channel","email");
        authService.loginAndSendOTP(username, password, channel);
        return Map.of("status", "OK", "message","OTP sent");
    }

    @PostMapping("/verify-otp")
    public Map<String,Object> verifyOtp(@RequestBody Map<String,String> body){
        String username = body.get("username");
        String otp = body.get("otp");

        boolean ok = authService.verifyOtpAndConsume(username, otp);
        if (!ok) {
            return Map.of("valid", false);
        }

        String token = jwtUtil.generateToken(username);
        return Map.of(
                "valid", true,
                "token", token
        );
    }


    @PostMapping("/forgot-password")
    public Map<String,String> forgot(@RequestBody Map<String,String> body){
        String email = body.get("email");
        authService.forgotPasswordSendotp(email);
        return Map.of("status","OK","message","OTP sent to email");
    }

    @PostMapping("/reset-password")
    public Map<String,Object> reset(@RequestBody Map<String,String> body){
        String email = body.get("email"),otp = body.get("otp"), newPassword = body.get("newPassword");
        boolean ok = authService.resetPasswordWithOtp(email,otp,newPassword);
        return Map.of("ok",ok);
    }
}
