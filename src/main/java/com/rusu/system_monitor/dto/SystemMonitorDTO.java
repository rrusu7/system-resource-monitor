package com.rusu.system_monitor.dto;

import java.time.LocalDateTime;

public record SystemMonitorDTO(String name, double value, String unit, LocalDateTime timestamp){}
