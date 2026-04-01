package com.rusu.system_monitor.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class SystemMonitor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;    //name of the metric to be stored
    private double value;   //value of the corresponding metric
    private String unit;    //unit of measure
    private LocalDateTime timestamp;    //exact time and date of the measuring

}
