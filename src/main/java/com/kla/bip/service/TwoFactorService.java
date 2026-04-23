package com.kla.bip.service;

import com.kla.bip.entity.User;
import com.kla.bip.entity.VerificationToken;
import com.kla.bip.repository.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class TwoFactorService {

    @Autowired
    private VerificationTokenRepository tokenRepo;

    private final Random random = new Random();

    @Transactional
    public String generateOtp(User user) {
        String otp = String.format("%06d", random.nextInt(1_000_000));

        VerificationToken token = tokenRepo.findByUser(user);
        if (token == null) token = new VerificationToken();

        token.setToken(otp);
        token.setUser(user);
        token.setExpiryDate(LocalDateTime.now().plusMinutes(30));

        tokenRepo.save(token);
        return otp;
    }

    public boolean validateOtp(User user, String otp) {
        VerificationToken token = tokenRepo.findByUser(user);
        if (token == null) return false;
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) return false;
        return token.getToken().equals(otp);
    }

    @Transactional
    public void deleteOtp(User user) {
        tokenRepo.deleteByUser(user);
    }
}
