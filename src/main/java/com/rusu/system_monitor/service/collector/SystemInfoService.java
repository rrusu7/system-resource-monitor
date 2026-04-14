package com.rusu.system_monitor.service.collector;

import com.rusu.system_monitor.dto.SystemStaticInfoDTO;
import com.rusu.system_monitor.model.SystemMonitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static oshi.util.FormatUtil.formatBytes;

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

    private final SystemStaticInfoDTO staticData;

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

        /* Capture static information once during singleton initialization */
        this.staticData = new SystemStaticInfoDTO(
                systemInfo.getOperatingSystem().getFamily(),
                systemInfo.getOperatingSystem().getVersionInfo().toString(),
                systemInfo.getOperatingSystem().getManufacturer(),
                processor.getProcessorIdentifier().getName(),
                processor.getProcessorIdentifier().getMicroarchitecture(),
                processor.getPhysicalProcessorCount(),
                processor.getLogicalProcessorCount(),
                memory.getTotal(), // Sent as raw long (bytes) for frontend flexibility
                System.getProperty("java.vendor")+ " " + System.getProperty("java.version"),
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );

    }

    /**
     * Collects and logs a complete set of metrics ("Snapshot").
     * This method is designed to be called periodically by the Scheduler.
     */
    public List<SystemMonitor> readMetrics() {
        List<SystemMonitor> collectedMetrics = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        log.info("\n");
        /* Log current timestamp for visual synchronization */
        log.info("Metrics Snapshot at: {}", now);

        /* CPU LOGIC: Calculate load since the last 'readMetrics' call */
        double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;

        /* Update the 'prevTicks' baseline for the next interval calculation */
        this.prevTicks = processor.getSystemCpuLoadTicks();

        /* Log the formatted CPU usage result */
        log.info(String.format("CPU Usage: %.2f%%", cpuLoad));

        double totalRAM = (double) memory.getTotal();
        double availableRAM = (double) memory.getAvailable();
        double usedRAM = totalRAM - availableRAM;
        double percentageUsed = (usedRAM/totalRAM) * 100;

        /* Log the total RAM result */
        log.info("Total RAM: {}", formatBytes((long)totalRAM));
        /* Log the available RAM result */
        log.info("Available RAM: {}", formatBytes((long)availableRAM));
        /* Log the used RAM result */
        log.info("Used RAM: {}", formatBytes((long)usedRAM));
        /* Log the RAM usage result */
        log.info(String.format("RAM Usage: %.2f%%", percentageUsed));

        //In the database it is better to save the unformatted version for future calculations
        // We pass 'null' for the ID because it's marked as @GeneratedValue.
        // Hibernate/PostgreSQL will automatically assign the next Primary Key value.
        collectedMetrics.add(new SystemMonitor(null,"CPU Load",cpuLoad,"%",now));
        collectedMetrics.add(new SystemMonitor(null,"Available RAM",availableRAM,"B",now));
        collectedMetrics.add(new SystemMonitor(null,"Used RAM",usedRAM,"B",now));
        collectedMetrics.add(new SystemMonitor(null,"RAM Usage",percentageUsed,"%",now));

        /* Process and Thread Count */
        int processCount = systemInfo.getOperatingSystem().getProcessCount();
        int threadCount = systemInfo.getOperatingSystem().getThreadCount();

        /* Disk Usage (for the main partition) */
        long totalDisk = systemInfo.getOperatingSystem().getFileSystem().getFileStores().get(0).getTotalSpace();
        long freeDisk = systemInfo.getOperatingSystem().getFileSystem().getFileStores().get(0).getFreeSpace();
        double diskUsage = ((double)(totalDisk - freeDisk) / totalDisk) * 100;

        collectedMetrics.add(new SystemMonitor(null, "Disk Usage", diskUsage, "%", now));
        collectedMetrics.add(new SystemMonitor(null, "Processes", (double)processCount, "qty", now));
        collectedMetrics.add(new SystemMonitor(null, "Threads", (double)threadCount, "qty", now));

        return collectedMetrics;
    }

    /**
     * Returns the pre-calculated static system information.
     */
    public SystemStaticInfoDTO readStaticInfo(){
        return this.staticData;
    }
}