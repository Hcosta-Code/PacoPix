package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.Notification;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;

@Service
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notificationRepository;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final RestClient restClient;

    @Value("${pacopix.notifications.email.from:}")
    private String emailFrom;

    @Value("${pacopix.notifications.sms.twilio.account-sid:}")
    private String twilioAccountSid;

    @Value("${pacopix.notifications.sms.twilio.auth-token:}")
    private String twilioAuthToken;

    @Value("${pacopix.notifications.sms.twilio.from:}")
    private String twilioFrom;

    public NotificationService(NotificationRepository notificationRepository,
                               ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.notificationRepository = notificationRepository;
        this.mailSenderProvider = mailSenderProvider;
        this.restClient = RestClient.create();
    }

    public void notificarUsuarioTransacao(PixTransaction transaction) {
        criarNotificacao(transaction.getSourceAccount(),
                "Você enviou R$ " + transaction.getAmount() + " via Pix.");

        criarNotificacao(transaction.getDestinationAccount(),
                "Você recebeu R$ " + transaction.getAmount() + " via Pix.");
    }

    public void notificarConta(Account account, String message) {
        criarNotificacao(account, message);
    }

    private void criarNotificacao(Account account, String message) {
        if (account != null) {
            Notification notification = new Notification();
            notification.setAccount(account);
            notification.setMessage(message);
            notification.setCreatedAt(LocalDateTime.now());
            notificationRepository.save(notification);
            enviarEmail(account, message);
            enviarSms(account, message);
        }
    }

    private void enviarEmail(Account account, String message) {
        if (emailFrom.isBlank() || account.getUser().getEmail() == null) {
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            return;
        }

        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setFrom(emailFrom);
            email.setTo(account.getUser().getEmail());
            email.setSubject("Notificação PacoPix");
            email.setText(message);
            mailSender.send(email);
        } catch (RuntimeException exception) {
            logger.warn("Não foi possível enviar email de notificação PacoPix", exception);
        }
    }

    private void enviarSms(Account account, String message) {
        String phone = account.getUser().getPhone();
        if (phone == null || phone.isBlank() || twilioAccountSid.isBlank()
                || twilioAuthToken.isBlank() || twilioFrom.isBlank()) {
            return;
        }

        try {
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("To", phone);
            body.add("From", twilioFrom);
            body.add("Body", message);
            restClient.post()
                    .uri("https://api.twilio.com/2010-04-01/Accounts/{sid}/Messages.json", twilioAccountSid)
                    .headers(headers -> headers.setBasicAuth(twilioAccountSid, twilioAuthToken))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RuntimeException exception) {
            logger.warn("Não foi possível enviar SMS de notificação PacoPix", exception);
        }
    }
}
