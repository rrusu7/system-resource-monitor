package com.rusu.system_monitor.service;

import com.rusu.system_monitor.model.SystemMonitor;
import com.rusu.system_monitor.repository.SystemMonitorRepository;
import com.rusu.system_monitor.service.collector.SystemInfoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.mockito.Mockito.*;

/**
 * SystemMonitorService depends on SystemInfoService to fetch metrics and
 * SystemMonitorRepository to save data into database. This test class uses mocks
 * to simulate the real service.
 */

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests for SystemMonitorService")
public class SystemMonitorServiceTest {
    @Mock
    private SystemInfoService infoService;

    @Mock
    private SystemMonitorRepository repository;

    @InjectMocks
    private SystemMonitorService monitorService; // Real service which is using the mocks

    @Test
    @DisplayName("Should save collected metrics")
    void shouldCollectAndSave(){
        List<SystemMonitor> mockData = List.of(new SystemMonitor());
        when(infoService.readMetrics()).thenReturn(mockData);

        // Call real collect metrics method
        monitorService.collectMetrics();

        // Verify if the service saved the data
        // Check if the repository variable was used one time through saveAll method
        verify(repository, times(1)).saveAll(mockData);
    }
}
