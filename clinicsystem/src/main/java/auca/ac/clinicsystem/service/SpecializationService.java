package auca.ac.clinicsystem.service;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import auca.ac.clinicsystem.model.Specialization;
import auca.ac.clinicsystem.repository.SpecializationRepository;

@Service
public class SpecializationService {

    @Autowired
    private SpecializationRepository specializationRepo;

    
    public String saveSpecialization(Specialization specialization) {
        if (specialization.getName() == null || specialization.getName().isBlank()) {
            return "Name is required";
        }
        if (specializationRepo.existsByNameIgnoreCase(specialization.getName())) {
            return "Specialization already exists";
        }
        specializationRepo.save(specialization);
        return "Specialization saved successfully";
    }

    
    public List<Specialization> getAllSpecializations() {
        return specializationRepo.findAll();
    }

    
    public Specialization getSpecializationById(UUID id) {
        return specializationRepo.findById(id).orElse(null);
    }

    
    public String updateSpecialization(UUID id, Specialization newData) {
        Specialization existing = specializationRepo.findById(id).orElse(null);
        if (existing == null) {
            return "Specialization not found";
        }
        if (newData.getName() == null || newData.getName().isBlank()) {
            return "Name is required";
        }
        
        boolean nameChanged = !existing.getName().equalsIgnoreCase(newData.getName());
        if (nameChanged && specializationRepo.existsByNameIgnoreCase(newData.getName())) {
            return "Specialization already exists";
        }
        existing.setName(newData.getName());
        specializationRepo.save(existing);
        return "Specialization updated successfully";
    }

    @Transactional
    public String deleteSpecialization(UUID id) {
        Specialization existing = specializationRepo.findById(id).orElse(null);
        if (existing == null) {
            return "Specialization not found";
        }
        if (!existing.getDoctors().isEmpty()) {
            return "Specialization is held by a doctor and cannot be deleted";
        }
        specializationRepo.deleteById(id);
        return "Specialization deleted successfully";
    }

    
    public List<Specialization> getUnusedSpecializations() {
        return specializationRepo.findUnusedSpecializations();
    }
}