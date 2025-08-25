package com.example.pilltracker.service;

import com.example.pilltracker.entity.Medication;
import com.example.pilltracker.repository.MedicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class MedicationServiceImpl implements MedicationService {
    
    @Autowired
    private MedicationRepository medicationRepository;
    
    @Override
    public List<Medication> getAllMedications() {
        return medicationRepository.findAll();
    }
    
    @Override
    public Optional<Medication> getMedicationById(Long id) {
        return medicationRepository.findById(id);
    }
    
    @Override
    public Medication saveMedication(Medication medication) {
        return medicationRepository.save(medication);
    }
    
    @Override
    public void deleteMedication(Long id) {
        medicationRepository.deleteById(id);
    }
    
    @Override
    public int calculatePillsRemaining(Medication medication) {
        LocalDate currentDate = LocalDate.now();
        long daysSinceFill = ChronoUnit.DAYS.between(medication.getFillDate(), currentDate);
        int dosagePerDay = getDosagePerDay(medication.getFrequency(), medication.getDosage());
        int pillsUsed = (int) (daysSinceFill * dosagePerDay);
        int pillsRemaining = medication.getPillCount() - pillsUsed;
        
        return Math.max(pillsRemaining, 0); // Don't return negative values
    }
    
    @Override
    public int getDosagePerDay(String frequency, int dosage) {
        return switch (frequency.toLowerCase()) {
            case "once a day", "daily" -> dosage;
            case "twice a day" -> dosage * 2;
            case "three times a day" -> dosage * 3;
            case "four times a day" -> dosage * 4;
            case "every other day" -> dosage / 2;
            case "weekly" -> dosage / 7;
            default -> dosage; // Default to once a day
        };
    }
    
    @Override
    public boolean isRunningLow(Medication medication, int threshold) {
        int remaining = calculatePillsRemaining(medication);
        return remaining <= threshold;
    }
}