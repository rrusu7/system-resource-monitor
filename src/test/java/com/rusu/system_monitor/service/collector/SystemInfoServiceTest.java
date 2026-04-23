package com.rusu.system_monitor.service.collector;

import com.rusu.system_monitor.dto.SystemStaticInfoDTO;
import com.rusu.system_monitor.model.SystemMonitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import oshi.SystemInfo;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("Tests for SystemInfoService")
public class SystemInfoServiceTest {
    @Autowired
    private SystemInfoService infoService;

    private List<SystemMonitor> metrics;

    @BeforeEach
    void setUp(){
        metrics = infoService.readMetrics(); // Collect metrics before each test to have new data every time
    }

    @Test
    @DisplayName("Verify the list of metrics structure")
    void shouldHaveCorrectListSize(){
        assertNotNull(metrics);
        assertEquals(7,metrics.size()); // The list should have a size of 7 elements
    }

    @Test
    @DisplayName("Verify existence of CPU and Disk metrics")
    void shouldContainCriticalMetrics(){
        boolean hasCpu = metrics.stream().anyMatch(m -> m.getName().equals("CPU Load"));
        boolean hasDisk = metrics.stream().anyMatch(m -> m.getName().equals("Disk Usage"));

        assertTrue(hasCpu, "'Cpu Load' metric is missing!");
        assertTrue(hasDisk, "'Disk Usage' metrics is missing!");
    }

    @Test
    @DisplayName("Verify validity of percentages [0-100]")
    void shouldHaveValidPercentageRanges(){
        metrics.stream()
                .filter(m -> m.getUnit().equals("%"))
                .forEach(m -> {
                    assertTrue(m.getValue() >= 0 && m.getValue() <= 100, "Percentage for " + m.getName() + " is outside 0-100 range: " + m.getValue());
                });
    }

    @Test
    @DisplayName("Verify processes and threads")
    void shouldHavePositiveSystemCounts(){
        metrics.stream()
                .filter(m -> m.getName().equals("Processes") || m.getName().equals("Threads"))
                .forEach(m -> {
                    assertTrue(m.getValue() > 0, "Number of " + m.getName() + " must be positive!");
                });
    }

    @Test@DisplayName("Verify integrity of static information")
    void shouldReturnValidStaticInfo(){
        SystemStaticInfoDTO staticInfo = infoService.readStaticInfo();

        assertAll("Static information",
                () -> assertNotNull(staticInfo.osName(), "OS name missing!"),
                () -> assertNotNull(staticInfo.processorName(), "Processor name missing!"),
                () -> assertTrue(staticInfo.logicalCores() > 0, "Invalid number of cores!"),
                () -> assertTrue(staticInfo.totalRam() > 0, "Invalid total RAM!"),
                () -> assertFalse(staticInfo.serverStartTime().isEmpty(), "Server start time is empty!")
        );
    }
}
