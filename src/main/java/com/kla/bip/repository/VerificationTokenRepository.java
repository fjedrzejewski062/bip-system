package com.kla.bip.repository;

import com.kla.bip.entity.VerificationToken;
import com.kla.bip.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    VerificationToken findByUser(User user);
    void deleteByUser(User user);
}
