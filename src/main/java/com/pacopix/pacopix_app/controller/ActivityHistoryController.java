
package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.entity.ActivityHistory;
import com.pacopix.pacopix_app.service.ActivityHistoryService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ActivityHistoryController {

    private final ActivityHistoryService activityHistoryService;

    public ActivityHistoryController(ActivityHistoryService activityHistoryService) {
        this.activityHistoryService = activityHistoryService;
    }

    @GetMapping("/activity-history")
    public String historico(Authentication authentication, Model model) {

        List<ActivityHistory> activities =
                activityHistoryService.listarHistoricoDoUsuario(authentication.getName());

        model.addAttribute("activities", activities);

        return "activity/history";
    }
}