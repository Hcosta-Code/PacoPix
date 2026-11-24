
package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.ActivityHistory;
import com.pacopix.pacopix_app.entity.User;
import com.pacopix.pacopix_app.repository.ActivityHistoryRepository;
import com.pacopix.pacopix_app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityHistoryService {

    private final ActivityHistoryRepository activityHistoryRepository;
    private final UserRepository userRepository;

    public ActivityHistoryService(
            ActivityHistoryRepository activityHistoryRepository,
            UserRepository userRepository) {
        this.activityHistoryRepository = activityHistoryRepository;
        this.userRepository = userRepository;
    }

    public void registrarAtividade(String email, String eventType, String description) {
        User user = email != null
                ? userRepository.findByEmail(email).orElse(null)
                : null;

        if (user == null) {
            return;
        }

        ActivityHistory activity = new ActivityHistory();
        activity.setUser(user);
        activity.setEventType(eventType);
        activity.setDescription(description);
        activity.setCreatedAt(LocalDateTime.now());

        activityHistoryRepository.save(activity);
    }

    public List<ActivityHistory> listarHistoricoDoUsuario(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        return activityHistoryRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId());
    }
}