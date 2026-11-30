
package com.pacopix.pacopix_app.config;

import com.pacopix.pacopix_app.service.ActivityHistoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ActivityAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private final ActivityHistoryService activityHistoryService;

    public ActivityAuthenticationFailureHandler(ActivityHistoryService activityHistoryService) {
        this.activityHistoryService = activityHistoryService;
        setDefaultFailureUrl("/login?error");
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {

        String email = request.getParameter("username");

        activityHistoryService.registrarAtividade(
                email,
                "LOGIN_FAILURE",
                "Tentativa de login malsucedida."
        );

        super.onAuthenticationFailure(request, response, exception);
    }
}