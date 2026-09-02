package com.jobzero.auth_service.controller;

import com.jobzero.auth_service.dto.LoginRequestDto;
import com.jobzero.auth_service.dto.SignupRequestDto;
import com.jobzero.auth_service.security.JwtUtil;
import com.jobzero.auth_service.service.AuthService;
import com.jobzero.auth_service.service.EmailService;
import com.jobzero.auth_service.service.OtpService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private EmailService emailService;

    // JWT facility
    @Autowired
    private JwtUtil jwtUtil;

    // Generate OTP and send it to email
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestParam String email) {
        try {
            String otp = otpService.generateOtp(email);
            emailService.sendOtpEmail(email, otp);
            return ResponseEntity.ok("OTP sent to your email successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send OTP. Please check your email configuration.");
        }
    }

    // Verify the OTP and save the relevant data in the database.
    @PostMapping("/signup")
    public ResponseEntity<String> registerUser(
            @Valid @RequestBody SignupRequestDto signupRequestDto,
            @RequestParam String otp) {

        // Checking whether the OTP sent from the frontend is correct
        boolean isValidOtp = otpService.validateOtp(signupRequestDto.email(), otp);

        if (!isValidOtp) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired OTP!");
        }

        // Save the data to the database only if the OTP is correct (we will send null since there is currently no profile image)
        authService.registerNewUser(signupRequestDto, null);

        return ResponseEntity.ok("User registered successfully!");
    }

    // User login and provision of a JWT Token (newly added section)
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequestDto loginDto) {
        try {
            // Password and email checking
            authService.authenticateUser(loginDto.email(), loginDto.password());

            // If successful, a JWT Token will be generated and sent.
            String token = jwtUtil.generateToken(loginDto.email());

            return ResponseEntity.ok(Collections.singletonMap("token", token));
        } catch (Exception e) {
            // Sending error if password or email is incorrect
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    // Check NIC and Email and send OTP
    @PostMapping("/forgot-password/send-otp")
    public ResponseEntity<String> sendForgotPasswordOtp(@Valid @RequestBody com.jobzero.auth_service.dto.ForgotPasswordRequestDto request) {
        try {
            // If the NIC and Email do not match, the OTP will not be sent!
            if (!authService.validateUserForPasswordReset(request.email(), request.nic())) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid Email or NIC. Verification failed.");
            }

            String otp = otpService.generateOtp(request.email());
            emailService.sendOtpEmail(request.email(), otp);
            return ResponseEntity.ok("Verification successful. OTP sent to your email.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send OTP.");
        }
    }

    // Check the OTP and save the new password.
    @PostMapping("/forgot-password/reset")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody com.jobzero.auth_service.dto.ResetPasswordRequestDto request) {
        boolean isValidOtp = otpService.validateOtp(request.email(), request.otp());

        if (!isValidOtp) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired OTP!");
        }

        try {
            authService.resetPassword(request.email(), request.newPassword());
            return ResponseEntity.ok("Password reset successfully. You can now login.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

}