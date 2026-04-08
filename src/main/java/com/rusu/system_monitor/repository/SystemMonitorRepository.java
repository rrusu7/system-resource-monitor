package com.rusu.system_monitor.repository;

import com.rusu.system_monitor.model.SystemMonitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemMonitorRepository extends JpaRepository<SystemMonitor, Long> {
    List<SystemMonitor> findTop5ByOrderByTimestampDesc();
}
