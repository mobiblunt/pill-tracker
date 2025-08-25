package com.example.pilltracker.dto;



import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
public class MedicationDTO {
    private Long id;
    private String name;
    private LocalDate fillDate;
    private Integer pillCount;
    private Integer dosage;
    private String frequency;
    private int pillsRemaining;
    private boolean runningLow;
}