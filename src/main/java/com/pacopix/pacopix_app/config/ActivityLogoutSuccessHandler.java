
package com.pacopix.pacopix_app.config;

import com.pacopix.pacopix_app.service.ActivityHistoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ActivityLogoutSuccessHandler extends SimpleUrlLogoutSuccessHandler {

    private final ActivityHistoryService activityHistoryService;

    public ActivityLogoutSuccessHandler(ActivityHistoryService activityHistoryService) {
        this.activityHistoryService = activityHistoryService;
        setDefaultTargetUrl("/login?logout");
    }

    @Override
    public void onLogoutSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        if (authentication != null) {
            activityHistoryService.registrarAtividade(
                    authentication.getName(),
                    "LOGOUT",
                    "Usuário encerrou a sessão."
            );
        }

        super.onLogoutSuccess(request, response, authentication);
    }
}