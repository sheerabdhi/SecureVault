package com.securevault.controller;

import com.securevault.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MonitoringController {

    private final AuditLogRepository auditLogRepository;

    public MonitoringController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/monitoring")
    public String monitoring(Authentication authentication, Model model) {

        String email = authentication.getName();

        model.addAttribute(
                "logs",
                auditLogRepository.findByUserEmailOrderByTimestampDesc(email)
        );

        return "monitoring";
    }
}