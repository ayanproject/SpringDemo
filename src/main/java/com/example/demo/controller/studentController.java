package com.example.demo.controller;

import com.example.demo.OtpData;
import com.example.demo.OtpRequest;
import com.example.demo.entity.student;
import com.example.demo.entity.studentDTO;
import com.example.demo.repo.studentRepo;
import com.example.demo.service.studentService;
import org.antlr.v4.runtime.atn.ActionTransition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class studentController {

    @Autowired
    private studentService studentService;

    @Autowired
    private studentRepo studentRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender mailSender;

    private final Map<String, OtpData> otpDB = new HashMap<>();


    @PostMapping("/login")
    public ResponseEntity<String> loginStudent(
            @RequestBody student student) {

        Optional<student> res =
                studentRepo.findByEmail(student.getEmail());

        if (res.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please register yourself first!");
        }

        if (!passwordEncoder.matches(
                student.getPassword(),
                res.get().getPassword())) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }

        String email = student.getEmail();

        // Generate OTP
        String otp = generateOtp();

        // OTP expires after 5 minutes
        long expiryTime =
                System.currentTimeMillis() + (5 * 60 * 1000);

        otpDB.put(
                email,
                new OtpData(otp, expiryTime)
        );

        // Send email
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("OTP Verification");
        message.setText(
                "Hello,\n\n" +
                        "Your OTP is: " + otp + "\n\n" +
                        "This OTP is valid for 5 minutes.\n\n" +
                        "Please do not share this OTP with anyone.\n\n" +
                        "Regards,\n" +
                        "Student Management System"
        );

        mailSender.send(message);

        return ResponseEntity.ok(
                "Login credentials verified. OTP sent to your email."
        );
    }


    @PostMapping("/otp-verify")
    public ResponseEntity<?> verifyOtp(
            @RequestBody OtpRequest request) {

        String email = request.getEmail();
        String otp = request.getOtp();

        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body("Email field can't be empty");
        }

        if (otp == null || otp.trim().isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body("OTP field can't be empty");
        }

        OtpData otpData = otpDB.get(email);

        if (otpData == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("OTP not found or already used");
        }

        // Check expiry
        if (System.currentTimeMillis()
                > otpData.getExpiryTime()) {

            otpDB.remove(email);

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("OTP expired");
        }

        // Check OTP
        if (!otp.equals(otpData.getOtp())) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid OTP");
        }

        // OTP verified
        otpDB.remove(email);

        return ResponseEntity.ok(
                "OTP verified successfully. Login completed."
        );
    }


    private String generateOtp() {

        SecureRandom random = new SecureRandom();

        int number =
                random.nextInt(900000) + 100000;

        return String.valueOf(number);
    }
}
