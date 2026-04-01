package com.rusu.system_monitor;

import com.rusu.system_monitor.repository.SystemMonitorRepository;
import com.rusu.system_monitor.model.SystemMonitor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.LocalDateTime;

@SpringBootApplication
@EnableScheduling
public class SystemMonitorApplication {

	public static void main(String[] args) {

        SpringApplication.run(SystemMonitorApplication.class, args);
	}
//test
//    @Bean
//    public CommandLineRunner test(SystemMonitorRepository repository) {
//        return args -> {
//            SystemMonitor m = new SystemMonitor();
//            m.setName("verificare");
//            m.setValue(12.5);
//            m.setUnit("%");
//            m.setTimestamp(LocalDateTime.now());
//
//            repository.save(m);
//            System.out.println("Date inregistrate in baza de date");
//        };
//    }

}
