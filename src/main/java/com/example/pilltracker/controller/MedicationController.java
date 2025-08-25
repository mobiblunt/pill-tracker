package com.example.pilltracker.controller;



import com.example.pilltracker.dto.MedicationDTO;
import com.example.pilltracker.entity.Medication;
import com.example.pilltracker.service.MedicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/medications")
public class MedicationController {
    
    @Autowired
    private MedicationService medicationService;
    
    @GetMapping
    public String getAllMedications(Model model) {
        List<Medication> medications = medicationService.getAllMedications();
        List<MedicationDTO> medicationDTOs = medications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        model.addAttribute("medications", medicationDTOs);
        return "medications/list";
    }
    
    @GetMapping("/{id}")
    public String getMedicationById(@PathVariable Long id, Model model) {
        Optional<Medication> medication = medicationService.getMedicationById(id);
        if (medication.isPresent()) {
            MedicationDTO medicationDTO = convertToDTO(medication.get());
            model.addAttribute("medication", medicationDTO);
            return "medications/detail";
        } else {
            return "redirect:/medications";
        }
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("medication", new Medication());
        return "medications/form";
    }
    
    @PostMapping
    public String saveMedication(@ModelAttribute Medication medication, 
                               RedirectAttributes redirectAttributes) {
        try {
            medicationService.saveMedication(medication);
            redirectAttributes.addFlashAttribute("success", "Medication saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error saving medication: " + e.getMessage());
        }
        return "redirect:/medications";
    }
    
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Medication> medication = medicationService.getMedicationById(id);
        if (medication.isPresent()) {
            model.addAttribute("medication", medication.get());
            return "medications/form";
        } else {
            return "redirect:/medications";
        }
    }
    
    @PostMapping("/{id}/delete")
    public String deleteMedication(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            medicationService.deleteMedication(id);
            redirectAttributes.addFlashAttribute("success", "Medication deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting medication: " + e.getMessage());
        }
        return "redirect:/medications";
    }
    
    @GetMapping("/calculate/{id}")
    @ResponseBody
    public int calculatePillsRemaining(@PathVariable Long id) {
        Optional<Medication> medication = medicationService.getMedicationById(id);
        return medication.map(medicationService::calculatePillsRemaining).orElse(0);
    }
    
    private MedicationDTO convertToDTO(Medication medication) {
        MedicationDTO dto = new MedicationDTO();
        dto.setId(medication.getId());
        dto.setName(medication.getName());
        dto.setFillDate(medication.getFillDate());
        dto.setPillCount(medication.getPillCount());
        dto.setDosage(medication.getDosage());
        dto.setFrequency(medication.getFrequency());
        dto.setPillsRemaining(medicationService.calculatePillsRemaining(medication));
        dto.setRunningLow(medicationService.isRunningLow(medication, 10)); // 10 pills threshold
        return dto;
    }
}