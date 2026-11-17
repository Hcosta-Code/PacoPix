package com.pacopix.pacopix_app.scheduler;

import com.pacopix.pacopix_app.service.PixScheduledService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class PixScheduler {

    private final PixScheduledService scheduledService;

    public PixScheduler(PixScheduledService scheduledService) {
        this.scheduledService = scheduledService;
    }

    @Scheduled(fixedRate = 30000)
    public void runScheduledPixJob() {
        List<Long> dueScheduleIds = scheduledService.findPendingDueScheduleIds();
        for (Long id : dueScheduleIds) {
            try {
                scheduledService.executeScheduledTransaction(id);
            } catch (Exception e) {
                log.error("Erro ao processar agendamento PIX com id {}: {}", id, e.getMessage(), e);
            }
        }
    }
}
