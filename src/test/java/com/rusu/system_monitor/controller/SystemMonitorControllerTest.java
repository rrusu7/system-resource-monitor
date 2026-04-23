package com.rusu.system_monitor.controller;

import com.rusu.system_monitor.dto.SystemMonitorDTO;
import com.rusu.system_monitor.dto.SystemStaticInfoDTO;
import com.rusu.system_monitor.repository.SystemMonitorRepository;
import com.rusu.system_monitor.service.SystemMonitorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * To test the controller, we use MockMvc to simulate HTTP requests calling the application.
 * This test verifies if the URL mapping is correct, if the response is in JSON format,
 * and if the HTTP status code is 200 (OK).
 */

@WebMvcTest(SystemMonitorController.class)
public class SystemMonitorControllerTest {

    @Autowired
    private MockMvc mockMvc; // Mock "browser"

    @MockitoBean
    private SystemMonitorService monitorService;

    @Test
    @DisplayName("GET /api/static-info - Should return system data")
    void shouldReturnSystemInfo() throws Exception{
        SystemStaticInfoDTO mockStatic = new SystemStaticInfoDTO(
                "Windows 10", "10.0", "Microsoft", "i5-9300H",
                "x64", 4, 8, 8192L, "Java 21", "2026-04-14 12:00:00"
        );

        when(monitorService.getStaticInfo()).thenReturn(mockStatic);

        // Execute HTTP call and check response
        mockMvc.perform(get("/api/info")) // Make a GET request
                .andExpect(status().isOk())                 // Verify if the HTTP status is 200 OK
                .andExpect(content().contentType(MediaType.APPLICATION_JSON)) // Check content type header
                .andExpect(jsonPath("$.osName").value("Windows 10")) // Verify JSON field "osName"
                .andExpect(jsonPath("$.processorName").value("i5-9300H"));
    }

    @Test
    @DisplayName("GET /api/metrics - Should return a list of metrics")
    void shouldReturnLatestMetrics() throws Exception{
        // Create a fake list with only one metric
        SystemMonitorDTO fakeMetric = new SystemMonitorDTO("CPU Load", 15.5, "%", LocalDateTime.now());
        when(monitorService.getLatestMetrics()).thenReturn(List.of(fakeMetric));

        mockMvc.perform(get("/api/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray()) // Verify if the root of the response is a list
                .andExpect(jsonPath("$[0].name").value("CPU Load")) // Does the first element in the list have the correct name?
                .andExpect(jsonPath("$[0].value").value(15.5));
    }
}
