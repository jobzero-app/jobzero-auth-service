package com.jobzero.auth_service.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();

    public String generateOtp(String email) {
        Random random = new Random();
        int otpValue = 100000 + random.nextInt(900000); // 100000 සහ 999999 අතර අගයක්
        String otp = String.valueOf(otpValue);
        otpStorage.put(email, otp);
        return otp;
    }

    public boolean validateOtp(String email, String otp) {
        if (otpStorage.containsKey(email) && otpStorage.get(email).equals(otp)) {
            otpStorage.remove(email); // OTP එක හරිනම්, පරණ එක මකා දමයි
            return true;
        }
        return false;
    }
}