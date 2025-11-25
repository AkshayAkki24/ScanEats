package com.scan.eats.service;

import org.springframework.security.crypto.bcrypt.BCrypt;

import com.scan.eats.model.User;
import com.scan.eats.repository.LoginOtpRepository;
import com.scan.eats.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final LoginOtpRepository otpRepository;
    private final Random random = new Random();

    public AuthService(UserRepository userRepository, LoginOtpRepository otpRepository){
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
    }

    public void signup(User signupRequest){
        if(userRepository.findByUsername(signupRequest.getUsername()).isPresent()){
            throw new RuntimeException("Username Already exists");
        }

        String hashed = BCrypt.hashpw(signupRequest.getPassword(), BCrypt.gensalt());
        signupRequest.setPassword(hashed);
        userRepository.save(signupRequest);
    }
}
