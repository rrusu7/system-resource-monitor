package com.rusu.system_monitor.dto;

public record SystemStaticInfoDTO(
        String osName,
        String osVersion,
        String osManufacturer,
        String processorName,
        String microarchitecture,
        int physicalCores,
        int logicalCores,
        long totalRam,
        String javaVersion,
        String serverStartTime
) {}
