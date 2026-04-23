package com.kla.bip.controller;

import com.kla.bip.entity.User;
import com.kla.bip.repository.UserRepository;
import com.kla.bip.service.TwoFactorService;
import com.kla.bip.service.EmailService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/2fa")
public class TwoFactorController {

    @Autowired
    private TwoFactorService twoFactorService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.2fa.enabled:true}")
    private boolean twoFactorEnabled;

    @GetMapping
    public String show2faPage(HttpSession session) {
        if (!twoFactorEnabled) {
            session.setAttribute("2fa_passed", true);
            return "redirect:/";
        }
        return "2fa";
    }

    @PostMapping
    public String verifyOtp(@RequestParam String otp, HttpSession session, Model model) {
        String username = (String) session.getAttribute("2fa_user");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        if (twoFactorService.validateOtp(user, otp)) {
            session.setAttribute("2fa_passed", true);
            session.setAttribute("USER_LOGGED_IN", user);
            twoFactorService.deleteOtp(user);

            return "redirect:/";
        }

        model.addAttribute("error", "Niepoprawny kod!");
        return "2fa";
    }
}
