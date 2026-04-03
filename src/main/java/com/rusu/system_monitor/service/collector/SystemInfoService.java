package com.rusu.system_monitor.service.collector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Service responsible for extracting hardware metrics using the OSHI library.
 * Acts as a bridge between the Operating System and the application logic.
 */
@Service
public class SystemInfoService {

    private static final Logger log = LoggerFactory.getLogger(SystemInfoService.class.getName());
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");

    // OSHI components for hardware abstraction
    private final SystemInfo systemInfo;
    private final HardwareAbstractionLayer hardware;
    private final CentralProcessor processor;
    private final GlobalMemory memory;

    // Stores the previous CPU tick counts to calculate the load between two intervals
    private long[] prevTicks;

    /**
     * Constructor initializes hardware components and captures the initial CPU snapshot.
     * This baseline is necessary for the very first calculation.
     */
    public SystemInfoService() {
        this.systemInfo = new SystemInfo();
        this.hardware = systemInfo.getHardware();
        this.processor = hardware.getProcessor();
        this.memory = hardware.getMemory();

        // Initial snapshot to avoid 0% results on the first scheduler run
        this.prevTicks = processor.getSystemCpuLoadTicks();
    }

    /**
     * Collects and logs a complete set of metrics ("Snapshot").
     * This method is designed to be called periodically by the Scheduler.
     */
    public void readMetrics() {
        /* Log current timestamp for visual synchronization */
        log.info("Metrics Snapshot at: {}", dateFormat.format(new Date()));

        /* CPU LOGIC: Calculate load since the last 'readMetrics' call */
        double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;

        /* Update the 'prevTicks' baseline for the next interval calculation */
        this.prevTicks = processor.getSystemCpuLoadTicks();

        /* Log the formatted CPU usage result */
        log.info(String.format("CPU Usage: %.2f%%", cpuLoad));
    }
}