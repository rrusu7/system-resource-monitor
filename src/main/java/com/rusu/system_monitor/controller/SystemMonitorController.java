package com.rusu.system_monitor.controller;

import com.rusu.system_monitor.dto.SystemMonitorDTO;
import com.rusu.system_monitor.dto.SystemStaticInfoDTO;
import com.rusu.system_monitor.model.SystemMonitor;
import com.rusu.system_monitor.repository.SystemMonitorRepository;
import com.rusu.system_monitor.service.SystemMonitorService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*")
@RequestMapping("/api")
@RestController
public class SystemMonitorController {

    SystemMonitorService monitorService;

    public SystemMonitorController(SystemMonitorRepository repo, SystemMonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @GetMapping("/metrics")
    public List<SystemMonitorDTO> getMetrics() {
        return monitorService.getLatestMetrics();
    }

    @GetMapping("/info")
    public SystemStaticInfoDTO getStaticInfo() {
        return monitorService.getStaticInfo();
    }
}
