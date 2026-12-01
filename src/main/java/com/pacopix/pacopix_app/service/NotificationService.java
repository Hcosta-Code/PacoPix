package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.Notification;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void notificarUsuarioTransacao(PixTransaction transaction) {
        criarNotificacao(transaction.getSourceAccount(),
                "Você enviou R$ " + transaction.getAmount() + " via Pix.");

        criarNotificacao(transaction.getDestinationAccount(),
                "Você recebeu R$ " + transaction.getAmount() + " via Pix.");
    }

    private void criarNotificacao(Account account, String message) {
        if (account != null) {
            Notification notification = new Notification();
            notification.setAccount(account);
            notification.setMessage(message);
            notification.setCreatedAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
    }
}