package com.example.pilltracker.service;

import com.example.pilltracker.entity.Medication;
import java.util.List;
import java.util.Optional;

public interface MedicationService {
    List<Medication> getAllMedications();
    Optional<Medication> getMedicationById(Long id);
    Medication saveMedication(Medication medication);
    void deleteMedication(Long id);
    int calculatePillsRemaining(Medication medication);
    int getDosagePerDay(String frequency, int dosage);
    boolean isRunningLow(Medication medication, int threshold);
}