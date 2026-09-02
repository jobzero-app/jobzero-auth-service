package com.jobzero.auth_service.service;

import com.jobzero.auth_service.dto.SignupRequestDto;
import com.jobzero.auth_service.model.UserEntity;
import com.jobzero.auth_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;


    public AuthService(UserRepository userRepository, FileStorageService fileStorageService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerNewUser(SignupRequestDto dto, MultipartFile profileImage) {
        try {
            String fileName = null;

            if (profileImage != null && !profileImage.isEmpty()) {
                fileName = fileStorageService.storeFile(profileImage);
            }

            UserEntity user = new UserEntity();
            user.setFullName(dto.fullName());
            user.setEmail(dto.email());
            user.setMobile(dto.mobile());
            user.setNic(dto.nic());
            user.setGender(dto.gender());

            String hashedPassword = passwordEncoder.encode(dto.password());
            user.setPassword(hashedPassword);

            user.setProfileImage(fileName);

            userRepository.save(user);
        } catch (Exception e) {
            throw new RuntimeException("Registration failed: " + e.getMessage());
        }
    }


    public String authenticateUser(String email, String rawPassword) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with this email"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return email;
    }

    public boolean validateUserForPasswordReset(String email, String nic) {
        return userRepository.findByEmailAndNic(email, nic).isPresent();
    }

    public void resetPassword(String email, String newPassword) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String hashedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(hashedPassword);

        userRepository.save(user);
    }

}