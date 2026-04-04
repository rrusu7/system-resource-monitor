package com.rusu.system_monitor.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor      // Mandatory empty constructor for Hibernate
@AllArgsConstructor     // Constructor used for object initialization
public class SystemMonitor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;    //name of the metric to be stored
    private double value;   //value of the corresponding metric
    private String unit;    //unit of measure
    private LocalDateTime timestamp;    //exact time and date of the measuring

}
