package com.rusu.system_monitor.service;

import com.rusu.system_monitor.dto.SystemMonitorDTO;
import com.rusu.system_monitor.dto.SystemStaticInfoDTO;
import com.rusu.system_monitor.model.SystemMonitor;
import com.rusu.system_monitor.repository.SystemMonitorRepository;
import com.rusu.system_monitor.service.collector.SystemInfoService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Main service responsible for coordinating system monitoring tasks.
 * It acts as an intermediary layer between the Scheduler and the Hardware Collector.
 */
@Service
public class SystemMonitorService {

    private final SystemInfoService infoService;
    private final SystemMonitorRepository repository;

    /**
     * Constructor-based dependency injection for SystemInfoService.
     * Ensures the service has access to hardware data collection methods.
     */
    public SystemMonitorService(SystemInfoService infoService, SystemMonitorRepository repository) {
        this.infoService = infoService;
        this.repository = repository;
    }

    /**
     * Triggers a full synchronization of system metrics collection.
     * Calls the hardware collector to perform a snapshot of the system state.
     */
    public void collectMetrics() {
        repository.saveAll(infoService.readMetrics());
    }

    public List<SystemMonitorDTO> getLatestMetrics() {
        List<SystemMonitor> entries = repository.findTop5ByOrderByTimestampDesc();

        return entries.stream()
                .map(entry -> new SystemMonitorDTO(
                        entry.getName(),
                        entry.getValue(),
                        entry.getUnit(),
                        entry.getTimestamp()
                )).toList();
    }

    /**
     * Retrieves static system information (OS, CPU model, etc.).
     * This data is not persisted in the database as it remains constant during runtime.
     */
    public SystemStaticInfoDTO getStaticInfo(){
        return infoService.readStaticInfo();
    }
}