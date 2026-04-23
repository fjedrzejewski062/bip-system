package com.kla.bip.admin;

import com.kla.bip.entity.AuditLog;
import com.kla.bip.repository.AuditLogRepository;
import com.kla.bip.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/dashboard/logs")
public class AdminAuditLogController {

    private final AuditLogRepository auditLogRepository;
    private final UserService userService;

    public AdminAuditLogController(AuditLogRepository auditLogRepository, UserService userService) {
        this.auditLogRepository = auditLogRepository;
        this.userService = userService;
    }

    @GetMapping
    public String showLogs(Model model) {
        List<AuditLog> logs = auditLogRepository.findAllByOrderByTimestampDesc();
        model.addAttribute("logs", logs);
        model.addAttribute("users", userService.findAllUsers());
        return "admin/logs.html";
    }

    @GetMapping("/details/{id}")
    public String showLogDetails(@PathVariable Long id, Model model) {
        Optional<AuditLog> logOptional = auditLogRepository.findById(id);
        if (logOptional.isEmpty()) {
            return "redirect:/admin/dashboard/logs";
        }

        model.addAttribute("log", logOptional.get());
        return "admin/logsDetails.html";
    }
}
