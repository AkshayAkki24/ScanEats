package com.scan.eats.service;

import com.scan.eats.model.LoginOtp;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCrypt;

import com.scan.eats.model.User;
import com.scan.eats.repository.LoginOtpRepository;
import com.scan.eats.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AuthService {

    @Autowired
    private Environment env;

    @Autowired
    private JavaMailSender mailSender;

    private final UserRepository userRepository;
    private final LoginOtpRepository otpRepository;
    private final Random random = new Random();

    public AuthService(UserRepository userRepository, LoginOtpRepository otpRepository){
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
    }

    public void signup(User user){
        if(userRepository.findByUsername(user.getUsername()).isPresent())
            throw new RuntimeException("Username exists");
        String hased = BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt());
        user.setPasswordHash(hased);
        userRepository.save(user);
    }

    public void loginAndSendOTP(String username, String password, String channel) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("user not found"));
        if (!BCrypt.checkpw(password, user.getPasswordHash())) throw new RuntimeException("Invalid credentials");

        String otp = String.format("%06d", random.nextInt(1_000_000));
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(2); // 2 minutes expiry
        otpRepository.createOtp(user.getId(), otp, channel, expiresAt);

        if ("email".equalsIgnoreCase(channel)) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

                // Use same from as configured username (some SMTP servers require that)
                String from = (String) Optional.ofNullable(env.getProperty("spring.mail.username"))
                        .orElse("akshayakki24@hotmail.com");

                helper.setFrom(from);
                helper.setTo(user.getEmail());
                helper.setSubject("ScanEats — your OTP code");
                String text = "Your OTP is: " + otp + " (valid for 2 minutes)";
                helper.setText(text, false);

                mailSender.send(message);
                System.out.println("[AuthService] OTP email sent to: " + user.getEmail());
            } catch (MailException me) {
                // Mail server/transport problems
                System.err.println("[AuthService] MailException sending OTP: " + me.getMessage());
                me.printStackTrace();
            } catch (Exception ex) {
                // MimeMessage or helper issues
                System.err.println("[AuthService] Exception preparing OTP email: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
//        else if ("sms".equalsIgnoreCase(channel)) {
//            // invoke your SmsService here
////            boolean sent = smsService.sendSms(user.getMobile(), "ScanEats OTP: " + otp + " (valid 2 minutes)");
////            if (!sent) System.err.println("[AuthService] SMS send failed for " + user.getMobile());
//        }
//        else {
//            System.out.println("[AuthService] Unknown channel, OTP: " + otp);
//        }
    }
    @Transactional
    public boolean verifyOtpAndConsume(String username, String code) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<LoginOtp> optionalOtp =
                otpRepository.findLatestValidOtp(user.getId(), code);

        if (optionalOtp.isEmpty()) {
            return false;
        }

        LoginOtp otp = optionalOtp.get();

        // Safety checks (extra guard)
        if (otp.isUsed()) return false;
        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) return false;

        // Consume OTP
        otpRepository.markUsed(otp.getId());

        return true;
    }


    public void forgotPasswordSendotp(String email){
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        String otp = String.format("%06d",random.nextInt(1_000_000));
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(2);
        otpRepository.createOtp(user.getId(), otp, "email", expiresAt);
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject("Scan Eats Password Reset OTP");
        msg.setText("OTP : "+otp);
        mailSender.send(msg);
    }

    public boolean resetPasswordWithOtp(String email, String otpCode, String newPassword){
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not Found"));
        Optional<LoginOtp> o = otpRepository.findLatestValidOtp(user.getId(), otpCode);
        if(o.isEmpty())
            return false;
        LoginOtp otp = o.get();
        if(otp.isUsed() || otp.getExpiresAt().isBefore(LocalDateTime.now()))
            return false;
        otpRepository.markUsed(otp.getId());
        String hased = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        userRepository.updatePassword(user.getId(), hased);
        return true;
    }
}
