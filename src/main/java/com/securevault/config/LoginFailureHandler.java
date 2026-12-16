
package com.securevault.config;

import com.securevault.service.AuditLogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    private final AuditLogService auditLogService;

    public LoginFailureHandler(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException, ServletException {

        String email = request.getParameter("username");

        if (email == null || email.isBlank()) {
            email = "UNKNOWN";
        }

        auditLogService.recordActivity(
                email,
                "USER LOGIN",
                "FAILED",
                "Invalid email or password"
        );

        response.sendRedirect("/login?error");
    }
}
