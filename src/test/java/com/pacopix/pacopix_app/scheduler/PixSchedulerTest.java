package com.pacopix.pacopix_app.scheduler;

import com.pacopix.pacopix_app.service.PixScheduledService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PixSchedulerTest {

    @Mock
    private PixScheduledService scheduledService;

    @InjectMocks
    private PixScheduler scheduler;

    @Test
    void shouldExecuteAllDuePendingSchedules() {
        when(scheduledService.findPendingDueScheduleIds()).thenReturn(List.of(1L, 2L));

        scheduler.runScheduledPixJob();

        verify(scheduledService).executeScheduledTransaction(1L);
        verify(scheduledService).executeScheduledTransaction(2L);
    }

    @Test
    void shouldContinueProcessingWhenOneScheduleFails() {
        when(scheduledService.findPendingDueScheduleIds()).thenReturn(List.of(1L, 2L));
        doThrow(new RuntimeException("Simulated error")).when(scheduledService).executeScheduledTransaction(1L);

        scheduler.runScheduledPixJob();

        verify(scheduledService).executeScheduledTransaction(1L);
        verify(scheduledService).executeScheduledTransaction(2L);
    }
}
