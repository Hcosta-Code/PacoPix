
package com.pacopix.pacopix_app.config;

import com.pacopix.pacopix_app.service.ActivityHistoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ActivityAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final ActivityHistoryService activityHistoryService;

    public ActivityAuthenticationSuccessHandler(ActivityHistoryService activityHistoryService) {
        this.activityHistoryService = activityHistoryService;
        setDefaultTargetUrl("/dashboard");
        setAlwaysUseDefaultTargetUrl(true);
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        activityHistoryService.registrarAtividade(
                authentication.getName(),
                "LOGIN_SUCCESS",
                "Login realizado com sucesso."
        );

        super.onAuthenticationSuccess(request, response, authentication);
    }
}