
package com.securevault.config;

import com.securevault.service.AuditLogService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomLogoutSuccessHandler
        implements org.springframework.security.web.authentication.logout.LogoutSuccessHandler {

    private final AuditLogService auditLogService;

    public CustomLogoutSuccessHandler(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void onLogoutSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        if (authentication != null) {
            auditLogService.recordActivity(
                    authentication.getName(),
                    "USER LOGOUT",
                    "SUCCESS",
                    "User logged out successfully"
            );
        }

        response.sendRedirect("/");
    }
}
