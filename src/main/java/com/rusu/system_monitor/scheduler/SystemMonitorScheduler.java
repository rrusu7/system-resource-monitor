package com.rusu.system_monitor.scheduler;

import com.rusu.system_monitor.service.SystemMonitorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Component responsible for triggering periodic system health checks.
 * It manages the timing of data collection tasks.
 */
@Component
public class SystemMonitorScheduler {

    private final SystemMonitorService monitorService;

    /**
     * Constructor-based injection for the monitoring orchestrator.
     */
    public SystemMonitorScheduler(SystemMonitorService monitorService) {
        this.monitorService = monitorService;
     }

    /**
     * Periodically triggers the metrics collection process.
     * The fixed rate ensures a snapshot is taken every 5000 milliseconds (5 seconds).
     */
    @Scheduled(fixedRate = 5000)
    public void collectMetrics() {
        // Delegates the task to the service layer to maintain a clean separation of concerns
        monitorService.collectMetrics();
    }
}